package repositories;

import java.util.List;

import entidades.Usuario;

public class JPAUsuarioRepositorioDAO implements IUsuarioRepositorioDAO {

    private final JPAGenericDAO manipulaArquivo;

    public JPAUsuarioRepositorioDAO() {
        this(new JPAGenericDAO());
    }

    public JPAUsuarioRepositorioDAO(JPAGenericDAO manipulaArquivo) {
        this.manipulaArquivo = manipulaArquivo;
    }

    @Override
    public boolean adicionar(Usuario usuario) {
        return manipulaArquivo.escrever(usuario);
    }

    @Override
    public List<Usuario> listarTodos() {
        return manipulaArquivo.carregarTudo(Usuario.class);
    }

    @Override
    public Usuario buscarPorId(int id) {
        return manipulaArquivo.buscaUnica(Usuario.class, id);
    }

    @Override
    public Usuario buscarPorCpf(String cpf) {
        return manipulaArquivo.buscaExata(Usuario.class, "cpf", cpf).stream().findFirst().orElse(null);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        return manipulaArquivo.buscaExata(Usuario.class, "email", email).stream().findFirst().orElse(null);
    }
    
    @Override
    public boolean atualizar(String coluna, Object valor, int id) {
        return manipulaArquivo.atualizar(Usuario.class, coluna, valor, id);
    }
    @Override
    public boolean desativarUsuario(int id){
        return manipulaArquivo.desativar(Usuario.class,id);
    }

}