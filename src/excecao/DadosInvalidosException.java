package excecao;

// Exceção nossa, usada quando o usuário digita algo inválido
public class DadosInvalidosException extends Exception {
    public DadosInvalidosException(String mensagem) {
        super(mensagem);
    }
}