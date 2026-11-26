import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class VooDAO implements CrudDAO<Voo> {

    @Override
    public void inserir(Voo v) throws AppException {
        v.validar();
        String sql = "INSERT INTO voo (origem, destino, data, preco, capacidade) VALUES (?,?,?,?,?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, v);
            ps.executeUpdate();
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public void atualizar(Voo v) throws AppException {
        v.validar();
        String sql = "UPDATE voo SET origem=?, destino=?, data=?, preco=?, capacidade=? WHERE id=?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            preencher(ps, v);
            ps.setInt(6, v.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Voo não encontrado.");
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public void excluir(int id) throws AppException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM voo WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public Voo buscarPorId(int id) throws AppException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM voo WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public List<Voo> listar() throws AppException {
        List<Voo> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM voo ORDER BY data")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) { throw Conexao.traduzir(e); }
        return lista;
    }

    private void preencher(PreparedStatement ps, Voo v) throws SQLException {
        ps.setString(1, v.getOrigem().trim());
        ps.setString(2, v.getDestino().trim());
        ps.setString(3, v.getData().toString());
        ps.setDouble(4, v.getPreco());
        ps.setInt(5, v.getCapacidade());
    }

    static Voo mapear(ResultSet rs) throws SQLException {
        return new Voo(rs.getInt("id"), rs.getString("origem"), rs.getString("destino"),
                LocalDate.parse(rs.getString("data")), rs.getDouble("preco"), rs.getInt("capacidade"));
    }
}
