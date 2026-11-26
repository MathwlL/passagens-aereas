import javax.swing.*;
import java.util.List;
import java.util.Map;

public class PainelPassagens extends PainelCrud<Passagem> {
    private final PassagemDAO dao = new PassagemDAO();
    private final PassageiroDAO passageiroDAO = new PassageiroDAO();
    private final VooDAO vooDAO = new VooDAO();

    private final JComboBox<Passageiro> cbPassageiro = new JComboBox<>();
    private final JComboBox<Voo> cbVoo = new JComboBox<>();
    private final JTextField txtAssento = new JTextField(5);
    private final JComboBox<Classe> cbClasse = new JComboBox<>(Classe.values());
    private final JLabel lblPreco = new JLabel("R$ 0,00");

    public PainelPassagens() {
        super(new String[]{"ID", "Passageiro", "Voo", "Assento", "Classe", "Preço"});
        adicionarCampo("Passageiro:", cbPassageiro);
        adicionarCampo("Voo:", cbVoo);
        adicionarCampo("Assento (ex.: 12A):", txtAssento);
        adicionarCampo("Classe:", cbClasse);
        adicionarCampo("Preço final:", lblPreco);
        cbVoo.addActionListener(e -> atualizarPreco());
        cbClasse.addActionListener(e -> atualizarPreco());
        recarregar();
    }

    @Override
    protected void adicionarBotoesExtras(JPanel botoes) {
        JButton bt = new JButton("Total por destino");
        bt.addActionListener(e -> mostrarResumo());
        botoes.add(bt);
    }

    @Override
    protected void aoRecarregar() {
        try {
            Object ps = cbPassageiro.getSelectedItem();
            Object vs = cbVoo.getSelectedItem();
            cbPassageiro.removeAllItems();
            cbVoo.removeAllItems();
            for (Passageiro p : passageiroDAO.listar()) cbPassageiro.addItem(p);
            for (Voo v : vooDAO.listar()) cbVoo.addItem(v);
            if (ps != null) cbPassageiro.setSelectedItem(ps);
            if (vs != null) cbVoo.setSelectedItem(vs);
        } catch (AppException ex) { erro(ex.getMessage()); }
        atualizarPreco();
    }

    private void atualizarPreco() {
        Voo v = (Voo) cbVoo.getSelectedItem();
        Classe c = (Classe) cbClasse.getSelectedItem();
        lblPreco.setText(v == null || c == null ? "R$ 0,00"
                : String.format("R$ %.2f", v.getPreco() * c.getMultiplicador()));
    }

    private void mostrarResumo() {
        try {
            Map<String, Double> totais = dao.totalPorDestino();
            if (totais.isEmpty()) { JOptionPane.showMessageDialog(this, "Nenhuma passagem vendida."); return; }
            StringBuilder sb = new StringBuilder("Total vendido por destino:\n\n");
            for (Map.Entry<String, Double> e : totais.entrySet())
                sb.append(String.format("%-20s R$ %.2f%n", e.getKey(), e.getValue()));
            JOptionPane.showMessageDialog(this, sb.toString(), "Resumo", JOptionPane.INFORMATION_MESSAGE);
        } catch (AppException ex) { erro(ex.getMessage()); }
    }

    @Override protected List<Passagem> consultar() throws AppException { return dao.listar(); }

    @Override protected Object[] linha(Passagem p) {
        return new Object[]{p.getId(), p.getPassageiro().getNome(), p.getVoo().toString(),
                p.getAssento(), p.getClasse(), String.format("R$ %.2f", p.calcularPreco())};
    }

    @Override protected void gravar() throws AppException {
        Passagem p = selecionado == null ? new Passagem(0, null, null, "", Classe.ECONOMICA) : selecionado;
        p.setPassageiro((Passageiro) cbPassageiro.getSelectedItem());
        p.setVoo((Voo) cbVoo.getSelectedItem());
        p.setAssento(txtAssento.getText().trim());
        p.setClasse((Classe) cbClasse.getSelectedItem());
        if (p.getId() == 0) dao.inserir(p); else dao.atualizar(p);
    }

    @Override protected void remover(Passagem p) throws AppException { dao.excluir(p.getId()); }

    @Override protected void preencher(Passagem p) {
        selecionarPorId(cbPassageiro, p.getPassageiro().getId());
        selecionarPorId(cbVoo, p.getVoo().getId());
        txtAssento.setText(p.getAssento());
        cbClasse.setSelectedItem(p.getClasse());
    }

    private void selecionarPorId(JComboBox<?> cb, int id) {
        for (int i = 0; i < cb.getItemCount(); i++) {
            Object o = cb.getItemAt(i);
            int oid = o instanceof Passageiro ? ((Passageiro) o).getId() : ((Voo) o).getId();
            if (oid == id) { cb.setSelectedIndex(i); return; }
        }
    }

    @Override protected void limpar() { txtAssento.setText(""); cbClasse.setSelectedIndex(0); }
}
