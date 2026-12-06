package utfpr.converter;

import org.json.JSONArray;
import utfpr.http.ClienteHttp;

public class JsonConverter {

    private  ClienteHttp clienteHttp = new ClienteHttp();

    private String url = "https://servicodados.ibge.gov.br/api/v1/localidades/estados/%s/municipios";
    private String estados = "https://servicodados.ibge.gov.br/api/v1/localidades/estados";

    public JSONArray buscarCidades() {
        String resposta = clienteHttp.buscaDados(url);

        return new JSONArray(resposta);
    }

    public JSONArray buscarCidadesPorUf(String UF) {

        String resposta = clienteHttp.buscaDados(String.format(url, UF));

        return new JSONArray(resposta);
    }

    public JSONArray buscarEstados(){
        String resposta = clienteHttp.buscaDados(estados);
        return new JSONArray(resposta);
    }

}