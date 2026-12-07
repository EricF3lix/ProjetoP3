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
    private static final String ERRO_CAMPOS =
            "Erro ao cadastrar fornecedor, verifique se os campos estão preenchidos corretamente.";
    private static final String ERRO_ATUALIZAR_CAMPOS =
            "Erro ao atualizar fornecedor, verifique se os campos estão preenchidos corretamente.";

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
            if (pesquisa != null) {
                pesquisa.setOnKeyPressed(event -> {
                    if (event.getCode() == KeyCode.ENTER) {
                        fazPesquisa(pesquisa.getText());
                    }
                });
            }
            this.listener = true;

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
        filtro.setValue("Todos");
        listarFornecedores();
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

    private void limparCamposFormulario() {
        txtNome.clear();
        txtCNPJ.clear();
        txtEmail.clear();
        txtTelefone.clear();
    }

    private boolean camposValidos(String nome, String cnpj, String email, String telefone) {
        boolean nomeOk = !nome.isBlank();
        boolean cnpjOk = cnpj.matches("\\d{14}");
        boolean emailOk = email.matches("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");
        boolean telefoneOk = telefone.isEmpty() || telefone.matches("\\d{10,11}");
        return nomeOk && cnpjOk && emailOk && telefoneOk;
    }

    @FXML private void trocaCadastro() {
        tiraTabela();

        tituloFornecedor.setText("Cadastrar Fornecedor");

        btnCadastrar.setVisible(true);
        btnCadastrar.setManaged(true);

        btnAtualizar.setVisible(false);
        btnAtualizar.setManaged(false);

        limparCamposFormulario();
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

        if (!camposValidos(nomeFornecedor, cnpjFornecedor, emailFornecedor, telefoneFornecedor)) {
            notificarPopUpErro(ERRO_CAMPOS);
            return;
        }

        Fornecedor fornecedor = new Fornecedor(nomeFornecedor, cnpjFornecedor, emailFornecedor, telefoneFornecedor);

        try {
            if (sistema.cadastrarFornecedor(fornecedor)) {
                notificarPopUp("Fornecedor cadastrado com sucesso!");
                limparCamposFormulario();
            } else {
                notificarPopUpErro(ERRO_CAMPOS);
            }
        } catch (RuntimeException e) {
            notificarPopUpErro(ERRO_CAMPOS);
        }
    }

    private void fazPesquisa(String pesquisado) {
        colocaTabela();

        if (filtro.getValue() == null) {
            filtro.getSelectionModel().selectFirst();
        }

        switch (filtro.getValue()) {
            case "Todos" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(pesquisado, "todos")));
            case "ID" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(pesquisado, "id")));
            case "Razão Social" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(pesquisado, "razaoSocial")));
            case "CNPJ" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(pesquisado, "cnpj")));
            case "E-mail" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(pesquisado, "email")));
            case "Telefone" -> tabela.setItems(FXCollections.observableArrayList(sistema.buscarPesquisa(pesquisado, "telefone")));
            default -> filtro.getSelectionModel().selectFirst();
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

        if (!camposValidos(nome, cnpj, email, telefone)) {
            notificarPopUpErro(ERRO_ATUALIZAR_CAMPOS);
            return;
        }

        int id = atual.getId();
        Fornecedor editado = new Fornecedor(nome, cnpj, email, telefone);
        editado.setId(id);

        try {
            if (sistema.atualizarFornecedor(editado)) {
                notificarPopUp("Fornecedor atualizado com sucesso.");
                btnAtualizar.setUserData(null);
                limparCamposFormulario();
                mostraFornecedor(id);
            } else {
                notificarPopUpErro(ERRO_ATUALIZAR_CAMPOS);
            }
        } catch (RuntimeException e) {
            notificarPopUpErro(ERRO_ATUALIZAR_CAMPOS);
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
        filtro.getSelectionModel().clearSelection();
    }
}