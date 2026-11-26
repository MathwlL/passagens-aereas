import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

/** Classe abstrata (Template Method): tela padrão de CRUD com formulário + tabela. */
public abstract class PainelCrud<T> extends JPanel {
    protected final DefaultTableModel modelo;
    protected final JTable tabela;
    protected final JPanel formulario = new JPanel(new GridBagLayout());
    protected final JTextField txtBusca = new JTextField(15);
    protected List<T> itens = new ArrayList<>();
    protected T selecionado;
    private int linhaForm = 0;

    protected PainelCrud(String[] colunas) {
        super(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        modelo = new DefaultTableModel(colunas, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        tabela = new JTable(modelo);
        tabela.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tabela.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) aoSelecionar();
        });

        JButton btSalvar = new JButton("Salvar");
        JButton btNovo = new JButton("Novo / Limpar");
        JButton btExcluir = new JButton("Excluir");
        JButton btBuscar = new JButton("Buscar");
        btSalvar.addActionListener(e -> salvar());
        btNovo.addActionListener(e -> novo());
        btExcluir.addActionListener(e -> excluir());
        btBuscar.addActionListener(e -> recarregar());

        JPanel botoes = new JPanel(new FlowLayout(FlowLayout.LEFT));
        botoes.add(btSalvar); botoes.add(btNovo); botoes.add(btExcluir);
        botoes.add(new JLabel("   Filtro:")); botoes.add(txtBusca); botoes.add(btBuscar);
        adicionarBotoesExtras(botoes);

        JPanel topo = new JPanel(new BorderLayout());
        topo.add(formulario, BorderLayout.CENTER);
        topo.add(botoes, BorderLayout.SOUTH);

        add(topo, BorderLayout.NORTH);
        add(new JScrollPane(tabela), BorderLayout.CENTER);
    }

    // ---- métodos que cada tela concreta deve implementar ----
    protected abstract List<T> consultar() throws AppException;
    protected abstract Object[] linha(T item);
    protected abstract void gravar() throws AppException;
    protected abstract void remover(T item) throws AppException;
    protected abstract void preencher(T item);
    protected abstract void limpar();

    // ---- ganchos opcionais ----
    protected void adicionarBotoesExtras(JPanel botoes) { }
    protected void aoRecarregar() { }

    protected void adicionarCampo(String rotulo, JComponent campo) {
        GridBagConstraints g = new GridBagConstraints();
        g.insets = new Insets(3, 3, 3, 3);
        g.gridy = linhaForm++;
        g.gridx = 0; g.anchor = GridBagConstraints.EAST;
        formulario.add(new JLabel(rotulo), g);
        g.gridx = 1; g.anchor = GridBagConstraints.WEST;
        g.fill = GridBagConstraints.HORIZONTAL; g.weightx = 1;
        formulario.add(campo, g);
    }

    public void recarregar() {
        try {
            aoRecarregar();
            String filtro = txtBusca.getText().trim().toLowerCase();
            itens = new ArrayList<>();
            modelo.setRowCount(0);
            for (T item : consultar()) {
                Object[] l = linha(item);
                if (!filtro.isEmpty() && !String.join(" ", java.util.Arrays.stream(l)
                        .map(String::valueOf).toArray(String[]::new)).toLowerCase().contains(filtro))
                    continue;
                itens.add(item);
                modelo.addRow(l);
            }
        } catch (AppException ex) {
            erro(ex.getMessage());
        }
    }

    private void aoSelecionar() {
        int i = tabela.getSelectedRow();
        if (i >= 0 && i < itens.size()) {
            selecionado = itens.get(i);
            preencher(selecionado);
        }
    }

    protected void novo() {
        selecionado = null;
        tabela.clearSelection();
        limpar();
    }

    private void salvar() {
        try {
            gravar();
            JOptionPane.showMessageDialog(this, "Registro salvo com sucesso!");
            novo();
            recarregar();
        } catch (AppException ex) {
            erro(ex.getMessage());
        }
    }

    private void excluir() {
        if (selecionado == null) { erro("Selecione um registro na tabela."); return; }
        int r = JOptionPane.showConfirmDialog(this, "Confirma a exclusão?", "Excluir",
                JOptionPane.YES_NO_OPTION);
        if (r != JOptionPane.YES_OPTION) return;
        try {
            remover(selecionado);
            novo();
            recarregar();
        } catch (AppException ex) {
            erro(ex.getMessage());
        }
    }

    protected void erro(String msg) {
        JOptionPane.showMessageDialog(this, msg, "Atenção", JOptionPane.WARNING_MESSAGE);
    }
}
