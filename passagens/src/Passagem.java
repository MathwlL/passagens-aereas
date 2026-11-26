public class Passagem implements Tarifavel {
    private int id;
    private Passageiro passageiro;
    private Voo voo;
    private String assento;
    private Classe classe;

    public Passagem(int id, Passageiro passageiro, Voo voo, String assento, Classe classe) {
        this.id = id; this.passageiro = passageiro; this.voo = voo;
        this.assento = assento; this.classe = classe;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public Passageiro getPassageiro() { return passageiro; }
    public void setPassageiro(Passageiro p) { this.passageiro = p; }
    public Voo getVoo() { return voo; }
    public void setVoo(Voo voo) { this.voo = voo; }
    public String getAssento() { return assento; }
    public void setAssento(String assento) { this.assento = assento; }
    public Classe getClasse() { return classe; }
    public void setClasse(Classe classe) { this.classe = classe; }

    @Override
    public double calcularPreco() {
        return voo.getPreco() * classe.getMultiplicador();
    }

    public void validar() throws AppException {
        if (passageiro == null) throw new AppException("Selecione um passageiro (cadastre um antes).");
        if (voo == null) throw new AppException("Selecione um voo (cadastre um antes).");
        if (assento == null || !assento.matches("\\d{1,3}[A-Fa-f]"))
            throw new AppException("Assento inválido. Use o formato 12A.");
    }
}
