package support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import entidades.Usuario;
import repositories.IUsuarioRepositorioDAO;

public class FakeUsuarioRepositorio implements IUsuarioRepositorioDAO {

    private final Map<Integer, Usuario> usuariosPorId = new LinkedHashMap<>();
    private int proximoId = 1;
    private int chamadasAtualizar = 0;
    private int chamadasDesativar = 0;

    @Override
    public void adicionar(Usuario usuario) {
        int id = usuario.getId() != 0 ? usuario.getId() : proximoId++;
        usuariosPorId.put(id, usuario);
    }

    @Override
    public List<Usuario> listarTodos() {
        return new ArrayList<>(usuariosPorId.values());
    }

    @Override
    public Usuario buscarPorId(int id) {
        return usuariosPorId.get(id);
    }

    @Override
    public Usuario buscarPorCpf(String cpf) {
        return usuariosPorId.values().stream()
                .filter(usuario -> Objects.equals(usuario.getCpf(), cpf))
                .findFirst()
                .orElse(null);
    }

    @Override
    public Usuario buscarPorEmail(String email) {
        return usuariosPorId.values().stream()
                .filter(usuario -> usuario.getEmail() != null && usuario.getEmail().equalsIgnoreCase(email))
                .findFirst()
                .orElse(null);
    }

    @Override
    public boolean atualizar(String coluna, Object valor, int id) {
        chamadasAtualizar++;
        Usuario usuario = buscarPorId(id);
        if (usuario == null || coluna == null) {
            return false;
        }

        return switch (coluna.toLowerCase()) {
            case "nome", "email", "senha", "ativo" -> true;
            default -> false;
        };
    }

    @Override
    public boolean desativarUsuario(int id) {
        chamadasDesativar++;
        return usuariosPorId.containsKey(id);
    }

    public int getChamadasAtualizar() {
        return chamadasAtualizar;
    }

    public int getChamadasDesativar() {
        return chamadasDesativar;
    }
}