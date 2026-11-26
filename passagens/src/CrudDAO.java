import java.util.List;

public interface CrudDAO<T> {
    void inserir(T obj) throws AppException;
    void atualizar(T obj) throws AppException;
    void excluir(int id) throws AppException;
    T buscarPorId(int id) throws AppException;
    List<T> listar() throws AppException;
}
