/** Classe tarifária da passagem. */
public enum Classe {
    ECONOMICA("Econômica", 1.0),
    EXECUTIVA("Executiva", 2.5),
    PRIMEIRA("Primeira", 4.0);

    private final String descricao;
    private final double multiplicador;

    Classe(String descricao, double multiplicador) {
        this.descricao = descricao;
        this.multiplicador = multiplicador;
    }

    public double getMultiplicador() { return multiplicador; }
    @Override public String toString() { return descricao; }
}
