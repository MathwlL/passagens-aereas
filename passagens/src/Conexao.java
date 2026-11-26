import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Conexao {
    private static final String URL = "jdbc:sqlite:passagens.db";

    private Conexao() { }

    public static Connection getConexao() throws AppException {
        try {
            Connection c = DriverManager.getConnection(URL);
            try (Statement st = c.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            return c;
        } catch (SQLException e) {
            throw new AppException("Não foi possível conectar ao banco. Verifique o driver SQLite no classpath.", e);
        }
    }

    public static void criarTabelas() throws AppException {
        try (Connection c = getConexao(); Statement st = c.createStatement()) {
            st.execute("CREATE TABLE IF NOT EXISTS passageiro ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, nome TEXT NOT NULL,"
                + "cpf TEXT NOT NULL UNIQUE, email TEXT NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS voo ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT, origem TEXT NOT NULL,"
                + "destino TEXT NOT NULL, data TEXT NOT NULL,"
                + "preco REAL NOT NULL, capacidade INTEGER NOT NULL)");
            st.execute("CREATE TABLE IF NOT EXISTS passagem ("
                + "id INTEGER PRIMARY KEY AUTOINCREMENT,"
                + "passageiro_id INTEGER NOT NULL REFERENCES passageiro(id),"
                + "voo_id INTEGER NOT NULL REFERENCES voo(id),"
                + "assento TEXT NOT NULL, classe TEXT NOT NULL,"
                + "UNIQUE (voo_id, assento))");
        } catch (SQLException e) {
            throw new AppException("Erro ao criar tabelas: " + e.getMessage(), e);
        }
    }

    /** Converte erros SQL em mensagens amigáveis. */
    public static AppException traduzir(SQLException e) {
        String m = e.getMessage() == null ? "" : e.getMessage();
        if (m.contains("UNIQUE"))
            return new AppException("Registro duplicado (CPF ou assento já utilizado).", e);
        if (m.contains("FOREIGN KEY"))
            return new AppException("Operação bloqueada: existem registros vinculados (ex.: passagens).", e);
        return new AppException("Erro de banco de dados: " + m, e);
    }
}
