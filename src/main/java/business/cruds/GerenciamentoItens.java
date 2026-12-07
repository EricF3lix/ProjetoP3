package business.cruds;

import java.util.List;

import business.interfaces.IGerenciamentoItens;
import entidades.Item;
import repositories.IItemRepositorioDAO;

public class GerenciamentoItens implements IGerenciamentoItens {

    private final IItemRepositorioDAO repositorio;

    public GerenciamentoItens(IItemRepositorioDAO repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean cadastrarItem(Item item) {
        if (item == null
                || item.getNome() == null || item.getNome().isBlank()
                || item.getEstadoConservacao() == null || item.getEstadoConservacao().isBlank()
                || item.getTaxaDiaria() <= 0
                || item.getValorReposicao() < 0) {
            return false;
        }
        return repositorio.adicionar(item);
    }

    @Override
    public Item buscarItem(int id) {
        List<Item> busca = repositorio.buscarItens("id", String.valueOf(id));
        return (busca.isEmpty()) ? null : busca.getFirst();
    }

    @Override
    public List<Item> listarItens() {
        return repositorio.listarTodos();
    }

    @Override
    public List<Item> filtrarItem(String tipofiltro, String filtro) {
        return repositorio.buscarItens(tipofiltro, filtro);
    }

    @Override
    public boolean atualizarItem(String coluna, String valor, int id) {
        if (coluna == null || coluna.isBlank() || valor == null || valor.isBlank()) {
            return false;
        }
        if ("taxaDiaria".equals(coluna) || "valorReposicao".equals(coluna)) {
            try {
                double numero = Double.parseDouble(valor.replace(",", "."));
                if ("taxaDiaria".equals(coluna) ? numero <= 0 : numero < 0) {
                    return false;
                }
            } catch (NumberFormatException e) {
                return false;
            }
        }
        return repositorio.atualizar(coluna, valor, id);
    }

    @Override
    public Item filtrarPorId(String pesquisado) {
        List<Item> busca = repositorio.buscarItens("id", pesquisado);
        return (busca.isEmpty()) ? null : busca.getFirst();
    }

    @Override
    public List<Item> filtrarPorNome(String pesquisado) {
        return repositorio.buscarItens("nome", pesquisado);
    }

    @Override
    public List<Item> filtrarPorCategoria(String pesquisado) {
        return repositorio.buscarItens("categoria", pesquisado);
    }

    @Override
    public List<Item> filtrarPorTaxa(String pesquisado) {
        return repositorio.buscarItens("taxa", pesquisado);
    }

    @Override
    public boolean desativarItem(int id) {
        return repositorio.desativarItem(id);
    }
}