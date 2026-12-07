package support;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

import entidades.Usuario;
import repositories.IUsuarioRepositorioDAO;

public class FakeUsuarioRepositorio implements IUsuarioRepositorioDAO {

    private final Map<Integer, Usuario> usuariosPorId = new LinkedHashMap<>();
    private final Map<Usuario, Integer> idsPorUsuario = new HashMap<>();
    private final Map<Integer, Map<String, Object>> camposAtualizados = new HashMap<>();
    private final Map<Integer, Boolean> ativoPorId = new HashMap<>();
    private int proximoId = 1;
    private int chamadasAtualizar = 0;
    private int chamadasDesativar = 0;

    @Override
    public boolean adicionar(Usuario usuario) {
        int id = usuario.getId() == 0 ? proximoId++ : usuario.getId();
        FakeContratoRepositorio.definirId(usuario, id);
        usuariosPorId.put(id, usuario);
        idsPorUsuario.put(usuario, id);
        ativoPorId.put(id, usuario.isAtivo());
        return true;
    }

    public int idGerado(Usuario usuario) {
        Integer id = idsPorUsuario.get(usuario);
        return id != null ? id : usuario.getId();
    }

    public Object valorAtualizado(int id, String coluna) {
        Map<String, Object> mapa = camposAtualizados.get(id);
        return mapa != null ? mapa.get(coluna) : null;
    }

    public boolean estaAtivoNoRepositorio(int id) {
        return Boolean.TRUE.equals(ativoPorId.get(id));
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
        if (!usuariosPorId.containsKey(id) || coluna == null) {
            return false;
        }

        String chave = coluna.toLowerCase();
        boolean suportado = switch (chave) {
            case "nome", "email", "senha", "ativo" -> true;
            default -> false;
        };
        if (!suportado) {
            return false;
        }

        camposAtualizados.computeIfAbsent(id, k -> new HashMap<>()).put(chave, valor);
        if ("ativo".equals(chave)) {
            boolean flag = valor instanceof Boolean b ? b : Boolean.parseBoolean(String.valueOf(valor));
            ativoPorId.put(id, flag);
        }
        return true;
    }

    @Override
    public boolean desativarUsuario(int id) {
        chamadasDesativar++;
        if (!usuariosPorId.containsKey(id)) {
            return false;
        }
        ativoPorId.put(id, false);
        return true;
    }

    public int getChamadasAtualizar() {
        return chamadasAtualizar;
    }

    public int getChamadasDesativar() {
        return chamadasDesativar;
    }
}