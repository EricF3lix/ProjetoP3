package business.cruds;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import business.interfaces.IGerenciamentoContratos;
import entidades.ContratoAluguel;
import repositories.IContratoRepositorioDAO;
import repositories.IItemRepositorioDAO;
import repositories.IMultaRepositorioDAO;

public class GerenciamentoContratos implements IGerenciamentoContratos {

    private static final String CAMPO_STATUS = "status";

    private final IContratoRepositorioDAO repositorio;
    private final IItemRepositorioDAO itemRepositorio;
    private final IMultaRepositorioDAO multaRepositorio;

    public GerenciamentoContratos(IContratoRepositorioDAO repositorio) {
        this(repositorio, null, null);
    }

    public GerenciamentoContratos(IContratoRepositorioDAO repositorio, IItemRepositorioDAO itemRepositorio) {
        this(repositorio, itemRepositorio, null);
    }

    public GerenciamentoContratos(
            IContratoRepositorioDAO repositorio,
            IItemRepositorioDAO itemRepositorio,
            IMultaRepositorioDAO multaRepositorio) {
        this.repositorio = repositorio;
        this.itemRepositorio = itemRepositorio;
        this.multaRepositorio = multaRepositorio;
    }

    @Override
    public boolean cadastrarContrato(ContratoAluguel contrato) {
        if (contrato == null
                || contrato.getCliente() == null
                || contrato.getItem() == null
                || contrato.getDataRetirada() == null || contrato.getDataRetirada().isBlank()
                || contrato.getDataDevolucaoPrevista() == null || contrato.getDataDevolucaoPrevista().isBlank()
                || contrato.getValorTotal() <= 0) {
            return false;
        }

        if (!contrato.getItem().estaDisponivel()
                || repositorio.buscarContratoAtivoPorItem(contrato.getItem().getId()) != null) {
            return false;
        }

        repositorio.adicionar(contrato);

        contrato.getItem().alugar();
        if (itemRepositorio != null) {
            itemRepositorio.atualizar(CAMPO_STATUS, "ALUGADO", contrato.getItem().getId());
        }
        repositorio.atualizar(CAMPO_STATUS, "ATIVO", contrato.getId());

        return true;
    }

    @Override
    public ContratoAluguel buscarContrato(int id) {
        return repositorio.buscarPorId(id);
    }

    @Override
    public List<ContratoAluguel> listarContratos() {
        return repositorio.listarTodos();
    }

    private boolean contratoPossuiMultaEmAberto(ContratoAluguel contrato) {
        if (contrato == null) {
            return false;
        }
        if (contrato.getValorMulta() > 0 && !contrato.isMultaPaga()) {
            return true;
        }
        if (multaRepositorio != null) {
            return multaRepositorio.buscarPorContrato(contrato.getId()).stream()
                    .anyMatch(multa -> multa != null && !multa.isPaga());
        }
        return false;
    }

    @Override
    public boolean finalizarContrato(int id, String dataDevolucaoReal) {
        if (dataDevolucaoReal == null || dataDevolucaoReal.isBlank()) {
            return false;
        }

        ContratoAluguel contrato = repositorio.buscarPorId(id);

        if (contrato == null || !contrato.estaAtivo() || contratoPossuiMultaEmAberto(contrato)) {
            return false;
        }

        LocalDate prevista = LocalDate.parse(contrato.getDataDevolucaoPrevista());
        LocalDate real = LocalDate.parse(dataDevolucaoReal);
        long diasAtraso = ChronoUnit.DAYS.between(prevista, real);

        double multa = diasAtraso > 0
                ? calcularMulta(diasAtraso, contrato.getItem().getTaxaDiaria())
                : 0.0;

        contrato.registrarDevolucao(dataDevolucaoReal, multa);
        contrato.getItem().devolver();
        contrato.finalizarContrato();

        if (itemRepositorio != null) {
            itemRepositorio.atualizar(CAMPO_STATUS, "DISPONIVEL", contrato.getItem().getId());
        }

        repositorio.atualizar(CAMPO_STATUS, "FINALIZADO", contrato.getId());
        repositorio.atualizar("dataDevolucaoReal", contrato.getDataDevolucaoReal(), contrato.getId());
        repositorio.atualizar("valorMulta", contrato.getValorMulta(), contrato.getId());
        repositorio.atualizar("multaPaga", contrato.isMultaPaga(), contrato.getId());
        repositorio.atualizar("ativo", contrato.isAtivo(), contrato.getId());

        return true;
    }


    @Override
    public List<ContratoAluguel> filtrarContratos(String filtro) {
        if (filtro == null || filtro.isBlank()) {
            return listarContratos();
        }

        String termo = filtro.toLowerCase().trim();

        return listarContratos().stream()
                .filter(c -> String.valueOf(c.getId()).contains(termo)
                        || (c.getCliente() != null && c.getCliente().getNome() != null
                            && c.getCliente().getNome().toLowerCase().contains(termo))
                        || (c.getItem() != null && c.getItem().getNome() != null
                            && c.getItem().getNome().toLowerCase().contains(termo))
                        || (c.getStatus() != null && c.getStatus().toLowerCase().contains(termo)))
                .toList();
    }

    @Override
    public boolean cancelarContrato(int id) {
        ContratoAluguel contrato = repositorio.buscarPorId(id);

        if (contrato == null || !contrato.estaAtivo() || contratoPossuiMultaEmAberto(contrato)) {
            return false;
        }

        contrato.cancelarContrato();
        contrato.getItem().devolver();

        if (itemRepositorio != null) {
            itemRepositorio.atualizar(CAMPO_STATUS, "DISPONIVEL", contrato.getItem().getId());
        }

        repositorio.atualizar(CAMPO_STATUS, "CANCELADO", contrato.getId());
        repositorio.atualizar("ativo", contrato.isAtivo(), contrato.getId());

        return true;
    }

    @Override
    public boolean quitarMultaContrato(int idContrato) {
        ContratoAluguel contrato = repositorio.buscarPorId(idContrato);

        if (contrato == null) {
            return false;
        }

        if (contrato.getValorMulta() <= 0 || contrato.isMultaPaga()) {
            return false;
        }

        contrato.quitarMulta();

        repositorio.atualizar("multaPaga", true, contrato.getId());

        return true;
    }

    @Override
    public boolean clientePossuiMultaPendente(int idCliente) {
        return repositorio.buscarPorCliente(idCliente).stream()
                .anyMatch(this::contratoPossuiMultaEmAberto);
    }

    @Override
    public boolean clientePossuiHistorico(int idCliente) {
        return !repositorio.buscarPorCliente(idCliente).isEmpty();
    }

    @Override
    public double calcularMulta(long diasAtraso, double taxaDiaria) {
        if (diasAtraso <= 0) {
            return 0.0;
        }
        return 10 + (0.05 * taxaDiaria * diasAtraso);
    }

    private String normalizarTermo(String pesquisado) {
        return pesquisado == null ? "" : pesquisado.toLowerCase();
    }

    @Override
    public List<ContratoAluguel> filtrarPorId(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> String.valueOf(contrato.getId()).toLowerCase().startsWith(termo))
                .toList();
    }

    @Override
    public List<ContratoAluguel> filtrarPorItem(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> contrato.getItem() != null
                        && contrato.getItem().getNome() != null
                        && contrato.getItem().getNome().toLowerCase().startsWith(termo))
                .toList();
    }

    @Override
    public List<ContratoAluguel> filtrarPorDataRetirada(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> contrato.getDataRetirada() != null
                        && String.valueOf(contrato.getDataRetirada()).toLowerCase().startsWith(termo))
                .toList();
    }

    @Override
    public List<ContratoAluguel> filtrarPorDataDevolucao(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> contrato.getDataDevolucaoPrevista() != null
                        && String.valueOf(contrato.getDataDevolucaoPrevista()).toLowerCase().startsWith(termo))
                .toList();
    }

    @Override
    public List<ContratoAluguel> filtrarPorStatus(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> contrato.getStatus() != null
                        && contrato.getStatus().toLowerCase().startsWith(termo))
                .toList();
    }

    @Override
    public List<ContratoAluguel> filtrarPorValorTotal(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> String.valueOf(contrato.getValorTotal()).toLowerCase().startsWith(termo))
                .toList();
    }

    @Override
    public List<ContratoAluguel> filtrarPorValorMulta(String pesquisado) {
        String termo = normalizarTermo(pesquisado);
        return repositorio.listarTodos().stream()
                .filter(contrato -> String.valueOf(contrato.getValorMulta()).toLowerCase().startsWith(termo))
                .toList();
    }
}