package repositories;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import entidades.Fornecedor;

public class JPAFornecedorRepositorioDAO implements IFornecedorRepositorioDAO {

    private static final String CAMPO_RAZAO_SOCIAL = "razaoSocial";

    private final JPAGenericDAO manipulaArquivo;

    public JPAFornecedorRepositorioDAO() {
        manipulaArquivo = new JPAGenericDAO();
    }

    @Override
    public boolean adicionar(Fornecedor fornecedor) {
        return manipulaArquivo.escrever(fornecedor);
    }

    @Override
    public List<Fornecedor> listarTodos() {
        return manipulaArquivo.carregarTudo(Fornecedor.class);
    }

    @Override
    public boolean atualizar(Fornecedor fornecedor) {
        if (fornecedor == null) {
            return false;
        }

        int id = fornecedor.getId();
        if (id == 0 && fornecedor.getCnpj() != null && !fornecedor.getCnpj().isBlank()) {
            List<Fornecedor> encontrados = manipulaArquivo.buscaExata(Fornecedor.class, "cnpj", fornecedor.getCnpj());
            if (!encontrados.isEmpty()) {
                id = encontrados.getFirst().getId();
            }
        }
        if (id == 0) {
            return false;
        }

        List<Boolean> resultados = List.of(
                manipulaArquivo.atualizar(Fornecedor.class, CAMPO_RAZAO_SOCIAL, fornecedor.getRazaoSocial(), id),
                manipulaArquivo.atualizar(Fornecedor.class, "cnpj", fornecedor.getCnpj(), id),
                manipulaArquivo.atualizar(Fornecedor.class, "email", fornecedor.getEmail(), id),
                manipulaArquivo.atualizar(Fornecedor.class, "telefone", fornecedor.getTelefone(), id),
                manipulaArquivo.atualizar(Fornecedor.class, "ativo", true, id)
        );

        return !resultados.contains(false);
    }

    @Override
    public boolean desativar(int id) {
        return manipulaArquivo.desativar(Fornecedor.class, id);
    }

    public List<Fornecedor> removeDuplicado(List<Fornecedor> lista) {
        Map<Integer, Fornecedor> unicos = new LinkedHashMap<>();
        for (Fornecedor fornecedor : lista) {
            unicos.putIfAbsent(fornecedor.getId(), fornecedor);
        }
        return new ArrayList<>(unicos.values());
    }

    @Override
    public List<Fornecedor> buscarPesquisa(String valor, String campo) {
        ArrayList<Fornecedor> fornecedores = new ArrayList<>();

        if ("todos".equalsIgnoreCase(campo)) {
            fornecedores.addAll(manipulaArquivo.buscar(Fornecedor.class, "id", valor));
            fornecedores.addAll(manipulaArquivo.buscar(Fornecedor.class, CAMPO_RAZAO_SOCIAL, valor));
            fornecedores.addAll(manipulaArquivo.buscar(Fornecedor.class, "cnpj", valor));
            fornecedores.addAll(manipulaArquivo.buscar(Fornecedor.class, "email", valor));
            fornecedores.addAll(manipulaArquivo.buscar(Fornecedor.class, "telefone", valor));

            return new ArrayList<>(removeDuplicado(fornecedores));
        }

        String campoBusca = "nome".equalsIgnoreCase(campo) ? CAMPO_RAZAO_SOCIAL : campo;
        fornecedores.addAll(manipulaArquivo.buscar(Fornecedor.class, campoBusca, valor));

        return fornecedores;
    }

    @Override
    public Fornecedor buscarFornecedor(int id) {
        return manipulaArquivo.buscaUnica(Fornecedor.class, id);
    }
}