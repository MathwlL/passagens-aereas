/** Classe abstrata: base para qualquer pessoa do sistema. */
public abstract class Pessoa {
    private int id;
    private String nome;
    private String email;

    protected Pessoa(int id, String nome, String email) {
        this.id = id;
        this.nome = nome;
        this.email = email;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /** Cada tipo de pessoa define seu documento. */
    public abstract String getDocumento();

    /** Cada tipo de pessoa define suas regras de validação. */
    public abstract void validar() throws AppException;
}
