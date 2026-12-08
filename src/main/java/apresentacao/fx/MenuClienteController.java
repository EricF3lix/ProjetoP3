package apresentacao.fx;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.stream.Collectors;

import entidades.Cliente;
import entidades.ContratoAluguel;
import entidades.Item;
import entidades.Multa;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;

public class MenuClienteController extends MenuController {

    private static final String ITENS = "Itens";
    private static final String ALUGUEIS = "Aluguéis";
    private static final String DATA_RETIRADA = "Data de Retirada";
    private static final String DATA_DEVOLUCAO = "Data de Devolução";
    private static final String CAMPO_CATEGORIA = "Categoria";

    @FXML private TableView<Item> tabelaItens;
    @FXML private TableView<ContratoAluguel> tabelaContratos;

    @FXML private DatePicker dtPesquisa;

    @FXML private ComboBox<String> filtroTipo;
    @FXML private ComboBox<String> filtroCampo;

    @FXML private Label bemVindo;

    private Cliente cliente;
    private boolean listener = false;
    private Map<Integer, List<Multa>> multasPorContrato = Map.of();

    @Override
    protected String getTitulo() {
        return "Menu Cliente";
    }

    @Override
    protected void aoExibir() {
        if (cliente != null && cliente.getNome() != null) {
            bemVindo.setText("Bem-vindo(a), " + cliente.getNome());
        }

        if (!listener) {
            configurarColunaMulta();
            configurarListeners();
            this.listener = true;
        }

        pesquisa.clear();
        dtPesquisa.setValue(null);
        trocaPesquisa(true);
        filtroTipo.setValue(ITENS);
        configurarCamposItens();
        listarItensDisponiveis();
    }

    private void configurarListeners() {
        filtroTipo.valueProperty().addListener((obs, old, novo) -> aoAlterarFiltroTipo(novo));

        filtroCampo.valueProperty().addListener((obs, old, novo) -> {
            if (novo == null) {
                trocaPesquisa(true);
                return;
            }
            trocaPesquisa(!Set.of(DATA_DEVOLUCAO, DATA_RETIRADA).contains(novo));
        });

        pesquisa.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                aoPressionarEnterPesquisa();
            }
        });

        dtPesquisa.valueProperty().addListener((obs, old, novo) -> pesquisaContratos());
        dtPesquisa.getEditor().setStyle("-fx-background-color: transparent; -fx-padding: 8px;");
    }

    private void aoAlterarFiltroTipo(String novo) {
        if (ITENS.equals(novo)) {
            trocaPesquisa(true);
            configurarCamposItens();
            listarItensDisponiveis();
            return;
        }
        if (ALUGUEIS.equals(novo)) {
            trocaPesquisa(true);
            filtroCampo.getItems().setAll(
                    "ID", "Item", DATA_RETIRADA, DATA_DEVOLUCAO, "Status", "Valor total", "Valor multa");
            filtroCampo.getSelectionModel().clearSelection();
            historicoAlugueis();
        }
    }

    private void aoPressionarEnterPesquisa() {
        String tipo = filtroTipo.getValue();
        if (ITENS.equals(tipo)) {
            pesquisaItens();
        } else if (ALUGUEIS.equals(tipo)) {
            pesquisaContratos();
        }
    }

    private void configurarCamposItens() {
        filtroCampo.getItems().setAll("ID", "Nome", CAMPO_CATEGORIA, "Taxa");
        filtroCampo.getSelectionModel().clearSelection();
    }

    private void configurarColunaMulta() {
        tabelaContratos.getColumns().stream()
                .filter(col -> "Multa".equals(col.getText()))
                .findFirst()
                .ifPresent(col -> {
                    @SuppressWarnings("unchecked")
                    TableColumn<ContratoAluguel, String> colunaMulta = (TableColumn<ContratoAluguel, String>) col;
                    colunaMulta.setCellValueFactory(cellData -> {
                        double valor = calcularValorMultaContrato(cellData.getValue());
                        String formatado = "R$ " + String.format("%.2f", valor).replace('.', ',');
                        return new SimpleStringProperty(formatado);
                    });
                });
    }

    private double calcularValorMultaContrato(ContratoAluguel contrato) {
        if (contrato == null) {
            return 0.0;
        }

        List<Multa> multas = multasPorContrato.get(contrato.getId());
        if (multas != null && !multas.isEmpty()) {
            double pendentes = multas.stream()
                    .filter(m -> !m.isPaga())
                    .mapToDouble(Multa::getValor)
                    .sum();
            if (pendentes > 0) {
                return pendentes;
            }
            return multas.stream()
                    .mapToDouble(Multa::getValor)
                    .sum();
        }

        return contrato.getValorMulta();
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    private void mostrarTabelas(boolean mostrarContratos) {
        tabelaItens.setVisible(!mostrarContratos);
        tabelaItens.setManaged(!mostrarContratos);

        tabelaContratos.setVisible(mostrarContratos);
        tabelaContratos.setManaged(mostrarContratos);
    }

    private void pesquisaItens() {
        mostrarTabelas(false);
        String pesquisado = pesquisa.getText() != null ? pesquisa.getText().trim() : "";
        String campo = filtroCampo.getValue();

        if (campo == null || pesquisado.isEmpty()) {
            listarItensDisponiveis();
            return;
        }

        try {
            List<Item> encontrados = switch (campo) {
                case "ID" -> {
                    Item encontrado = sistema.filtraID(pesquisado);
                    yield encontrado != null ? List.of(encontrado) : List.of();
                }
                case "Nome" -> sistema.filtraNome(pesquisado);
                case CAMPO_CATEGORIA -> sistema.filtraCategoria(pesquisado);
                case "Taxa" -> sistema.filtraTaxa(pesquisado);
                default -> {
                    erro("Seleção inválida");
                    yield List.of();
                }
            };
            tabelaItens.setPlaceholder(new Label("Nenhum item encontrado"));
            tabelaItens.getItems().setAll(encontrados.stream().filter(Item::estaDisponivel).toList());
        } catch (RuntimeException e) {
            erro("Erro ao pesquisar itens: " + e.getMessage());
        }
    }

    private void pesquisaContratos() {
        mostrarTabelas(true);
        if (cliente == null) {
            return;
        }

        String campo = filtroCampo.getValue();
        if (campo == null) {
            historicoAlugueis();
            return;
        }

        boolean campoData = DATA_DEVOLUCAO.equals(campo) || DATA_RETIRADA.equals(campo);
        if (campoData && dtPesquisa.getValue() == null) {
            historicoAlugueis();
            return;
        }

        String textoPesquisa = pesquisa.getText() != null ? pesquisa.getText().trim() : "";
        if (!campoData && textoPesquisa.isEmpty()) {
            historicoAlugueis();
            return;
        }

        String pesquisado = campoData ? dtPesquisa.getValue().toString() : textoPesquisa;

        try {
            List<ContratoAluguel> encontrados = switch (campo) {
                case "ID" -> sistema.filtraIDContrato(pesquisado);
                case "Item" -> sistema.filtraItemContrato(pesquisado);
                case DATA_RETIRADA -> sistema.filtraDataRetiradaContrato(pesquisado);
                case DATA_DEVOLUCAO -> sistema.filtraDataDevolucaoContrato(pesquisado);
                case "Status" -> sistema.filtraStatusContrato(pesquisado);
                case "Valor total" -> sistema.filtraValorTotalContrato(pesquisado);
                case "Valor multa" -> sistema.filtraValorMultaContrato(pesquisado);
                default -> {
                    erro("Seleção inválida");
                    yield List.of();
                }
            };
            List<ContratoAluguel> doCliente = encontrados.stream()
                    .filter(c -> c.getCliente() != null && c.getCliente().getId() == cliente.getId())
                    .toList();
            exibirContratos(doCliente, "Nenhum contrato encontrado");
        } catch (RuntimeException e) {
            erro("Erro ao pesquisar contratos: " + e.getMessage());
        }
    }

    private void trocaPesquisa(Boolean mostrarTexto) {
        dtPesquisa.setVisible(!mostrarTexto);
        dtPesquisa.setManaged(!mostrarTexto);

        pesquisa.setVisible(mostrarTexto);
        pesquisa.setManaged(mostrarTexto);
    }

    private void exibirContratos(List<ContratoAluguel> lista, String mensagemVazio) {
        mostrarTabelas(true);
        List<Multa> todasMultas = sistema.listarMultas();
        multasPorContrato = todasMultas != null
                ? todasMultas.stream().collect(Collectors.groupingBy(Multa::getIdContrato))
                : Map.of();
        tabelaContratos.setPlaceholder(new Label(mensagemVazio));
        tabelaContratos.setItems(FXCollections.observableArrayList(lista));
    }

    @FXML
    private void listarItensDisponiveis() {
        mostrarTabelas(false);
        tabelaItens.setPlaceholder(new Label("Nenhum item disponível"));
        List<Item> disponiveis = sistema.listarItens().stream()
                .filter(Item::estaDisponivel)
                .toList();
        tabelaItens.setItems(FXCollections.observableArrayList(disponiveis));
    }

    @FXML
    private void listarAlugueisAtivos() {
        if (cliente == null) {
            return;
        }
        List<ContratoAluguel> contratosAtivos = sistema.listarContratos().stream()
                .filter(contrato -> contrato.getCliente() != null
                        && contrato.getCliente().getId() == cliente.getId()
                        && contrato.estaAtivo())
                .toList();

        exibirContratos(contratosAtivos, "Você não tem aluguéis ativos");
    }

    @FXML
    private void historicoAlugueis() {
        if (cliente == null) {
            return;
        }
        List<ContratoAluguel> historico = sistema.listarContratos().stream()
                .filter(contrato -> contrato.getCliente() != null
                        && contrato.getCliente().getId() == cliente.getId())
                .toList();

        exibirContratos(historico, "Você não possui histórico de aluguéis");
    }

    @FXML
    private void multasPendentes() {
        exibirContratos(buscarMultasPendentes(), "Você não possui multas pendentes");
    }

    private List<ContratoAluguel> buscarMultasPendentes() {
        if (cliente == null) {
            return List.of();
        }

        Set<Integer> contratosComMultaPendente = sistema.listarMultasPendentes().stream()
                .map(Multa::getIdContrato)
                .collect(Collectors.toSet());

        return sistema.listarContratos().stream()
                .filter(contrato -> contrato.getCliente() != null
                        && contrato.getCliente().getId() == cliente.getId())
                .filter(contrato -> (contrato.getValorMulta() > 0 && !contrato.isMultaPaga())
                        || contratosComMultaPendente.contains(contrato.getId()))
                .toList();
    }

    @FXML
    private void aoLimparPesquisa() {
        pesquisa.clear();
        dtPesquisa.setValue(null);
        filtroCampo.getSelectionModel().clearSelection();
        trocaPesquisa(true);

        if (tabelaContratos.isVisible()) {
            historicoAlugueis();
        } else {
            listarItensDisponiveis();
        }
    }
}