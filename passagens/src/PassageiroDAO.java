import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class PassageiroDAO implements CrudDAO<Passageiro> {

    @Override
    public void inserir(Passageiro p) throws AppException {
        p.validar();
        String sql = "INSERT INTO passageiro (nome, cpf, email) VALUES (?, ?, ?)";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNome().trim());
            ps.setString(2, p.getCpf());
            ps.setString(3, p.getEmail().trim());
            ps.executeUpdate();
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public void atualizar(Passageiro p) throws AppException {
        p.validar();
        String sql = "UPDATE passageiro SET nome=?, cpf=?, email=? WHERE id=?";
        try (Connection c = Conexao.getConexao(); PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, p.getNome().trim());
            ps.setString(2, p.getCpf());
            ps.setString(3, p.getEmail().trim());
            ps.setInt(4, p.getId());
            if (ps.executeUpdate() == 0) throw new AppException("Passageiro não encontrado.");
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public void excluir(int id) throws AppException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("DELETE FROM passageiro WHERE id=?")) {
            ps.setInt(1, id);
            ps.executeUpdate();
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public Passageiro buscarPorId(int id) throws AppException {
        try (Connection c = Conexao.getConexao();
             PreparedStatement ps = c.prepareStatement("SELECT * FROM passageiro WHERE id=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? mapear(rs) : null;
            }
        } catch (SQLException e) { throw Conexao.traduzir(e); }
    }

    @Override
    public List<Passageiro> listar() throws AppException {
        List<Passageiro> lista = new ArrayList<>();
        try (Connection c = Conexao.getConexao(); Statement st = c.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM passageiro ORDER BY nome")) {
            while (rs.next()) lista.add(mapear(rs));
        } catch (SQLException e) { throw Conexao.traduzir(e); }
        return lista;
    }

    private Passageiro mapear(ResultSet rs) throws SQLException {
        return new Passageiro(rs.getInt("id"), rs.getString("nome"), rs.getString("cpf"), rs.getString("email"));
    }
}
