package utfpr.model;

public class UF {
    private int id;
    private String nome;
    private String UF;

    public int getId() {
        return id;
    }

    public String getUF() {
        return UF;
    }

    public String getNome() {
        return nome;
    }

    public UF(int id, String nome, String UF){
        this.id = id;
        this.nome = nome;
        this.UF = UF;
    }

    /**
     * Texto usado para mostrar a UF na tela, no formato "Nome (SIGLA)".
     * Por exemplo: "Rondônia (RO)".
     *
     * @return o nome da UF seguido da sigla entre parênteses
     */
    @Override
    public String toString() {
        return nome + " (" + getUF() + ")";
    }
}
