package support;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

import entidades.Item;
import repositories.IItemRepositorioDAO;

public class FakeItemRepositorio implements IItemRepositorioDAO {

    private static final class RegistroItem {
        final int id;
        Item item;
        boolean ativo;

        RegistroItem(int id, Item item) {
            this.id = id;
            this.item = item;
            this.ativo = item != null && item.isAtivo();
        }
    }

    private final Map<Integer, RegistroItem> itens = new LinkedHashMap<>();
    private int proximoId = 1;

    @Override
    public boolean adicionar(Item item) {
        if (item == null) {
            return false;
        }
        int id = item.getId() == 0 ? proximoId++ : item.getId();
        if (itens.containsKey(id)) {
            return false;
        }
        itens.put(id, new RegistroItem(id, item));
        return true;
    }

    @Override
    public List<Item> listarTodos() {
        List<Item> lista = new ArrayList<>();
        for (RegistroItem reg : itens.values()) {
            if (reg.ativo) {
                lista.add(reg.item);
            }
        }
        return lista;
    }

    @Override
    public List<Item> buscarItens(String tipofiltro, String filtro) {
        List<Item> resultado = new ArrayList<>();
        if (tipofiltro == null || filtro == null) {
            return resultado;
        }
        String alvo = filtro.toLowerCase();
        for (Map.Entry<Integer, RegistroItem> entry : itens.entrySet()) {
            Item item = entry.getValue().item;
            int id = entry.getKey();
            boolean combina = switch (tipofiltro) {
                case "id" -> String.valueOf(id).equals(filtro);
                case "nome" -> contem(item.getNome(), alvo);
                case "descricao" -> contem(item.getDescricao(), alvo);
                case "status" -> contem(item.getStatus(), alvo);
                default -> false;
            };
            if (combina) {
                resultado.add(item);
            }
        }
        return resultado;
    }

    public Item buscarPorId(int id) {
        RegistroItem reg = itens.get(id);
        return reg != null ? reg.item : null;
    }

    public boolean estaAtivo(int id) {
        RegistroItem reg = itens.get(id);
        return reg != null && reg.ativo;
    }

    @Override
    public boolean atualizar(String coluna, String valor, int id) {
        RegistroItem reg = itens.get(id);
        if (reg == null || coluna == null) {
            return false;
        }
        Item atual = reg.item;
        try {
            Item novo = switch (coluna) {
                case "nome" -> new Item(valor, atual.getDescricao(), atual.getTaxaDiaria(),
                        atual.getEstadoConservacao(), atual.getValorReposicao(),
                        atual.getCategoria(), atual.getFornecedor());
                case "descricao" -> new Item(atual.getNome(), valor, atual.getTaxaDiaria(),
                        atual.getEstadoConservacao(), atual.getValorReposicao(),
                        atual.getCategoria(), atual.getFornecedor());
                case "taxaDiaria" -> new Item(atual.getNome(), atual.getDescricao(), Double.parseDouble(valor),
                        atual.getEstadoConservacao(), atual.getValorReposicao(),
                        atual.getCategoria(), atual.getFornecedor());
                case "estadoConservacao" -> new Item(atual.getNome(), atual.getDescricao(), atual.getTaxaDiaria(),
                        valor, atual.getValorReposicao(),
                        atual.getCategoria(), atual.getFornecedor());
                case "valorReposicao" -> new Item(atual.getNome(), atual.getDescricao(), atual.getTaxaDiaria(),
                        atual.getEstadoConservacao(), Double.parseDouble(valor),
                        atual.getCategoria(), atual.getFornecedor());
                case "status" -> {
                    if ("ALUGADO".equalsIgnoreCase(valor)) {
                        atual.alugar();
                    } else if ("DISPONIVEL".equalsIgnoreCase(valor)) {
                        atual.devolver();
                    } else if ("MANUTENCAO".equalsIgnoreCase(valor)) {
                        atual.enviarParaManutencao();
                    }
                    yield atual;
                }
                default -> null;
            };
            if (novo == null) {
                return false;
            }
            if (!reg.ativo) {
                novo.desativar();
            }
            reg.item = novo;
            return true;
        } catch (NumberFormatException e) {
            return false;
        }
    }

    @Override
    public boolean desativarItem(int id) {
        RegistroItem reg = itens.get(id);
        if (reg == null) {
            return false;
        }
        reg.ativo = false;
        reg.item.desativar();
        return true;
    }

    private boolean contem(String texto, String alvo) {
        return texto != null && texto.toLowerCase().contains(alvo);
    }
}