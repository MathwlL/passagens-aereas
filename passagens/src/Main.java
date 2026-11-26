import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            Conexao.criarTabelas();
        } catch (AppException e) {
            JOptionPane.showMessageDialog(null, e.getMessage(), "Erro fatal", JOptionPane.ERROR_MESSAGE);
            return;
        }
        SwingUtilities.invokeLater(() -> {
            JFrame f = new JFrame("Compra de Passagem Aérea");
            f.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

            PainelPassageiros pPass = new PainelPassageiros();
            PainelVoos pVoos = new PainelVoos();
            PainelPassagens pPassagens = new PainelPassagens();

            JTabbedPane abas = new JTabbedPane();
            abas.addTab("Passageiros", pPass);
            abas.addTab("Voos", pVoos);
            abas.addTab("Passagens (Compra)", pPassagens);
            abas.addChangeListener(e -> {
                if (abas.getSelectedComponent() instanceof PainelCrud)
                    ((PainelCrud<?>) abas.getSelectedComponent()).recarregar();
            });

            f.add(abas);
            f.setSize(900, 560);
            f.setLocationRelativeTo(null);
            f.setVisible(true);
        });
    }
}
