package servico;

import java.util.List;

import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Quarto;
import modelo.QuartoLuxo;
import modelo.QuartoSimples;

public class QuartoServico {
    private Repositorio<Quarto> repositorio = new Repositorio<>();
    private ReservaServico reservaServico;

    public QuartoServico(ReservaServico reservaServico) {
        this.reservaServico = reservaServico;
    }

    // CREATE (dois tipos de quarto)
    public Quarto cadastrarSimples(int numero, double valorBase) throws DadosInvalidosException {
        verificarNumeroRepetido(numero);
        Quarto novo = new QuartoSimples(numero, valorBase);
        repositorio.adicionar(novo);
        return novo;
    }

    public Quarto cadastrarLuxo(int numero, double valorBase, boolean temVaranda)
            throws DadosInvalidosException {
        verificarNumeroRepetido(numero);
        Quarto novo = new QuartoLuxo(numero, valorBase, temVaranda);
        repositorio.adicionar(novo);
        return novo;
    }

    // READ
    public List<Quarto> listar() {
        return repositorio.listar();
    }

    public Quarto buscarPorNumero(int numero) {
        return repositorio.buscarPorId(numero);
    }

    // UPDATE
    public void alterarValor(Quarto quarto, double novoValor) throws DadosInvalidosException {
        quarto.setValorBase(novoValor);
    }

    // DELETE
    public void excluir(Quarto quarto) throws OperacaoInvalidaException {
        if (quarto.isOcupado() || reservaServico.temReservaAtiva(quarto)) {
            throw new OperacaoInvalidaException("Esse quarto tem reserva ativa e não pode ser excluído.");
        }
        repositorio.remover(quarto);
    }

    private void verificarNumeroRepetido(int numero) throws DadosInvalidosException {
        if (repositorio.buscarPorId(numero) != null) {
            throw new DadosInvalidosException("Já existe um quarto com o número " + numero + ".");
        }
    }
}