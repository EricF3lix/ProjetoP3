package repositories;

import java.util.ArrayList;
import java.util.List;

import entidades.Item;

public class JPAItemRepositorioDAO implements IItemRepositorioDAO {

    private final JPAGenericDAO manipulaArquivo;

    public JPAItemRepositorioDAO() {
        manipulaArquivo = new JPAGenericDAO();
    }

    @Override
    public boolean adicionar(Item item) {
        return manipulaArquivo.escrever(item);
    }

    @Override
    public List<Item> listarTodos() {
        return manipulaArquivo.carregarTudo(Item.class);
    }

    @Override
    public List<Item> buscarItens(String tipofiltro, String filtro) {
        if ("id".equalsIgnoreCase(tipofiltro)) {
            List<Item> lista = new ArrayList<>();
            try {
                Item encontrado = manipulaArquivo.buscaUnica(Item.class, Integer.parseInt(filtro));
                if (encontrado != null) {
                    lista.add(encontrado);
                }
            } catch (NumberFormatException ignored) {//deixa vazio
            }
            return lista;
        }
        return manipulaArquivo.buscar(Item.class, tipofiltro, filtro);
    }

    @Override
    public boolean atualizar(String coluna, String valor, int id) {
        return manipulaArquivo.atualizar(Item.class, coluna, valor, id) 
        		&& manipulaArquivo.atualizar(Item.class, "ativo", true, id);
    }

    @Override
    public boolean desativarItem(int id) {
        return manipulaArquivo.desativar(Item.class, id);
    }
}