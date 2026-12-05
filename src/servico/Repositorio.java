package servico;

import java.util.ArrayList;
import java.util.List;

import modelo.Cadastravel;

// Classe genérica: o <T> vira Hospede, Quarto ou Reserva, conforme o uso.
// "extends Cadastravel" garante que todo T tem getId() e getDescricao().
public class Repositorio<T extends Cadastravel> {
    private List<T> itens = new ArrayList<>();

    public void adicionar(T item) {
        itens.add(item);
    }

    public List<T> listar() {
        return new ArrayList<>(itens); // devolve uma cópia, para proteger a lista original
    }

    public T buscarPorId(int id) {
        for (T item : itens) {
            if (item.getId() == id) {
                return item;
            }
        }
        return null; // não achou
    }

    public boolean remover(T item) {
        return itens.remove(item);
    }
}