package utfpr.view;

import utfpr.model.Municipio;

import javax.swing.BorderFactory;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.Component;
import java.awt.Frame;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;

public class TelaDetalhesMunicipio extends JDialog {

  
    public TelaDetalhesMunicipio(Frame dono, Municipio municipio) {
        super(dono, "Detalhes do Município", true);

        montarTela(municipio);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setResizable(false);
        pack();
        setLocationRelativeTo(dono);
    }

   
    private void montarTela(Municipio municipio) {
        JPanel painel = new JPanel(new GridBagLayout());
        painel.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

        adicionar(painel, new JLabel("Id:"), 0, 0, 1, false);
        adicionar(painel, criarCampo(String.valueOf(municipio.getId()), 10), 1, 0, 1, false);

        adicionar(painel, new JLabel("Nome:"), 0, 1, 1, false);
        adicionar(painel, criarCampo(municipio.getNome(), 30), 1, 1, 3, true);

        adicionar(painel, new JLabel("UF:"), 0, 2, 1, false);
        adicionar(painel, criarCampo(municipio.getSiglaUF(), 5), 1, 2, 1, false);
        adicionar(painel, new JLabel("Região:"), 2, 2, 1, false);
        adicionar(painel, criarCampo(municipio.getRegiao(), 14), 3, 2, 1, true);

        add(painel);
    }

    private static JTextField criarCampo(String texto, int colunas) {
        JTextField campo = new JTextField(texto, colunas);
        campo.setEditable(false);
        campo.setCaretPosition(0); // mostra o texto desde o começo, mesmo se for longo
        return campo;
    }

    /**
     * Coloca um componente numa posição da grade do formulário.
     * <p>
     * Não retorna valor ({@code void}).
     *
     * @param painel     painel (com {@link GridBagLayout}) que receberá o componente
     * @param componente rótulo ou campo a ser adicionado
     * @param coluna     coluna da grade (começa em 0)
     * @param linha      linha da grade (começa em 0)
     * @param largura    quantas colunas o componente ocupa
     * @param esticar    {@code true} para o componente crescer na horizontal quando houver espaço
     */
    private static void adicionar(JPanel painel, Component componente,
                                  int coluna, int linha, int largura, boolean esticar) {
        GridBagConstraints regras = new GridBagConstraints();
        regras.gridx = coluna;
        regras.gridy = linha;
        regras.gridwidth = largura;
        regras.insets = new Insets(4, 4, 4, 4);
        regras.anchor = GridBagConstraints.WEST;
        if (esticar) {
            regras.fill = GridBagConstraints.HORIZONTAL;
            regras.weightx = 1.0;
        }
        painel.add(componente, regras);
    }
}
