package modelo;

import excecao.DadosInvalidosException;

public class QuartoLuxo extends Quarto {
    private boolean temVaranda;

    public QuartoLuxo(int numero, double valorBase, boolean temVaranda) throws DadosInvalidosException {
        super(numero, valorBase);
        this.temVaranda = temVaranda;
    }

    public boolean isTemVaranda() {
        return temVaranda;
    }

    @Override
    public String getTipo() {
        return "Luxo";
    }

    @Override
    public double calcularDiaria() {
        double valor = getValorBase() * 1.8; // luxo custa 80% a mais
        if (temVaranda) {
            valor += 50; // adicional da varanda
        }
        return valor;
    }
}