package utfpr.model;

import org.json.JSONArray;
import org.json.JSONObject;
import utfpr.converter.JsonConverter;
import utfpr.model.Municipio;
import utfpr.model.UF;

import java.text.Collator;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Serviço que carrega as localidades (UFs e municípios) da API do IBGE e as
 * transforma em objetos do modelo ({@link UF} e {@link Municipio}).
 * <p>
 * Esta classe não conhece a interface gráfica: as telas só pedem as listas
 * prontas, sem precisar lidar com JSON.
 */
public class LocalidadesService {

    private final JsonConverter conversor;

    // sigla da UF -> nome da região. Preenchido em carregarUfs() e usado como reserva
    // quando a API não informa a região de um município.
    private final Map<String, String> regioesPorSigla = new ConcurrentHashMap<>();

    /**
     * Cria o serviço usando um {@link JsonConverter} novo, que consulta a API real do IBGE.
     * <p>
     * Não recebe parâmetros. Por ser um construtor, não possui tipo de retorno.
     */
    public LocalidadesService() {
        this(new JsonConverter());
    }

    /**
     * Cria o serviço usando o conversor informado. Permite trocar a fonte dos dados
     * (por exemplo, em testes) sem alterar o restante do programa.
     * <p>
     * Por ser um construtor, não possui tipo de retorno.
     *
     * @param conversor objeto que busca os dados em JSON
     */
    public LocalidadesService(JsonConverter conversor) {
        this.conversor = conversor;
    }

    /**
     * Carrega todas as UFs da API e as devolve em ordem alfabética pelo nome.
     * Também guarda a região de cada UF, para uso posterior em {@link #carregarMunicipios(UF)}.
     * <p>
     * Pode lançar {@link RuntimeException} se a rede falhar ou a resposta não for um JSON válido.
     *
     * @return lista de {@link UF}, ordenada por nome
     */
    public List<UF> carregarUfs() {
        JSONArray estados = conversor.buscarEstados();
        List<UF> ufs = new ArrayList<>();

        for (int i = 0; i < estados.length(); i++) {
            JSONObject json = estados.getJSONObject(i);
            String sigla = json.getString("sigla");
            ufs.add(new UF(json.getInt("id"), json.getString("nome"), sigla));

            JSONObject regiao = json.optJSONObject("regiao");
            if (regiao != null) {
                regioesPorSigla.put(sigla, regiao.optString("nome", ""));
            }
        }

        ufs.sort(Comparator.comparing(UF::getNome, criarCollator()));
        return ufs;
    }

    /**
     * Carrega os municípios de uma UF e os devolve em ordem alfabética pelo nome.
     * <p>
     * A sigla da UF e a região de cada município são lidas do JSON. Alguns municípios
     * (os mais recentes) vêm sem microrregião na API; nesse caso, usa-se a sigla da UF
     * recebida e a região guardada em {@link #carregarUfs()}.
     * <p>
     * Pode lançar {@link RuntimeException} se a rede falhar ou a resposta não for um JSON válido.
     *
     * @param uf UF cujos municípios serão carregados
     * @return lista de {@link Municipio} da UF, ordenada por nome
     */
    public List<Municipio> carregarMunicipios(UF uf) {
        JSONArray cidades = conversor.buscarCidadesPorUf(uf.getUF());
        List<Municipio> municipios = new ArrayList<>();

        for (int i = 0; i < cidades.length(); i++) {
            JSONObject json = cidades.getJSONObject(i);
            String sigla = uf.getUF();
            String regiao = regioesPorSigla.getOrDefault(sigla, "");

            // caminho no JSON: microrregiao -> mesorregiao -> UF -> regiao
            JSONObject micro = json.optJSONObject("microrregiao");
            JSONObject meso = micro == null ? null : micro.optJSONObject("mesorregiao");
            JSONObject ufJson = meso == null ? null : meso.optJSONObject("UF");
            if (ufJson != null) {
                sigla = ufJson.optString("sigla", sigla);
                JSONObject regiaoJson = ufJson.optJSONObject("regiao");
                if (regiaoJson != null) {
                    regiao = regiaoJson.optString("nome", regiao);
                }
            }

            municipios.add(new Municipio(json.getInt("id"), json.getString("nome"), sigla, regiao));
        }

        municipios.sort(Comparator.comparing(Municipio::getNome, criarCollator()));
        return municipios;
    }

    /**
     * Cria um comparador de textos em português do Brasil, que ordena corretamente
     * palavras com acento (por exemplo, "Pará" antes de "Paraíba").
     * <p>
     * Não recebe parâmetros.
     *
     * @return um {@link Collator} configurado para pt-BR
     */
    private static Collator criarCollator() {
        return Collator.getInstance(Locale.forLanguageTag("pt-BR"));
    }
}
