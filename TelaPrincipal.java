package utfpr.view;

import utfpr.model.Municipio;
import utfpr.model.UF;
import utfpr.model.LocalidadesService;

import javax.swing.BorderFactory;
import javax.swing.DefaultListModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.ListSelectionModel;
import javax.swing.SwingWorker;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Tela 1: mostra a lista de UFs, carrega os municípios da UF escolhida e, ao selecionar
 * um município, abre a {@link TelaDetalhesMunicipio} (Tela 2) com os dados dele.
 * <p>
 * A busca de dados é feita em segundo plano ({@link SwingWorker}) para a janela não travar.
 */
public class TelaPrincipal extends JFrame {

    private final LocalidadesService servico;

    private final JComboBox<UF> cbUf = new JComboBox<>();
    private final JButton btnCarregar = new JButton("Carregar");
    private final DefaultListModel<Municipio> modeloMunicipios = new DefaultListModel<>();
    private final JList<Municipio> listaMunicipios = new JList<>(modeloMunicipios);
    private final JLabel lblStatus = new JLabel(" ");

    /**
     * Cria a tela principal usando o serviço padrão, que consulta a API real do IBGE.
     * <p>
     * Não recebe parâmetros. Por ser um construtor, não possui tipo de retorno.
     */
    public TelaPrincipal() {
        this(new LocalidadesService());
    }

    /**
     * Cria a tela principal usando o serviço informado: monta a interface, liga os
     * eventos e inicia o carregamento da lista de UFs.
     * <p>
     * Por ser um construtor, não possui tipo de retorno.
     *
     * @param servico serviço que fornece as UFs e os municípios
     */
    public TelaPrincipal(LocalidadesService servico) {
        super("UF e Municípios");
        this.servico = servico;

        montarTela();
        configurarEventos();
        carregarUfs();
    }

    // ------------------------------------------------------------------ layout

    /**
     * Monta a interface: linha com o combo de UFs e o botão Carregar no topo, a lista de
     * municípios (com rolagem) no centro e a mensagem de status no rodapé.
     * <p>
     * Não recebe parâmetros e não retorna valor ({@code void}).
     */
    private void montarTela() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(420, 460);
        setMinimumSize(new Dimension(360, 320));
        setLocationRelativeTo(null);

        // o combo só funciona depois que as UFs chegarem da API
        cbUf.setPrototypeDisplayValue(new UF(0, "Rio Grande do Norte", "RN"));
        cbUf.setEnabled(false);
        btnCarregar.setEnabled(false);
        listaMunicipios.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel topo = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 8));
        topo.add(new JLabel("UF:"));
        topo.add(cbUf);
        topo.add(btnCarregar);

        JPanel centro = new JPanel(new BorderLayout(0, 4));
        centro.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        centro.add(new JLabel("Municípios:"), BorderLayout.NORTH);
        centro.add(new JScrollPane(listaMunicipios), BorderLayout.CENTER);

        lblStatus.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        add(topo, BorderLayout.NORTH);
        add(centro, BorderLayout.CENTER);
        add(lblStatus, BorderLayout.SOUTH);
    }

    /**
     * Liga os eventos: o botão Carregar busca os municípios da UF escolhida e a seleção
     * de um município na lista abre a tela de detalhes.
     * <p>
     * Não recebe parâmetros e não retorna valor ({@code void}).
     */
    private void configurarEventos() {
        btnCarregar.addActionListener(e -> carregarMunicipios());

        listaMunicipios.addListSelectionListener(e -> {
            // o Swing avisa duas vezes por clique; só vale o aviso final
            if (e.getValueIsAdjusting()) {
                return;
            }
            Municipio selecionado = listaMunicipios.getSelectedValue();
            if (selecionado != null) { // fica nulo quando a lista é limpa
                abrirDetalhes(selecionado);
            }
        });
    }

    // ------------------------------------------------------------------ carregamento das UFs

    /**
     * Busca as UFs em segundo plano e, ao terminar, preenche o combo e libera o botão.
     * Em caso de falha, mostra uma mensagem de erro.
     * <p>
     * Não recebe parâmetros e não retorna valor ({@code void}).
     */
    private void carregarUfs() {
        definirOcupado(true, "Carregando UFs...");

        new SwingWorker<List<UF>, Void>() {
            /**
             * Executa em segundo plano: pede ao serviço a lista de UFs. Não mexe na interface.
             *
             * @return lista de UFs, ordenada por nome
             */
            @Override
            protected List<UF> doInBackground() {
                return servico.carregarUfs();
            }

            /**
             * Executa na thread da interface quando o trabalho termina: preenche o combo
             * e atualiza o rodapé; se houve erro, avisa o usuário.
             * <p>
             * Não recebe parâmetros e não retorna valor ({@code void}).
             */
            @Override
            protected void done() {
                try {
                    for (UF uf : get()) {
                        cbUf.addItem(uf);
                    }
                    definirOcupado(false, "Escolha uma UF e clique em \"Carregar\".");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    definirOcupado(false, "Carregamento interrompido.");
                } catch (ExecutionException ex) {
                    definirOcupado(false, "Não foi possível carregar as UFs.");
                    mostrarErro("Erro ao carregar as UFs", ex);
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ carregamento dos municípios

    /**
     * Busca, em segundo plano, os municípios da UF selecionada no combo e os mostra na lista.
     * Se nenhuma UF estiver selecionada, não faz nada.
     * <p>
     * Não recebe parâmetros e não retorna valor ({@code void}).
     */
    private void carregarMunicipios() {
        final UF uf = (UF) cbUf.getSelectedItem();
        if (uf == null) {
            return;
        }

        modeloMunicipios.clear();
        definirOcupado(true, "Carregando municípios de " + uf.getNome() + "...");

        new SwingWorker<List<Municipio>, Void>() {
            /**
             * Executa em segundo plano: pede ao serviço os municípios da UF escolhida.
             *
             * @return lista de municípios da UF, ordenada por nome
             */
            @Override
            protected List<Municipio> doInBackground() {
                return servico.carregarMunicipios(uf);
            }

            /**
             * Executa na thread da interface quando o trabalho termina: preenche a lista
             * e atualiza o rodapé; se houve erro, avisa o usuário.
             * <p>
             * Não recebe parâmetros e não retorna valor ({@code void}).
             */
            @Override
            protected void done() {
                try {
                    List<Municipio> municipios = get();
                    modeloMunicipios.addAll(municipios);
                    definirOcupado(false, municipios.size() + " municípios em " + uf.getNome()
                            + ". Clique em um para ver os detalhes.");
                } catch (InterruptedException ex) {
                    Thread.currentThread().interrupt();
                    definirOcupado(false, "Carregamento interrompido.");
                } catch (ExecutionException ex) {
                    definirOcupado(false, "Não foi possível carregar os municípios.");
                    mostrarErro("Erro ao carregar os municípios", ex);
                }
            }
        }.execute();
    }

    // ------------------------------------------------------------------ tela de detalhes e utilidades

    /**
     * Abre a Tela 2 com os dados do município. Como a janela é modal, o método só
     * continua quando ela for fechada; então a seleção da lista é limpa, para que
     * o mesmo município possa ser clicado de novo.
     * <p>
     * Não retorna valor ({@code void}).
     *
     * @param municipio município selecionado na lista
     */
    private void abrirDetalhes(Municipio municipio) {
        new TelaDetalhesMunicipio(this, municipio).setVisible(true);
        listaMunicipios.clearSelection();
    }

    /**
     * Alterna a tela entre os estados "ocupado" e "livre": liga ou desliga o combo e o
     * botão (só ficam ativos quando livres e com UFs carregadas) e atualiza o rodapé.
     * <p>
     * Não retorna valor ({@code void}).
     *
     * @param ocupado  {@code true} enquanto há uma busca em andamento; {@code false} quando termina
     * @param mensagem texto a exibir no rodapé
     */
    private void definirOcupado(boolean ocupado, String mensagem) {
        boolean liberar = !ocupado && cbUf.getItemCount() > 0;
        cbUf.setEnabled(liberar);
        btnCarregar.setEnabled(liberar);
        lblStatus.setText(mensagem);
    }

    /**
     * Mostra uma janela de erro para o usuário. O erro verdadeiro é extraído da
     * {@link ExecutionException}, que apenas "embrulha" a exceção lançada no
     * trabalho em segundo plano.
     * <p>
     * Não retorna valor ({@code void}).
     *
     * @param titulo título da janela de erro
     * @param ex     exceção recebida do {@link SwingWorker}; sua causa é exibida na mensagem
     */
    private void mostrarErro(String titulo, ExecutionException ex) {
        Throwable causa = ex.getCause() != null ? ex.getCause() : ex;
        JOptionPane.showMessageDialog(this,
                "Verifique sua conexão com a internet.\n\nDetalhe: " + causa,
                titulo, JOptionPane.ERROR_MESSAGE);
    }
}
