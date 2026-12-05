package modelo;

import excecao.DadosInvalidosException;

public class QuartoSimples extends Quarto {

    public QuartoSimples(int numero, double valorBase) throws DadosInvalidosException {
        super(numero, valorBase);
    }

    @Override
    public String getTipo() {
        return "Simples";
    }

    @Override
    public double calcularDiaria() {
        return getValorBase(); // quarto simples cobra só o valor base
    }
}