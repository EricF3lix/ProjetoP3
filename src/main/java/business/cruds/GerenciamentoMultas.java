package business.cruds;

import java.util.List;

import business.interfaces.IGerenciamentoMultas;
import entidades.Multa;
import repositories.IContratoRepositorioDAO;
import repositories.IMultaRepositorioDAO;

public class GerenciamentoMultas implements IGerenciamentoMultas {

    private final IMultaRepositorioDAO repositorio;
    private final IContratoRepositorioDAO contratoRepositorio;

    public GerenciamentoMultas(IMultaRepositorioDAO repositorio) {
        this(repositorio, null);
    }
    public GerenciamentoMultas(IMultaRepositorioDAO repositorio, IContratoRepositorioDAO contratoRepositorio) {
        this.repositorio = repositorio;
        this.contratoRepositorio = contratoRepositorio;
    }

    @Override
    public boolean registrarMulta(Multa multa) {
        if (multa == null
                || multa.getIdContrato() <= 0
                || multa.getTipo() == null || multa.getTipo().isBlank()
                || multa.getValor() <= 0
                || multa.getDataCriacao() == null || multa.getDataCriacao().isBlank()) {
            return false;
        }
        repositorio.adicionar(multa);

        if (contratoRepositorio != null) {
            double totalPendente = repositorio.buscarPorContrato(multa.getIdContrato()).stream()
                    .filter(m -> !m.isPaga())
                    .mapToDouble(Multa::getValor)
                    .sum();
            contratoRepositorio.atualizar("valorMulta", totalPendente, multa.getIdContrato());
            contratoRepositorio.atualizar("multaPaga", false, multa.getIdContrato());
        }
        return true;
    }

    @Override
    public Multa buscarMulta(int id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public List<Multa> listarMultas() {
        return repositorio.listarTodos();
    }

    @Override
    public List<Multa> listarMultasPorContrato(int idContrato) {
        return repositorio.buscarPorContrato(idContrato);
    }

    @Override
    public List<Multa> listarMultasPendentes() {
        return repositorio.buscarPendentes();
    }

    @Override
    public boolean quitarMulta(int id) {
        Multa multa = repositorio.buscarPorId(id);

        if (multa == null || multa.isPaga()) {
            return false;
        }

        repositorio.atualizar("paga", true, id);

        return true;
    }
}