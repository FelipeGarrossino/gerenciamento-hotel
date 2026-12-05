package modelo;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

import excecao.DadosInvalidosException;

public class Reserva implements Cadastravel {
    private static int contador = 1;
    private static final DateTimeFormatter FORMATO = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    private int id;
    private Hospede hospede;
    private Quarto quarto;
    private LocalDate dataEntrada;
    private LocalDate dataSaida;
    private StatusReserva status;

    public Reserva(Hospede hospede, Quarto quarto, LocalDate dataEntrada, LocalDate dataSaida)
            throws DadosInvalidosException {
        if (hospede == null) {
            throw new DadosInvalidosException("Selecione um hóspede.");
        }
        if (quarto == null) {
            throw new DadosInvalidosException("Selecione um quarto.");
        }
        validarDatas(dataEntrada, dataSaida);
        this.hospede = hospede;
        this.quarto = quarto;
        this.dataEntrada = dataEntrada;
        this.dataSaida = dataSaida;
        this.status = StatusReserva.RESERVADA;
        this.id = contador++;
    }

    private void validarDatas(LocalDate entrada, LocalDate saida) throws DadosInvalidosException {
        if (entrada == null || saida == null) {
            throw new DadosInvalidosException("Informe as datas de entrada e saída.");
        }
        if (!saida.isAfter(entrada)) {
            throw new DadosInvalidosException("A saída deve ser depois da entrada.");
        }
    }

    public void alterarDatas(LocalDate entrada, LocalDate saida) throws DadosInvalidosException {
        validarDatas(entrada, saida);
        this.dataEntrada = entrada;
        this.dataSaida = saida;
    }

    public int calcularDias() {
        return (int) ChronoUnit.DAYS.between(dataEntrada, dataSaida);
    }

    // Aqui o polimorfismo aparece de novo: quarto.calcularDiaria()
    // executa a versão do QuartoSimples ou do QuartoLuxo
    public double calcularTotal() {
        return calcularDias() * quarto.calcularDiaria();
    }

    public boolean isAtiva() {
        return status == StatusReserva.RESERVADA || status == StatusReserva.HOSPEDADO;
    }

    public Hospede getHospede() {
        return hospede;
    }

    public Quarto getQuarto() {
        return quarto;
    }

    public LocalDate getDataEntrada() {
        return dataEntrada;
    }

    public LocalDate getDataSaida() {
        return dataSaida;
    }

    public StatusReserva getStatus() {
        return status;
    }

    public void setStatus(StatusReserva status) {
        this.status = status;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getDescricao() {
        return "Reserva " + id + " - " + hospede.getNome() + " - Quarto " + quarto.getNumero()
                + " (" + dataEntrada.format(FORMATO) + " a " + dataSaida.format(FORMATO)
                + ") [" + status + "]";
    }
}