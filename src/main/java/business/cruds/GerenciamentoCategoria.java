package business.cruds;

import java.util.List;

import business.interfaces.IGerenciamentoCategoria;
import entidades.Categoria;
import repositories.ICategoriaRepositorioDAO;

public class GerenciamentoCategoria implements IGerenciamentoCategoria {

    private final ICategoriaRepositorioDAO repositorio;

    public GerenciamentoCategoria(ICategoriaRepositorioDAO repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean cadastrarCategoria(Categoria categoria) {
        if (categoria == null || categoria.getNome() == null || categoria.getNome().isBlank()) {
            return false;
        }
        return repositorio.adicionar(categoria);
    }

    @Override
    public Categoria buscarCategoria(int id) {
        List<Categoria> encontrados = repositorio.buscar("id", String.valueOf(id));
        return encontrados.isEmpty() ? null : encontrados.getFirst();
    }

    @Override
    public List<Categoria> listarCategorias() {
        return repositorio.listarTodos();
    }

    @Override
    public boolean atualizarCategoria(String coluna, String valor, int id) {
        if (coluna == null || coluna.isBlank() || valor == null || valor.isBlank()) {
            return false;
        }
        return repositorio.atualizar(coluna, valor, id);
    }

    @Override
    public boolean desativarCategoria(int id) {
        return repositorio.desativarCtegoria(id);
    }

    @Override
    public List<Categoria> buscarPorId(String id) {
        if (id == null || id.isBlank()) {
            return repositorio.listarTodos();
        }
        return repositorio.buscar("id", id.trim());
    }

    @Override
    public List<Categoria> buscarPorNome(String nome) {
        if (nome == null || nome.isBlank()) {
            return repositorio.listarTodos();
        }
        String termo = nome.trim().toLowerCase();
        return repositorio.listarTodos().stream()
                .filter(c -> c.getNome() != null && c.getNome().toLowerCase().contains(termo))
                .toList();
    }

    @Override
    public List<Categoria> buscarPorDescricao(String descricao) {
        if (descricao == null || descricao.isBlank()) {
            return repositorio.listarTodos();
        }
        String termo = descricao.trim().toLowerCase();
        return repositorio.listarTodos().stream()
                .filter(c -> c.getDescricao() != null && c.getDescricao().toLowerCase().contains(termo))
                .toList();
    }

    @Override
    public List<Categoria> buscarPorTodos(String texto) {
        if (texto == null || texto.isBlank()) {
            return repositorio.listarTodos();
        }
        String termo = texto.trim().toLowerCase();
        return repositorio.listarTodos().stream()
                .filter(c -> {
                    String statusTexto = c.isAtiva() ? "ativo" : "inativo";
                    return String.valueOf(c.getId()).contains(termo)
                            || (c.getNome() != null && c.getNome().toLowerCase().contains(termo))
                            || (c.getDescricao() != null && c.getDescricao().toLowerCase().contains(termo))
                            || statusTexto.contains(termo);
                })
                .toList();
    }
}