package repositories;

import java.util.List;

import entidades.Fornecedor;

public interface IFornecedorRepositorioDAO {

    boolean adicionar(Fornecedor fornecedor);

    List<Fornecedor> listarTodos();

    boolean atualizar(Fornecedor fornecedor);

    boolean desativar(int id);

    List<Fornecedor> buscarPesquisa(String valor, String campo);

    Fornecedor buscarFornecedor(int id);
}