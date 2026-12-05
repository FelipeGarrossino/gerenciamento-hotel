package servico;

import java.util.ArrayList;
import java.util.List;

import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Hospede;

public class HospedeServico {
    private Repositorio<Hospede> repositorio = new Repositorio<>();
    private ReservaServico reservaServico;

    public HospedeServico(ReservaServico reservaServico) {
        this.reservaServico = reservaServico;
    }

    // CREATE
    public Hospede cadastrar(String nome, String cpf, String telefone) throws DadosInvalidosException {
        String cpfNumeros = somenteNumeros(cpf);
        for (Hospede h : repositorio.listar()) {
            if (h.getCpf().equals(cpfNumeros)) {
                throw new DadosInvalidosException("Já existe um hóspede com esse CPF.");
            }
        }
        Hospede novo = new Hospede(nome, cpf, telefone);
        repositorio.adicionar(novo);
        return novo;
    }

    // READ
    public List<Hospede> listar() {
        return repositorio.listar();
    }

    public Hospede buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    public List<Hospede> buscarPorNome(String trecho) {
        List<Hospede> resultado = new ArrayList<>();
        for (Hospede h : repositorio.listar()) {
            if (h.getNome().toLowerCase().contains(trecho.toLowerCase())) {
                resultado.add(h);
            }
        }
        return resultado;
    }

    // UPDATE
    public void alterar(Hospede hospede, String nome, String cpf, String telefone)
            throws DadosInvalidosException {
        String cpfNumeros = somenteNumeros(cpf);
        for (Hospede outro : repositorio.listar()) {
            if (outro != hospede && outro.getCpf().equals(cpfNumeros)) {
                throw new DadosInvalidosException("Já existe outro hóspede com esse CPF.");
            }
        }
        hospede.setNome(nome);
        hospede.setCpf(cpf);
        hospede.setTelefone(telefone);
    }

    // DELETE
    public void excluir(Hospede hospede) throws OperacaoInvalidaException {
        if (reservaServico.temReservaAtiva(hospede)) {
            throw new OperacaoInvalidaException("Esse hóspede tem reserva ativa e não pode ser excluído.");
        }
        repositorio.remover(hospede);
    }

    private String somenteNumeros(String texto) {
        return (texto == null) ? "" : texto.replaceAll("[^0-9]", "");
    }
}