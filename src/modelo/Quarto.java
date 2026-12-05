package modelo;

import excecao.DadosInvalidosException;

// Classe abstrata: todo quarto é Simples ou Luxo, nunca "um quarto genérico"
public abstract class Quarto implements Cadastravel {
    private int numero;
    private double valorBase;
    private boolean ocupado;

    public Quarto(int numero, double valorBase) throws DadosInvalidosException {
        if (numero <= 0) {
            throw new DadosInvalidosException("O número do quarto deve ser maior que zero.");
        }
        if (valorBase <= 0) {
            throw new DadosInvalidosException("O valor da diária deve ser maior que zero.");
        }
        this.numero = numero;
        this.valorBase = valorBase;
        this.ocupado = false;
    }

    public int getNumero() {
        return numero;
    }

    public double getValorBase() {
        return valorBase;
    }

    public void setValorBase(double valorBase) throws DadosInvalidosException {
        if (valorBase <= 0) {
            throw new DadosInvalidosException("O valor da diária deve ser maior que zero.");
        }
        this.valorBase = valorBase;
    }

    public boolean isOcupado() {
        return ocupado;
    }

    public void setOcupado(boolean ocupado) {
        this.ocupado = ocupado;
    }

    @Override
    public int getId() {
        return numero;
    }

    @Override
    public String getDescricao() {
        String situacao = ocupado ? "OCUPADO" : "LIVRE";
        return "Quarto " + numero + " (" + getTipo() + ") - R$ "
                + String.format("%.2f", calcularDiaria()) + " [" + situacao + "]";
    }

    // Cada tipo de quarto implementa do seu jeito (polimorfismo)
    public abstract String getTipo();

    public abstract double calcularDiaria();
    @Override
    public String toString() {
        return getDescricao();
    }
}