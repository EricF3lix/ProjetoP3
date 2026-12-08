package repositories;

import java.util.List;

import entidades.ContratoAluguel;
import entidades.Item;
import entidades.Multa;

public class JPAContratoRepositorioDAO implements IContratoRepositorioDAO {

    private final JPAGenericDAO manipulaArquivo;

    public JPAContratoRepositorioDAO() {
        this(new JPAGenericDAO());
    }

    public JPAContratoRepositorioDAO(JPAGenericDAO manipulaArquivo) {
        this.manipulaArquivo = manipulaArquivo;
    }

    @Override
    public boolean adicionar(ContratoAluguel contrato) {
        return manipulaArquivo.escrever(contrato);
    }

    @Override
    public List<ContratoAluguel> listarTodos() {
        return manipulaArquivo.carregarTudo(ContratoAluguel.class);
    }

    @Override
    public List<ContratoAluguel> buscarContratos(String tipofiltro, String filtro) {
        return manipulaArquivo.buscar(ContratoAluguel.class, tipofiltro, filtro);
    }

    @Override
    public ContratoAluguel buscarPorId(int id) {
        return manipulaArquivo.buscaUnica(ContratoAluguel.class, id);
    }

    @Override
    public List<ContratoAluguel> buscarPorCliente(int idCliente) {
        return manipulaArquivo.buscaExata(ContratoAluguel.class, "cliente.id", idCliente);
    }

    @Override
    public boolean clientePossuiMulta(int idCliente) {
        List<ContratoAluguel> lista = manipulaArquivo.buscaExata(ContratoAluguel.class, "cliente.id", idCliente);
        for (ContratoAluguel c : lista) {
            if (c.possuiMulta() && !c.isMultaPaga()) {
                return true;
            }
            List<Multa> multas =
                    manipulaArquivo.buscaExata(Multa.class, "idContrato", c.getId());
            for (Multa m : multas) {
                if (!m.isPaga()) {
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public ContratoAluguel buscarContratoAtivoPorItem(int idItem) {
        return manipulaArquivo.buscaExata(ContratoAluguel.class, "item.id", idItem).stream()
                .filter(ContratoAluguel::estaAtivo)
                .findFirst()
                .orElse(null);
    }

    @Override
    public void atualizar(String coluna, Object valor, int id) {
        if ("item.status".equals(coluna)) {
            ContratoAluguel c = buscarPorId(id);
            if (c != null && c.getItem() != null) {
                manipulaArquivo.atualizar(Item.class, "status", valor, c.getItem().getId());
            }
            return;
        }
        manipulaArquivo.atualizar(ContratoAluguel.class, coluna, valor, id);
    }

    @Override
    public void sincronizar(ContratoAluguel contrato) {
        if (contrato == null || contrato.getId() <= 0) {
            return;
        }
        manipulaArquivo.atualizar(ContratoAluguel.class, "dataDevolucaoReal", contrato.getDataDevolucaoReal(), contrato.getId());
        manipulaArquivo.atualizar(ContratoAluguel.class, "valorMulta", contrato.getValorMulta(), contrato.getId());
        manipulaArquivo.atualizar(ContratoAluguel.class, "multaPaga", contrato.isMultaPaga(), contrato.getId());
        manipulaArquivo.atualizar(ContratoAluguel.class, "ativo", contrato.isAtivo(), contrato.getId());
    }
}