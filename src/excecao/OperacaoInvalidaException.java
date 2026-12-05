package excecao;

// Usada quando os dados estão certos, mas a operação não pode ser feita
// (ex.: fazer check-in num quarto ocupado)
public class OperacaoInvalidaException extends Exception {
    public OperacaoInvalidaException(String mensagem) {
        super(mensagem);
    }
}