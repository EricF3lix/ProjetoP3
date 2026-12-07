package business.cruds;

import java.util.List;

import business.interfaces.IGerenciamentoContratos;
import business.interfaces.IGerenciamentoUsuarios;
import entidades.Usuario;
import repositories.IUsuarioRepositorioDAO;

public class GerenciamentoUsuarios implements IGerenciamentoUsuarios {

    private final IUsuarioRepositorioDAO repositorio;
    private final IGerenciamentoContratos gerenciamentoContratos;

    public GerenciamentoUsuarios(IUsuarioRepositorioDAO repositorio,
                                  IGerenciamentoContratos gerenciamentoContratos) {
        this.repositorio = repositorio;
        this.gerenciamentoContratos = gerenciamentoContratos;
    }

    private boolean dadosBasicosValidos(String nome, String email, String senha) {
        if (nome == null || nome.isBlank() || senha == null || senha.isBlank()) {
            return false;
        }
        return email != null && email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
    }

    @Override
    public boolean cadastrarUsuario(Usuario usuario) {
        if (usuario == null || !dadosBasicosValidos(usuario.getNome(), usuario.getEmail(), usuario.getSenha())) {
            return false;
        }
        if (usuario.getCpf() == null || usuario.getCpf().replaceAll("\\D", "").length() != 11) {
            return false;
        }
        if (repositorio.buscarPorCpf(usuario.getCpf()) != null) {
            return false;
        }
        if (repositorio.buscarPorEmail(usuario.getEmail()) != null) {
            return false;
        }
        repositorio.adicionar(usuario);
        return true;
    }

    @Override
    public Usuario buscarUsuario(int id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public List<Usuario> listarUsuarios() {
        return repositorio.listarTodos();
    }

    @Override
    public boolean atualizarUsuario(int id, String nome, String email, String senha) {
        if (!dadosBasicosValidos(nome, email, senha)) {
            return false;
        }
        Usuario usuario = repositorio.buscarPorId(id);
        if (usuario == null) {
            return false;
        }

        return repositorio.atualizar("nome", nome, id)
                && repositorio.atualizar("email", email, id)
                && repositorio.atualizar("senha", senha, id);
    }

    @Override
    public boolean desativaUsuario(int id) {
        Usuario usuario = repositorio.buscarPorId(id);
        if (usuario == null) {
            return false;
        }

        if (gerenciamentoContratos.clientePossuiMultaPendente(id)) {
            return false;
        }

        return repositorio.desativarUsuario(id);
    }

    @Override
    public Usuario realizarLogin(String email, String senha) {
        Usuario usuario = repositorio.buscarPorEmail(email);
        if (usuario == null || !usuario.isAtivo()) {
            return null;
        }

        if (!usuario.getSenha().equals(senha)) {
            return null;
        }

        return usuario;
    }
}