package modelo;

import excecao.DadosInvalidosException;

// Herança: Hospede É UMA Pessoa
public class Hospede extends Pessoa implements Cadastravel {
    private static int contador = 1; // gera o id automaticamente
    private int id;

    public Hospede(String nome, String cpf, String telefone) throws DadosInvalidosException {
        super(nome, cpf, telefone);
        this.id = contador++;
    }

    @Override
    public int getId() {
        return id;
    }

    @Override
    public String getTipo() {
        return "Hóspede";
    }

    @Override
    public String getDescricao() {
        return id + " - " + getNome() + " (CPF: " + getCpf() + ")";
    }
    @Override
    public String toString() {
        return getDescricao();
    }
}