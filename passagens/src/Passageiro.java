public class Passageiro extends Pessoa {
    private String cpf;

    public Passageiro(int id, String nome, String cpf, String email) {
        super(id, nome, email);
        this.cpf = cpf;
    }

    public String getCpf() { return cpf; }
    public void setCpf(String cpf) { this.cpf = cpf; }

    @Override public String getDocumento() { return cpf; }

    @Override
    public void validar() throws AppException {
        if (getNome() == null || getNome().trim().length() < 3)
            throw new AppException("Nome deve ter ao menos 3 caracteres.");
        if (cpf == null || !cpf.matches("\\d{11}"))
            throw new AppException("CPF deve conter 11 dígitos numéricos.");
        if (getEmail() == null || !getEmail().contains("@"))
            throw new AppException("E-mail inválido.");
    }

    @Override public String toString() { return getNome() + " - " + cpf; }
}
