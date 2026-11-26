import javax.swing.*;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class PainelVoos extends PainelCrud<Voo> {
    private final VooDAO dao = new VooDAO();
    private final JTextField txtOrigem = new JTextField(15);
    private final JTextField txtDestino = new JTextField(15);
    private final JTextField txtData = new JTextField(10);
    private final JTextField txtPreco = new JTextField(10);
    private final JTextField txtCapacidade = new JTextField(5);

    public PainelVoos() {
        super(new String[]{"ID", "Origem", "Destino", "Data", "Preço base", "Capacidade"});
        adicionarCampo("Origem:", txtOrigem);
        adicionarCampo("Destino:", txtDestino);
        adicionarCampo("Data (dd/MM/aaaa):", txtData);
        adicionarCampo("Preço base (R$):", txtPreco);
        adicionarCampo("Capacidade (assentos):", txtCapacidade);
        recarregar();
    }

    @Override protected List<Voo> consultar() throws AppException { return dao.listar(); }

    @Override protected Object[] linha(Voo v) {
        return new Object[]{v.getId(), v.getOrigem(), v.getDestino(),
                v.getData().format(Voo.FORMATO), String.format("R$ %.2f", v.getPreco()), v.getCapacidade()};
    }

    @Override protected void gravar() throws AppException {
        Voo v = selecionado == null ? new Voo(0, "", "", null, 0, 0) : selecionado;
        try {
            v.setOrigem(txtOrigem.getText());
            v.setDestino(txtDestino.getText());
            v.setData(LocalDate.parse(txtData.getText().trim(), Voo.FORMATO));
            v.setPreco(Double.parseDouble(txtPreco.getText().trim().replace(',', '.')));
            v.setCapacidade(Integer.parseInt(txtCapacidade.getText().trim()));
        } catch (DateTimeParseException e) {
            throw new AppException("Data inválida. Use dd/MM/aaaa.", e);
        } catch (NumberFormatException e) {
            throw new AppException("Preço ou capacidade com formato numérico inválido.", e);
        }
        if (v.getId() == 0) dao.inserir(v); else dao.atualizar(v);
    }

    @Override protected void remover(Voo v) throws AppException { dao.excluir(v.getId()); }

    @Override protected void preencher(Voo v) {
        txtOrigem.setText(v.getOrigem()); txtDestino.setText(v.getDestino());
        txtData.setText(v.getData().format(Voo.FORMATO));
        txtPreco.setText(String.valueOf(v.getPreco()));
        txtCapacidade.setText(String.valueOf(v.getCapacidade()));
    }

    @Override protected void limpar() {
        txtOrigem.setText(""); txtDestino.setText(""); txtData.setText("");
        txtPreco.setText(""); txtCapacidade.setText("");
    }
}
