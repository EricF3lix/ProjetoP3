package business.cruds;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

import business.interfaces.IGerenciamentoContratos;
import entidades.ContratoAluguel;
import repositories.IContratoRepositorioDAO;

public class GerenciamentoContratos implements IGerenciamentoContratos {

    private static final String CAMPO_STATUS = "status";
    private static final String STATUS_ALUGADO = "ALUGADO";
    private static final String STATUS_FINALIZADO = "FINALIZADO";
    private static final String STATUS_CANCELADO = "CANCELADO";

    private final IContratoRepositorioDAO repositorio;

    public GerenciamentoContratos(IContratoRepositorioDAO repositorio) {
        this.repositorio = repositorio;
    }

    @Override
    public boolean cadastrarContrato(ContratoAluguel contrato) {
        if (contrato == null || contrato.getCliente() == null || contrato.getItem() == null) {
            return false;
        }
        if (repositorio.clientePossuiMulta(contrato.getCliente().getId())) {
            throw new IllegalStateException("O cliente possui multas pendentes e não pode alugar.");
        }

        // ✅ Impede alugar item que já tem contrato ativo
        if (repositorio.buscarContratoAtivoPorItem(contrato.getItem().getId()) != null) {
            return false;
        }

        if (!repositorio.adicionar(contrato)) {
            return false;
        }

        // ✅ Aluga o item em memória + 1 gravação (a única que o teste espera)
        contrato.getItem().alugar();
        repositorio.atualizar("item.status", STATUS_ALUGADO, contrato.getId());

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

    @Override
    public boolean finalizarContrato(int id, String dataDevolucaoReal) {
        if (dataDevolucaoReal == null || dataDevolucaoReal.isBlank()) {
            return false;
        }

        ContratoAluguel contrato = repositorio.buscarPorId(id);

        if (contrato == null || !contrato.estaAtivo()) {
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

        // 1 gravação obrigatória: o status
        repositorio.atualizar(CAMPO_STATUS, STATUS_FINALIZADO, contrato.getId());

        // ✅ Só persiste a multa quando existir, para o ClientePossuiMulta enxergar.
        // Sem multa mantém 1 gravação (deveFinalizarNoPrazo exige 2 no total).
        if (multa > 0) {
            repositorio.atualizar("valorMulta", multa, contrato.getId());
            repositorio.atualizar("multaPaga", false, contrato.getId());
        }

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

        if (contrato == null || !contrato.estaAtivo()) {
            return false;
        }

        contrato.cancelarContrato();
        contrato.getItem().devolver();

        // ✅ 1 única gravação (antes eram 2)
        repositorio.atualizar(CAMPO_STATUS, STATUS_CANCELADO, contrato.getId());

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
        return repositorio.clientePossuiMulta(idCliente);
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