import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

public class Voo {
    public static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private String origem;
    private String destino;
    private LocalDate data;
    private double preco;
    private int capacidade;

    public Voo(int id, String origem, String destino, LocalDate data, double preco, int capacidade) {
        this.id = id; this.origem = origem; this.destino = destino;
        this.data = data; this.preco = preco; this.capacidade = capacidade;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getOrigem() { return origem; }
    public void setOrigem(String origem) { this.origem = origem; }
    public String getDestino() { return destino; }
    public void setDestino(String destino) { this.destino = destino; }
    public LocalDate getData() { return data; }
    public void setData(LocalDate data) { this.data = data; }
    public double getPreco() { return preco; }
    public void setPreco(double preco) { this.preco = preco; }
    public int getCapacidade() { return capacidade; }
    public void setCapacidade(int capacidade) { this.capacidade = capacidade; }

    public void validar() throws AppException {
        if (origem == null || origem.trim().isEmpty() || destino == null || destino.trim().isEmpty())
            throw new AppException("Origem e destino são obrigatórios.");
        if (origem.trim().equalsIgnoreCase(destino.trim()))
            throw new AppException("Origem e destino devem ser diferentes.");
        if (data == null) throw new AppException("Data é obrigatória.");
        if (preco <= 0) throw new AppException("Preço deve ser maior que zero.");
        if (capacidade <= 0) throw new AppException("Capacidade deve ser maior que zero.");
    }

    @Override
    public String toString() {
        return "#" + id + " " + origem + " → " + destino + " (" + data.format(FORMATO) + ")";
    }
}
