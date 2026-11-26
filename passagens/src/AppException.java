/** Exceção checada da aplicação (validações e erros de banco). */
public class AppException extends Exception {
    public AppException(String mensagem) { super(mensagem); }
    public AppException(String mensagem, Throwable causa) { super(mensagem, causa); }
}
