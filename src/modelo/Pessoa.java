package modelo;

import excecao.DadosInvalidosException;

// Classe abstrata: não existe "uma Pessoa" solta, só tipos de pessoa (ex.: Hóspede)
public abstract class Pessoa {
    private String nome;
    private String cpf;
    private String telefone;

    public Pessoa(String nome, String cpf, String telefone) throws DadosInvalidosException {
        setNome(nome);
        setCpf(cpf);
        setTelefone(telefone);
    }

    public String getNome() {
        return nome;
    }

    public void setNome(String nome) throws DadosInvalidosException {
        if (nome == null || nome.trim().isEmpty()) {
            throw new DadosInvalidosException("O nome não pode ficar vazio.");
        }
        this.nome = nome.trim();
    }

    public String getCpf() {
        return cpf;
    }

    public void setCpf(String cpf) throws DadosInvalidosException {
        // remove tudo que não for número (pontos e traço)
        String numeros = (cpf == null) ? "" : cpf.replaceAll("[^0-9]", "");
        if (numeros.length() != 11) {
            throw new DadosInvalidosException("O CPF deve ter 11 números.");
        }
        this.cpf = numeros;
    }

    public String getTelefone() {
        return telefone;
    }

    public void setTelefone(String telefone) throws DadosInvalidosException {
        if (telefone == null || telefone.trim().isEmpty()) {
            throw new DadosInvalidosException("O telefone não pode ficar vazio.");
        }
        this.telefone = telefone.trim();
    }

    // Cada subclasse diz qual é o seu tipo
    public abstract String getTipo();
}