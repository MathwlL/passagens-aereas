import java.sql.*;
import java.util.*;

public class PassagemDAO implements CrudDAO<Passagem> {

    private static final String SELECT =
        "SELECT p.id AS pid, p.assento, p.classe, "
      + "pa.id, pa.nome, pa.cpf, pa.email, "
      + "v.id AS vid, v.origem, v.destino, v.data, v.preco, v.capacidade "
      + "FROM passagem p JOIN passageiro pa ON pa.id = p.passageiro_id "
      + "JOIN voo v ON v.id = p.voo_id ";

    @Override
    public void inserir(Passagem p) throws AppException {
        p.validar();
        verificarAssento(p);
        String sql = "INSERT INTO passagem (passageiro_id, voo_id, assento, classe) VALUES (?,?,?,?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getPassageiro().getId());
            ps.setInt(2, p.getVoo().getId());
            ps.setString(3, p.getAssento().toUpperCase());
            ps.setString(4, p.getClasse().name());
            ps.executeUpdate();
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public void atualizar(Passagem p) throws AppException {
        p.validar();
        verificarAssento(p);
        String sql = "UPDATE passagem SET passageiro_id=?, voo_id=?, assento=?, classe=? WHERE id=?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getPassageiro().getId());
            ps.setInt(2, p.getVoo().getId());
            ps.setString(3, p.getAssento().toUpperCase());
            ps.setString(4, p.getClasse().name());
            ps.setInt(5, p.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Passagem não encontrada.");
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public void excluir(int id) throws AppException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM passagem WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public Passagem buscarPorId(int id) throws AppException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement(SELECT + "WHERE p.id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public List<Passagem> listar() throws AppException {
        List<Passagem> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery(SELECT + "ORDER BY p.id")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) { throw Conexao.traduzir(e); }
        return lista;
    }

    /** Usa um Set (Collections) para checar assentos já vendidos no voo. */
    private void verificarAssento(Passagem p) throws AppException {
        Set<String> ocupados = new HashSet<>();
        String sql = "SELECT assento FROM passagem WHERE voo_id=? AND id<>?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setInt(1, p.getVoo().getId());
            ps.setInt(2, p.getId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) ocupados.add(rs.getString(1).toUpperCase());
            }
        } catch (SQLException e) { throw Conexao.traduzir(e); }

        if (ocupados.contains(p.getAssento().toUpperCase()))
            throw new AppException("O assento " + p.getAssento().toUpperCase() + " já está ocupado neste voo.");
        if (ocupados.size() >= p.getVoo().getCapacidade())
            throw new AppException("Voo lotado (capacidade: " + p.getVoo().getCapacidade() + ").");
    }

    /** Map (Collections): total vendido por destino, ordenado alfabeticamente. */
    public Map<String, Double> totalPorDestino() throws AppException {
        Map<String, Double> totais = new TreeMap<>();
        for (Passagem p : listar())
            totais.merge(p.getVoo().getDestino(), p.calcularPreco(), Double::sum);
        return totais;
    }

    private Passagem mapear(ResultSet rs) throws SQLException {
        Passageiro pa = new Passageiro(rs.getInt("id"), rs.getString("nome"),
                rs.getString("cpf"), rs.getString("email"));
        Voo v = new Voo(rs.getInt("vid"), rs.getString("origem"), rs.getString("destino"),
                java.time.LocalDate.parse(rs.getString("data")), rs.getDouble("preco"), rs.getInt("capacidade"));
        return new Passagem(rs.getInt("pid"), pa, v, rs.getString("assento"),
                Classe.valueOf(rs.getString("classe")));
    }
}
