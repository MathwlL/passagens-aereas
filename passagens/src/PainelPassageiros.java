import javax.swing.*;
import java.util.List;

public class PainelPassageiros extends PainelCrud<Passageiro> {
    private final PassageiroDAO dao = new PassageiroDAO();
    private final JTextField txtNome = new JTextField(25);
    private final JTextField txtCpf = new JTextField(12);
    private final JTextField txtEmail = new JTextField(25);

    public PainelPassageiros() {
        super(new String[]{"ID", "Nome", "CPF", "E-mail"});
        adicionarCampo("Nome:", txtNome);
        adicionarCampo("CPF (11 dígitos):", txtCpf);
        adicionarCampo("E-mail:", txtEmail);
        recarregar();
    }

    @Override protected List<Passageiro> consultar() throws AppException { return dao.listar(); }

    @Override protected Object[] linha(Passageiro p) {
        return new Object[]{p.getId(), p.getNome(), p.getCpf(), p.getEmail()};
    }

    @Override protected void gravar() throws AppException {
        Passageiro p = selecionado == null ? new Passageiro(0, "", "", "") : selecionado;
        p.setNome(txtNome.getText());
        p.setCpf(txtCpf.getText().trim());
        p.setEmail(txtEmail.getText());
        if (p.getId() == 0) dao.inserir(p); else dao.atualizar(p);
    }

    @Override protected void remover(Passageiro p) throws AppException { dao.excluir(p.getId()); }

    @Override protected void preencher(Passageiro p) {
        txtNome.setText(p.getNome()); txtCpf.setText(p.getCpf()); txtEmail.setText(p.getEmail());
    }

    @Override protected void limpar() { txtNome.setText(""); txtCpf.setText(""); txtEmail.setText(""); }
}
