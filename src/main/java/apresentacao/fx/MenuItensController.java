package apresentacao.fx;

import java.util.List;
import java.util.Optional;

import entidades.Categoria;
import entidades.Fornecedor;
import entidades.Item;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Alert;
import javafx.scene.control.Alert.AlertType;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;

public class MenuItensController extends MenuController {

    private static final String PEDIR_ID_ITEM = "Digite o ID do item:";
    private static final String ESTILO_BADGE_COMUM =
            "-fx-font-weight: bold; -fx-padding: 3 8 3 8; -fx-background-radius: 10; -fx-font-size: 11px;";
    private static final String ESTILO_BADGE_DISPONIVEL =
            "-fx-background-color: #d4edda; -fx-text-fill: #155724; " + ESTILO_BADGE_COMUM;
    private static final String ESTILO_BADGE_INDISPONIVEL =
            "-fx-background-color: #f8d7da; -fx-text-fill: #721c24; " + ESTILO_BADGE_COMUM;
    private static final String FILTRO_TODOS = "Todos";
    private static final String ERRO_CAMPOS_ITEM =
            "Erro ao cadastrar item, verifique se os campos estão preenchidos corretamente.";
    private static final String ERRO_ATUALIZAR_CAMPOS_ITEM =
            "Erro ao atualizar item, verifique se os campos estão preenchidos corretamente.";

    @FXML
    private ComboBox<String> cbFiltro;

    @FXML
    private TableView<Item> tabela;

    @FXML
    private TableColumn<Item, Boolean> colAtivo;

    @FXML
    private TextField nomeItem;
    @FXML
    private TextField descricaoItem;
    @FXML
    private TextField taxaDiaria;
    @FXML
    private TextField valorReposicao;
    @FXML
    private ComboBox<String> estadoItem;

    @FXML
    private ComboBox<String> categoriaItem;
    @FXML
    private ComboBox<String> fornecedoresItem;

    @FXML
    private TextField nomeItem1;
    @FXML
    private TextField descricaoItem1;
    @FXML
    private TextField taxaDiaria1;
    @FXML
    private TextField valorReposicao1;
    @FXML
    private ComboBox<String> estadoItem1;

    @FXML
    private ComboBox<String> categoriaItem1;
    @FXML
    private ComboBox<String> fornecedoresItem1;

    @FXML
    private VBox dadosItens;
    @FXML
    private VBox tabelaItens;
    @FXML
    private VBox dadosItens1;

    private final ObservableList<Item> listaItens = FXCollections.observableArrayList();
    private FilteredList<Item> listaFiltrada;
    private Item itemEmEdicao;
  

    @Override
    public String getTitulo() {
        return "Gerenciar Itens";
    }

    @FXML
    public void initialize() {
        configurarFiltroPesquisa();
        configurarColunaAtivo();
    }

    @Override
    protected void aoExibir() {
        mostrarTabela();
        carregarTabela();
    }

    private void carregarTabela() {
        if (sistema != null && tabela != null) {
            List<Item> itens = sistema.listarItens();
            if (itens != null) {
                listaItens.setAll(itens);
            }
        }
    }

    private void configurarColunaAtivo() {
        if (colAtivo != null) {
            colAtivo.setCellFactory(col -> criarCelulaAtivo());
        }
    }

    private TableCell<Item, Boolean> criarCelulaAtivo() {
        return new TableCell<>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(Boolean ativo, boolean empty) {
                super.updateItem(ativo, empty);

                if (empty || ativo == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }

                boolean disponivel = Boolean.TRUE.equals(ativo);
                badge.setText(disponivel ? "● Ativo" : "● Inativo");
                badge.setStyle(disponivel ? ESTILO_BADGE_DISPONIVEL : ESTILO_BADGE_INDISPONIVEL);

                setAlignment(Pos.CENTER);
                setGraphic(badge);
                setText(null);
            }
        };
    }

    private void configurarFiltroPesquisa() {
        if (cbFiltro != null) {
            cbFiltro.setItems(FXCollections.observableArrayList(
                    FILTRO_TODOS, "ID", "Nome", "Categoria", "Estado", "Disponibilidade", "Status"));
            cbFiltro.setValue(FILTRO_TODOS);
            cbFiltro.valueProperty().addListener((obs, antigo, novo) ->
                    aplicarFiltro(pesquisa != null ? pesquisa.getText() : "")
            );
        }

        listaFiltrada = new FilteredList<>(listaItens, p -> true);

        if (pesquisa != null) {
            pesquisa.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    mostrarTabela();
                    aplicarFiltro(pesquisa.getText());
                }
            });
        }

        SortedList<Item> listaOrdenada = new SortedList<>(listaFiltrada);
        if (tabela != null) {
            listaOrdenada.comparatorProperty().bind(tabela.comparatorProperty());
            tabela.setItems(listaOrdenada);
        }
    }

    private void aplicarFiltro(String termo) {
        if (listaFiltrada == null) {
            return;
        }

        String termoFormatado = termo == null ? "" : termo.trim().toLowerCase();
        String filtroSelecionado = cbFiltro != null && cbFiltro.getValue() != null
                ? cbFiltro.getValue()
                : FILTRO_TODOS;

        listaFiltrada.setPredicate(item -> correspondeFiltro(item, filtroSelecionado, termoFormatado));
    }

    private boolean correspondeFiltro(Item item, String filtroSelecionado, String termoFormatado) {
        if (item == null) {
            return false;
        }
        if (termoFormatado.isEmpty()) {
            return true;
        }

        boolean bateuId = String.valueOf(item.getId()).contains(termoFormatado);
        boolean bateuNome = contemTexto(item.getNome(), termoFormatado);
        boolean bateuCategoria = item.getCategoria() != null
                && contemTexto(item.getCategoria().getNome(), termoFormatado);
        boolean bateuEstado = contemTexto(item.getEstadoConservacao(), termoFormatado);
        boolean bateuDisponibilidade = contemTexto(item.getStatus(), termoFormatado);
        boolean bateuStatus = (item.isAtivo() ? "ativo" : "inativo").contains(termoFormatado);

        return switch (filtroSelecionado) {
            case "ID" -> bateuId;
            case "Nome" -> bateuNome;
            case "Categoria" -> bateuCategoria;
            case "Estado" -> bateuEstado;
            case "Disponibilidade" -> bateuDisponibilidade;
            case "Status" -> bateuStatus;
            default -> bateuId || bateuNome || bateuCategoria || bateuEstado || bateuDisponibilidade || bateuStatus;
        };
    }

    private boolean contemTexto(String valor, String termoFormatado) {
        return valor != null && valor.toLowerCase().contains(termoFormatado);
    }

    @FXML
    public void aoLimparPesquisa(ActionEvent event) {
        mostrarTabela();
        if (pesquisa != null) {
            pesquisa.clear();
        }
        if (cbFiltro != null) {
            cbFiltro.setValue(FILTRO_TODOS);
        }
        aplicarFiltro("");
    }

    @FXML
    public void listarItens(ActionEvent event) {
        aoLimparPesquisa(event);
        carregarTabela();
        mostrarTabela();
    }

    @FXML
    private void mostrarTabela() {
        tabelaItens.setVisible(true);
        tabelaItens.setManaged(true);
        dadosItens.setVisible(false);
        dadosItens.setManaged(false);
        dadosItens1.setVisible(false);
        dadosItens1.setManaged(false);
    }

    @FXML
    private void esconderTabela() {
        tabelaItens.setVisible(false);
        tabelaItens.setManaged(false);
        dadosItens.setVisible(true);
        dadosItens.setManaged(true);
        dadosItens1.setVisible(false);
        dadosItens1.setManaged(false);

        preencherCombosFormulario(categoriaItem, fornecedoresItem, estadoItem);
    }

    @FXML
    private void esconderTabela1() {
        tabelaItens.setVisible(false);
        tabelaItens.setManaged(false);
        dadosItens1.setVisible(true);
        dadosItens1.setManaged(true);
        dadosItens.setVisible(false);
        dadosItens.setManaged(false);

        preencherCombosFormulario(categoriaItem1, fornecedoresItem1, estadoItem1);
    }

    private void preencherCombosFormulario(ComboBox<String> cbCat, ComboBox<String> cbForn, ComboBox<String> cbEst) {
        ObservableList<String> nomes = FXCollections.observableArrayList();
        List<Categoria> categorias = sistema.listarCategorias();
        if (categorias != null) {
            for (Categoria c : categorias) {
                nomes.add(c.getNome());
            }
        }
        cbCat.setItems(nomes);

        ObservableList<String> listanomes = FXCollections.observableArrayList();
        List<Fornecedor> fornecedores = sistema.listarFornecedores();
        if (fornecedores != null) {
            for (Fornecedor f : fornecedores) {
                listanomes.add(f.getRazaoSocial());
            }
        }
        cbForn.setItems(listanomes);

        cbEst.setItems(FXCollections.observableArrayList("Novo", "Seminovo", "Usado", "Danificado"));
    }

    @FXML
    public void cadastrarItem(ActionEvent event) {
        String nomeitem = textoLimpo(nomeItem);
        String descricaoitem = textoLimpo(descricaoItem);
        String taxadiaria = textoLimpo(taxaDiaria);
        String valorreposicao = textoLimpo(valorReposicao);
        String estado = estadoItem.getValue();
        String categoriaNome = categoriaItem.getValue();
        String fornecedortxt = fornecedoresItem.getValue();

        Double taxa = parseDoubleValido(taxadiaria);
        Double valor = parseDoubleValido(valorreposicao);

        if (nomeitem.isBlank() || taxa == null || taxa < 0 || valor == null || valor < 0) {
            notificarPopUpErro(ERRO_CAMPOS_ITEM);
            return;
        }

        Categoria categoria = resolverCategoria(categoriaNome);
        if (categoria == null){
            notificarPopUpErro(ERRO_CAMPOS_ITEM);
            return;}
        Fornecedor fornecedor = resolverFornecedor(fornecedortxt);
        if (fornecedor == null){
            notificarPopUpErro(ERRO_CAMPOS_ITEM);
            return;}

        Item item = new Item(nomeitem, descricaoitem, taxa, estado, valor, categoria, fornecedor);

        try {
            if (sistema.cadastrarItem(item)) {
                notificarPopUp("Item cadastrado com sucesso");
                limparFormularioCadastro();
                listarItens(event);
            } else {
                notificarPopUpErro(ERRO_CAMPOS_ITEM);
            }
        } catch (RuntimeException e) {
            notificarPopUpErro(ERRO_CAMPOS_ITEM);
        }
    }

    private void limparFormularioCadastro() {
        nomeItem.clear();
        descricaoItem.clear();
        taxaDiaria.clear();
        valorReposicao.clear();
        estadoItem.getSelectionModel().clearSelection();
        fornecedoresItem.getSelectionModel().clearSelection();
        categoriaItem.getSelectionModel().clearSelection();
    }

    @FXML
    public void atualizarItem(ActionEvent event) {
        Item selecionado = obterItemParaAtualizar();
        if (selecionado == null) return;

        itemEmEdicao = selecionado;
       
        esconderTabela1();
        preencherCamposAtualizacao(selecionado);
    }

    private void preencherCamposAtualizacao(Item item) {
        nomeItem1.setText(item.getNome());
        descricaoItem1.setText(item.getDescricao());
        taxaDiaria1.setText(String.format("%.2f", item.getTaxaDiaria()).replace('.', ','));
        valorReposicao1.setText(String.format("%.2f", item.getValorReposicao()).replace('.', ','));
        estadoItem1.setValue(item.getEstadoConservacao());
        fornecedoresItem1.setValue(item.getFornecedor() != null ? item.getFornecedor().getRazaoSocial() : "");
        categoriaItem1.setValue(item.getCategoria() != null ? item.getCategoria().getNome() : null);
    }

    @FXML
    public void salvarAtualizacao(ActionEvent event) {
        if (itemEmEdicao == null) {
            notificarPopUpErro("Nenhum item selecionado para atualização.");
            return;
        }

        String nome = textoLimpo(nomeItem1);
        Double taxa = parseDoubleValido(textoLimpo(taxaDiaria1));
        Double valor = parseDoubleValido(textoLimpo(valorReposicao1));

        if (nome.isBlank() || taxa == null || taxa < 0 || valor == null || valor < 0) {
            notificarPopUpErro(ERRO_ATUALIZAR_CAMPOS_ITEM);
            return;
        }

        int id = itemEmEdicao.getId();

        try {
            boolean algumAtualizou = aplicarAtualizacoesItem(id, taxa, valor);
            if (algumAtualizou) {
                notificarPopUp("Item atualizado com sucesso");
            } else {
                notificarPopUpErro(ERRO_ATUALIZAR_CAMPOS_ITEM);
            }
        } catch (RuntimeException e) {
            notificarPopUpErro(ERRO_ATUALIZAR_CAMPOS_ITEM);
        }

        itemEmEdicao = null;
        listarItens(event);
    }

    private boolean aplicarAtualizacoesItem(int id, double taxa, double valor) {
        String nome = textoLimpo(nomeItem1);
        String descricao = textoLimpo(descricaoItem1);
        String estado = estadoItem1.getValue();

        Categoria categoria = resolverCategoria(categoriaItem1.getValue());
        Fornecedor fornecedor = resolverFornecedor(textoLimpo(fornecedoresItem1));

        String catIdNovo = categoria != null ? String.valueOf(categoria.getId()) : "";
        

        String fornIdNovo = fornecedor != null ? String.valueOf(fornecedor.getId()) : "";
        

        boolean atualizado = false;
        atualizado |= atualizarSeDiferente("nome", nome, id);
        atualizado |= atualizarSeDiferente("descricao", descricao, id);
        atualizado |= atualizarSeDiferente("taxaDiaria", String.valueOf(taxa), id);
        atualizado |= atualizarSeDiferente("valorReposicao", String.valueOf(valor), id);
        atualizado |= atualizarSeDiferente("estadoConservacao", estado, id);
        atualizado |= atualizarSeDiferente("categoria", catIdNovo, id);
        atualizado |= atualizarSeDiferente("fornecedor", fornIdNovo, id);
        return atualizado;
    }

    private Categoria resolverCategoria(String categoriaNome) {
        if (categoriaNome == null || categoriaNome.isBlank()) {
            return null;
        }
        List<Categoria> categorias = sistema.buscarCategoriaPorNome(categoriaNome);
        return categorias == null || categorias.isEmpty() ? null : categorias.getFirst();
    }

    private Fornecedor resolverFornecedor(String fornecedorNome) {
        if (fornecedorNome == null || fornecedorNome.isBlank()) {
            return null;
        }
        List<Fornecedor> fornecedores = sistema.buscarPesquisa(fornecedorNome, "razaoSocial");
        return fornecedores == null || fornecedores.isEmpty() ? null : fornecedores.getFirst();
    }

    private String textoLimpo(TextField campo) {
        return campo != null && campo.getText() != null ? campo.getText().trim() : "";
    }

    private String textoLimpo(ComboBox<String> combo) {
        return combo != null && combo.getValue() != null ? combo.getValue().trim() : "";
    }

    private Double parseDoubleValido(String texto) {
        if (texto == null || texto.isBlank()) {
            return null;
        }
        try {
            double valor = Double.parseDouble(texto.replace(',', '.'));
            return Double.isFinite(valor) ? valor : null;
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private boolean atualizarSeDiferente(String coluna, String valorNovo, int id) {
        if (valorNovo == null) {
            return false;
        }
        return sistema.atualizarItem(coluna, valorNovo, id);
    }

    private Item obterItemParaAtualizar() {
        Item selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado != null) return selecionado;

        Optional<Integer> id = pedirInteiro(PEDIR_ID_ITEM);
        if (id.isEmpty()) return null;

        Item item = sistema.buscarItem(id.get());
        if (item == null) {
            notificarPopUpErro("Item não encontrado.");
        }
        return item;
    }

    @FXML
    public void desativarItem(ActionEvent event) {
        mostrarTabela();
        Item item = tabela.getSelectionModel().getSelectedItem();
        if (item != null) {
            executarDesativacao(item.getId());
            carregarTabela();
            return;
        }

        Optional<Integer> id = pedirInteiro(PEDIR_ID_ITEM);
        if (id.isEmpty()) return;

        executarDesativacao(id.get());
        carregarTabela();
    }

    private void executarDesativacao(int id) {
        try {
            if (sistema.desativarItem(id)) {
                mostrarAlerta(AlertType.INFORMATION, "Sucesso", "Item desativado com sucesso!");
            } else {
                notificarPopUpErro("Erro ao desativar item!");
            }
        } catch (RuntimeException e) {
            notificarPopUpErro("Erro ao desativar item: " + e.getMessage());
        }
    }

    private void mostrarAlerta(AlertType tipo, String titulo, String mensagem) {
        Alert alert = new Alert(tipo);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensagem);
        alert.showAndWait();
    }
}