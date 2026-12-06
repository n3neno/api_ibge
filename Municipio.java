package utfpr.model;

public class Municipio {

    private int id;
    private String nome;
    private String siglaUF;
    private String regiao;

    public Municipio(int id, String nome, String siglaUF, String regiao){
        this.id = id;
        this.nome = nome;
        this.siglaUF = siglaUF;
        this.regiao = regiao;
    }


    public int getId() {
        return id;
    }

    public String getNome() {
        return nome;
    }

    public String getSiglaUF() {
        return siglaUF;
    }

    public String getRegiao() {
        return regiao;
    }

    /**
     * Texto usado para mostrar o município na lista da tela: apenas o nome.
     *
     * @return o nome do município
     */
    @Override
    public String toString() {
        return nome;
    }
}
