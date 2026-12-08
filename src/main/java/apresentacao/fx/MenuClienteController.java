package apresentacao.fx;

import entidades.Cliente;
import entidades.ContratoAluguel;
import entidades.Item;
import entidades.Multa;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TableView;
import javafx.scene.input.KeyCode;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class MenuClienteController extends MenuController {

    private static final String ITENS = "Itens";
    private static final String ALUGUEIS = "Aluguéis";
    private static final String DATA_RETIRADA = "Data de Retirada";
    private static final String DATA_DEVOLUCAO = "Data de Devolução";

    @FXML private TableView<Item> tabelaItens;
    @FXML private TableView<ContratoAluguel> tabelaContratos;

    @FXML private DatePicker dtPesquisa;

    @FXML private ComboBox<String> filtroTipo;
    @FXML private ComboBox<String> filtroCampo;

    @FXML private Label bemVindo;
    private Cliente cliente;

    @Override
    protected String getTitulo() {
        return "Menu Cliente";
    }

    @Override
    protected void aoExibir() {
        if (cliente != null && cliente.getNome() != null) {
            bemVindo.setText("Bem-vindo(a), " + cliente.getNome());
        }
        tabelaItens.setPlaceholder(new Label("Nenhum item disponível"));
        tabelaContratos.setPlaceholder(new Label("Você não tem aluguéis ativos"));

        filtroTipo.valueProperty().addListener((obs, old, novo) -> {
            if (ITENS.equals(novo)) {
                trocaPesquisa(true);
                filtroCampo.getItems().setAll("ID", "Nome", "Categoria", "Taxa");
                listarItensDisponiveis();
            } else if (ALUGUEIS.equals(novo)) {
                filtroCampo.getItems().setAll("ID", "Item", DATA_RETIRADA, DATA_DEVOLUCAO, "Status", "Valor total", "Valor multa");
                historicoAlugueis();
            }
            filtroCampo.getSelectionModel().clearSelection();
        });

        filtroCampo.valueProperty().addListener((obs, old, novo) -> {
            if (novo == null) {
                return;
            }
            trocaPesquisa(!Set.of(DATA_DEVOLUCAO, DATA_RETIRADA).contains(novo));
        });

        pesquisa.setOnKeyPressed(event -> {
            if (event.getCode() == KeyCode.ENTER) {
                String tipo = filtroTipo.getValue();
                if (ITENS.equals(tipo)) {
                    pesquisaItens();
                } else if (ALUGUEIS.equals(tipo)) {
                    pesquisaContratos();
                }
            }
        });

        dtPesquisa.valueProperty().addListener((obs, old, novo) -> pesquisaContratos());

        dtPesquisa.getEditor().setStyle("-fx-background-color: transparent; -fx-padding: 8px;");
        dtPesquisa.setVisible(false);
        dtPesquisa.setManaged(false);

        filtroTipo.setValue(ITENS);
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    private void mostrarTabelas(boolean tipo) {
        tabelaItens.setVisible(!tipo);
        tabelaItens.setManaged(!tipo);

        tabelaContratos.setVisible(tipo);
        tabelaContratos.setManaged(tipo);
    }

    private void pesquisaItens() {
        mostrarTabelas(false);
        String pesquisado = pesquisa.getText() != null ? pesquisa.getText() : "";
        String campo = filtroCampo.getValue();

        if (campo == null) {
            listarItensDisponiveis();
            return;
        }

        try {
            switch (campo) {
                case "ID" -> {
                    Item encontrado = sistema.filtraID(pesquisado);
                    tabelaItens.getItems().setAll(encontrado != null ? List.of(encontrado) : List.of());
                }
                case "Nome" -> tabelaItens.getItems().setAll(sistema.filtraNome(pesquisado));
                case "Categoria" -> tabelaItens.getItems().setAll(sistema.filtraCategoria(pesquisado));
                case "Taxa" -> tabelaItens.getItems().setAll(sistema.filtraTaxa(pesquisado));
                default -> erro("Seleção inválida");
            }
        } catch (RuntimeException e) {
            erro("Erro ao pesquisar itens: " + e.getMessage());
        }
    }

    private void pesquisaContratos() {
        mostrarTabelas(true);
        String campo = filtroCampo.getValue();

        if (campo == null) {
            historicoAlugueis();
            return;
        }

        String textoPesquisa = pesquisa.getText() != null ? pesquisa.getText() : "";
        boolean campoData = DATA_DEVOLUCAO.equals(campo) || DATA_RETIRADA.equals(campo);
        String pesquisado = campoData ? String.valueOf(dtPesquisa.getValue()) : textoPesquisa;

        try {
            switch (campo) {
                case "ID" -> tabelaContratos.getItems().setAll(sistema.filtraIDContrato(pesquisado));
                case "Item" -> tabelaContratos.getItems().setAll(sistema.filtraItemContrato(pesquisado));
                case DATA_RETIRADA -> tabelaContratos.getItems().setAll(sistema.filtraDataRetiradaContrato(pesquisado));
                case DATA_DEVOLUCAO -> tabelaContratos.getItems().setAll(sistema.filtraDataDevolucaoContrato(pesquisado));
                case "Status" -> tabelaContratos.getItems().setAll(sistema.filtraStatusContrato(pesquisado));
                case "Valor total" -> tabelaContratos.getItems().setAll(sistema.filtraValorTotalContrato(pesquisado));
                case "Valor multa" -> tabelaContratos.getItems().setAll(sistema.filtraValorMultaContrato(pesquisado));
                default -> erro("Seleção inválida");
            }
        } catch (RuntimeException e) {
            erro("Erro ao pesquisar contratos: " + e.getMessage());
        }
    }

    private void trocaPesquisa(Boolean tipo) {
        dtPesquisa.setVisible(!tipo);
        dtPesquisa.setManaged(!tipo);

        pesquisa.setVisible(tipo);
        pesquisa.setManaged(tipo);
    }

    private void exibirContratos(List<ContratoAluguel> lista, String mensagemVazio) {
        mostrarTabelas(true);
        tabelaContratos.setPlaceholder(new Label(mensagemVazio));
        tabelaContratos.setItems(FXCollections.observableArrayList(lista));
    }

    @FXML
    private void listarAlugueisAtivos() {
        if (cliente == null) return;
        List<ContratoAluguel> contratosAtivos = sistema.listarContratos().stream()
                .filter(contrato -> contrato.getCliente() != null
                        && contrato.getCliente().getId() == cliente.getId()
                        && contrato.estaAtivo())
                .toList();

        exibirContratos(contratosAtivos, "Você não tem aluguéis ativos");
    }

    @FXML
    private void historicoAlugueis() {
        if (cliente == null) return;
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
        if (cliente == null) return List.of();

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
        if (pesquisa.isVisible()) {
            pesquisa.clear();
        } else if (dtPesquisa.isVisible()) {
            dtPesquisa.setValue(null);
        }

        filtroCampo.getSelectionModel().clearSelection();

        if (tabelaContratos.isVisible()) {
            historicoAlugueis();
        } else {
            listarItensDisponiveis();
        }
    }
}