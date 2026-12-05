package servico;

import java.time.LocalDate;
import java.util.List;

import excecao.DadosInvalidosException;
import excecao.OperacaoInvalidaException;
import modelo.Hospede;
import modelo.Quarto;
import modelo.Reserva;
import modelo.StatusReserva;

public class ReservaServico {
    private Repositorio<Reserva> repositorio = new Repositorio<>();

    // CREATE
    public Reserva criar(Hospede hospede, Quarto quarto, LocalDate entrada, LocalDate saida)
            throws DadosInvalidosException, OperacaoInvalidaException {
        if (entrada == null || saida == null || !saida.isAfter(entrada)) {
            throw new DadosInvalidosException("A saída deve ser depois da entrada.");
        }
        if (quarto != null && temConflito(quarto, entrada, saida, null)) {
            throw new OperacaoInvalidaException("Esse quarto já está reservado nesse período.");
        }
        Reserva nova = new Reserva(hospede, quarto, entrada, saida);
        repositorio.adicionar(nova);
        return nova;
    }

    // READ
    public List<Reserva> listar() {
        return repositorio.listar();
    }

    public Reserva buscarPorId(int id) {
        return repositorio.buscarPorId(id);
    }

    // UPDATE
    public void alterarDatas(Reserva reserva, LocalDate entrada, LocalDate saida)
            throws DadosInvalidosException, OperacaoInvalidaException {
        if (reserva.getStatus() != StatusReserva.RESERVADA) {
            throw new OperacaoInvalidaException("Só dá para alterar reservas com status RESERVADA.");
        }
        if (entrada == null || saida == null || !saida.isAfter(entrada)) {
            throw new DadosInvalidosException("A saída deve ser depois da entrada.");
        }
        if (temConflito(reserva.getQuarto(), entrada, saida, reserva)) {
            throw new OperacaoInvalidaException("Esse quarto já está reservado nesse período.");
        }
        reserva.alterarDatas(entrada, saida);
    }

    // DELETE
    public void excluir(Reserva reserva) throws OperacaoInvalidaException {
        if (reserva.getStatus() == StatusReserva.HOSPEDADO) {
            throw new OperacaoInvalidaException("Faça o check-out antes de excluir a reserva.");
        }
        repositorio.remover(reserva);
    }

    public void cancelar(Reserva reserva) throws OperacaoInvalidaException {
        if (reserva.getStatus() != StatusReserva.RESERVADA) {
            throw new OperacaoInvalidaException("Só dá para cancelar reservas com status RESERVADA.");
        }
        reserva.setStatus(StatusReserva.CANCELADA);
    }

    public void fazerCheckIn(Reserva reserva) throws OperacaoInvalidaException {
        if (reserva.getStatus() != StatusReserva.RESERVADA) {
            throw new OperacaoInvalidaException("Só dá para fazer check-in de reservas com status RESERVADA.");
        }
        if (reserva.getQuarto().isOcupado()) {
            throw new OperacaoInvalidaException("O quarto ainda está ocupado por outro hóspede.");
        }
        reserva.getQuarto().setOcupado(true);
        reserva.setStatus(StatusReserva.HOSPEDADO);
    }

    // Devolve o valor total da hospedagem
    public double fazerCheckOut(Reserva reserva) throws OperacaoInvalidaException {
        if (reserva.getStatus() != StatusReserva.HOSPEDADO) {
            throw new OperacaoInvalidaException("Só dá para fazer check-out de quem está hospedado.");
        }
        reserva.getQuarto().setOcupado(false);
        reserva.setStatus(StatusReserva.FINALIZADA);
        return reserva.calcularTotal();
    }

    public boolean temReservaAtiva(Hospede hospede) {
        for (Reserva r : repositorio.listar()) {
            if (r.getHospede() == hospede && r.isAtiva()) {
                return true;
            }
        }
        return false;
    }

    public boolean temReservaAtiva(Quarto quarto) {
        for (Reserva r : repositorio.listar()) {
            if (r.getQuarto() == quarto && r.isAtiva()) {
                return true;
            }
        }
        return false;
    }

    // Duas reservas se sobrepõem quando uma começa antes da outra terminar
    // e termina depois da outra começar
    private boolean temConflito(Quarto quarto, LocalDate entrada, LocalDate saida, Reserva ignorar) {
        for (Reserva r : repositorio.listar()) {
            if (r == ignorar || r.getQuarto() != quarto || !r.isAtiva()) {
                continue;
            }
            if (entrada.isBefore(r.getDataSaida()) && saida.isAfter(r.getDataEntrada())) {
                return true;
            }
        }
        return false;
    }
}