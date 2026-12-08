package apresentacao.fx;

import java.util.Optional;

import entidades.Fornecedor;
import javafx.collections.FXCollections;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.VBox;

public class MenuFornecedoresController extends MenuController {

    private static final String ID = "Digite o ID do fornecedor: ";
    private static final String NAO_ENCONTRADO = "Fornecedor não encontrado.";
    private static final String FILTRO_TODOS = "Todos";

    @FXML private TableView<Fornecedor> tabela;
    @FXML private ComboBox<String> filtro;
    @FXML private TableColumn<Fornecedor, String> colunaStatus;

    @FXML private VBox dadosFornecedor;
    @FXML private VBox tabelaFornecedor;

    @FXML private Label tituloFornecedor;

    @FXML private TextField txtNome;
    @FXML private TextField txtCNPJ;
    @FXML private TextField txtEmail;
    @FXML private TextField txtTelefone;

    @FXML private Button btnCadastrar;
    @FXML private Button btnAtualizar;

    private boolean listener = false;

    @Override
    protected String getTitulo() {
        return "Gerenciar Fornecedores";
    }

    @Override
    protected void aoExibir() {
        tabela.setPlaceholder(new Label("Nenhum fornecedor cadastrado"));
        if (!listener) {
            configurarListenersPesquisa();
            configurarColunaStatus();
            this.listener = true;
        }
        filtro.setValue(FILTRO_TODOS);
        listarFornecedores();
    }

    private void configurarListenersPesquisa() {
        if (pesquisa != null) {
            pesquisa.setOnKeyPressed(event -> {
                if (event.getCode() == KeyCode.ENTER) {
                    fazPesquisa(pesquisa.getText());
                }
            });
        }
        filtro.valueProperty().addListener((obs, antigo, novo) -> {
            if (novo != null) {
                fazPesquisa(pesquisa != null ? pesquisa.getText() : "");
            }
        });
    }

    private void configurarColunaStatus() {
        colunaStatus.setCellFactory(c -> new TableCell<Fornecedor, String>() {
            private final Label badge = new Label();

            @Override
            protected void updateItem(String status, boolean vazio) {
                super.updateItem(status, vazio);
                if (vazio || status == null) {
                    setGraphic(null);
                    setText(null);
                    return;
                }
                boolean ativo = "ATIVO".equals(status);
                configuraBadge(badge, ativo);
                setGraphic(badge);
                setText(null);
            }
        });
    }

    private void configuraBadge(Label badge, boolean ativo) {
        badge.setText(ativo ? "● Ativo" : "● Inativo");
        badge.setStyle(
                "-fx-background-color: " + (ativo ? "#d4edda" : "#f8d7da") + "; " +
                "-fx-text-fill: " + (ativo ? "#155724" : "#721c24") + "; " +
                "-fx-font-weight: bold; -fx-padding: 3 8 3 8; " +
                "-fx-background-radius: 10; -fx-font-size: 11px;");
    }

    private void tiraTabela() {
        tabelaFornecedor.setVisible(false);
        tabelaFornecedor.setManaged(false);

        dadosFornecedor.setVisible(true);
        dadosFornecedor.setManaged(true);
    }

    private void colocaTabela() {
        tabelaFornecedor.setVisible(true);
        tabelaFornecedor.setManaged(true);

        dadosFornecedor.setVisible(false);
        dadosFornecedor.setManaged(false);
    }

    @FXML private void trocaCadastro() {
        tiraTabela();

        tituloFornecedor.setText("Cadastrar Fornecedor");

        btnCadastrar.setVisible(true);
        btnCadastrar.setManaged(true);

        btnAtualizar.setVisible(false);
        btnAtualizar.setManaged(false);

        txtNome.clear();
        txtCNPJ.clear();
        txtEmail.clear();
        txtTelefone.clear();
    }

    @FXML private void trocaAtualizar() {
        Fornecedor alvo = obterFornecedorAlvo();
        if (alvo == null) return;

        tiraTabela();
        tituloFornecedor.setText("Atualizar Fornecedor");

        btnCadastrar.setVisible(false);
        btnCadastrar.setManaged(false);
        btnAtualizar.setVisible(true);
        btnAtualizar.setManaged(true);
        btnAtualizar.setUserData(alvo);

        txtNome.setText(alvo.getRazaoSocial());
        txtCNPJ.setText(alvo.getCnpj());
        txtEmail.setText(alvo.getEmail());
        txtTelefone.setText(alvo.getTelefone());
    }

    @FXML
    private void cadastrarFornecedor() {
        String nomeFornecedor = txtNome.getText().trim();
        String cnpjFornecedor = txtCNPJ.getText().trim();
        String emailFornecedor = txtEmail.getText().trim();
        String telefoneFornecedor = txtTelefone.getText().trim();

        Fornecedor fornecedor = new Fornecedor(nomeFornecedor, cnpjFornecedor, emailFornecedor, telefoneFornecedor);

        try {
            if (sistema.cadastrarFornecedor(fornecedor)) {
                notificarPopUp("Fornecedor cadastrado com sucesso!");
                txtNome.clear();
                txtCNPJ.clear();
                txtEmail.clear();
                txtTelefone.clear();
                listarFornecedores();
            } else {
                notificarPopUpErro("Erro ao cadastrar fornecedor, verifique se os campos estão preenchidos corretamente!");
            }
        } catch (RuntimeException e) {
            notificarPopUpErro("Erro ao cadastrar fornecedor: " + e.getMessage());
        }
    }

    private void fazPesquisa(String pesquisado) {
        colocaTabela();

        if (filtro.getValue() == null) {
            filtro.setValue(FILTRO_TODOS);
        }

        if (pesquisado == null || pesquisado.isBlank()) {
            listarFornecedores();
            return;
        }
        String termo = pesquisado.trim();
        switch (filtro.getValue()) {
            case FILTRO_TODOS -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(termo, FILTRO_TODOS)));
            case "ID" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(termo, "id")));
            case "Razão Social" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(termo, "razaoSocial")));
            case "CNPJ" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(termo, "cnpj")));
            case "E-mail" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(termo, "email")));
            case "Telefone" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(termo, "telefone")));
            default -> listarFornecedores();
        }
    }

    @FXML
    private void listarFornecedores() {
        colocaTabela();
        tabela.setItems(FXCollections.observableArrayList(sistema.listarFornecedores()));
    }

    @FXML
    private void atualizarFornecedor() {
        Fornecedor atual = (Fornecedor) btnAtualizar.getUserData();
        if (atual == null) return;

        String nome = txtNome.getText().trim();
        String cnpj = txtCNPJ.getText().trim();
        String email = txtEmail.getText().trim();
        String telefone = txtTelefone.getText().trim();

        int id = atual.getId();
        Fornecedor editado = new Fornecedor(nome, cnpj, email, telefone);
        editado.setId(id);
        
        try {
            if (sistema.atualizarFornecedor(editado)) {
                notificarPopUp("Fornecedor atualizado com sucesso.");
                btnAtualizar.setUserData(null);
                txtNome.clear();
                txtCNPJ.clear();
                txtEmail.clear();
                txtTelefone.clear();
                mostraFornecedor(id);
            } else {
                notificarPopUpErro("Erro ao atualizar fornecedor, verifique se os campos estão escritos corretamente.");
            }
        } catch (RuntimeException e) {
            notificarPopUpErro("Erro ao atualizar fornecedor: " + e.getMessage());
        }
    }

    @FXML
    private void desativarFornecedor() {
        Fornecedor fornecedor = obterFornecedorAlvo();
        if (fornecedor == null) return;

        int id = fornecedor.getId();

        if (!confirmar("Tem certeza que deseja desativar \"" + fornecedor.getRazaoSocial() + "\"?")) {
            return;
        }

        try {
            if (sistema.desativarFornecedor(id)) {
                notificarPopUp("Fornecedor desativado com sucesso");
                mostraFornecedor(id);
            } else {
                erro("Erro ao desativar fornecedor");
            }
        } catch (RuntimeException e) {
            erro("Erro ao desativar fornecedor: " + e.getMessage());
        }
    }

    private Fornecedor obterFornecedorAlvo() {
        Fornecedor atual = tabela.getSelectionModel().getSelectedItem();
        tabela.getSelectionModel().clearSelection();

        if (atual == null) {
            Optional<Integer> id = pedirInteiro(ID);
            if (id.isEmpty()) return null;
            atual = sistema.buscarFornecedor(id.get());
            if (atual == null) {
                notificarPopUpErro(NAO_ENCONTRADO);
            }
        }
        return atual;
    }

    private void mostraFornecedor(int id) {
        Fornecedor fornecedor = sistema.buscarFornecedor(id);
        if (fornecedor == null) {
            info("Fornecedor não cadastrado.");
            return;
        }

        colocaTabela();
        tabela.getItems().setAll(fornecedor);
    }

    @FXML
    private void aoLimparPesquisa() {
        colocaTabela();
        if (pesquisa != null) {
            pesquisa.clear();
        }
        filtro.setValue(FILTRO_TODOS);
        listarFornecedores();
    }
}