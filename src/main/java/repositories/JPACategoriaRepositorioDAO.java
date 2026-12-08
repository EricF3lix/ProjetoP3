package repositories;

import java.util.ArrayList;
import java.util.List;

import entidades.Categoria;

public class JPACategoriaRepositorioDAO implements ICategoriaRepositorioDAO {

    private final JPAGenericDAO manipulaArquivo;

    public JPACategoriaRepositorioDAO() {
        manipulaArquivo = new JPAGenericDAO();
    }

    @Override
    public boolean atualizar(String coluna, String valor, int id) {
        return manipulaArquivo.atualizar(Categoria.class, coluna, valor, id)
        		&& manipulaArquivo.atualizar(Categoria.class, "ativo", true, id);
    }

    @Override
    public boolean adicionar(Categoria categoria) {
        return manipulaArquivo.escrever(categoria);
    }

    @Override
    public List<Categoria> listarTodos() {
        return manipulaArquivo.carregarTudo(Categoria.class);
    }

    @Override
    public ArrayList<Categoria> buscar(String tipo, String valor) {
        if ("id".equalsIgnoreCase(tipo)) {
            ArrayList<Categoria> lista = new ArrayList<>();
            try {
                Categoria encontrada = manipulaArquivo.buscaUnica(Categoria.class, Integer.parseInt(valor));
                if (encontrada != null) {
                    lista.add(encontrada);
                }
            } catch (NumberFormatException ignored) {//deixa vazio
            }
            return lista;
        }
        return new ArrayList<>(manipulaArquivo.buscar(Categoria.class, tipo, valor));
    }

    @Override
    public boolean desativarCtegoria(int id) {
        return manipulaArquivo.desativar(Categoria.class, id);
    }
}