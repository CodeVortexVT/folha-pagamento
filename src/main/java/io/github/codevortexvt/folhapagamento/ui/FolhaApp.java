package io.github.codevortexvt.folhapagamento.ui;

import io.github.codevortexvt.folhapagamento.model.Funcionario;
import io.github.codevortexvt.folhapagamento.model.FuncionarioNaoEncontradoException;
import io.github.codevortexvt.folhapagamento.repository.FuncionarioRepository;
import io.github.codevortexvt.folhapagamento.service.FolhaPagamentoService;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.beans.binding.BooleanBinding;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Dialog;
import javafx.scene.control.Label;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.net.URL;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.function.Function;
import java.nio.file.Path;

public class FolhaApp extends Application {

    private static final NumberFormat REAIS =
            NumberFormat.getCurrencyInstance(Locale.of("pt", "BR"));

    private final FolhaPagamentoService folha = new FolhaPagamentoService(new FuncionarioRepository(
            Path.of(System.getProperty("user.home"), "folha-pagamento.db").toString()));

    private final ObservableList<Funcionario> funcionarios = FXCollections.observableArrayList();
    private final TableView<Funcionario> tabela = new TableView<>(funcionarios);


    private final TextField campoNome = new TextField();
    private final TextField campoSalario = new TextField();
    private final TextField campoImposto = new TextField();

    private final Label total = new Label();
    private final Label mensagem = new Label();

    private Stage janela;
    private String estilo;

    // Something the user asked for that talks to the database, so it may throw SQLException.
    @FunctionalInterface
    private interface Acao {
        void executar() throws SQLException;
    }

    @Override
    public void start(Stage stage) {
        janela = stage;
        estilo = carregarEstilo();

        BorderPane raiz = new BorderPane();
        raiz.setPadding(new Insets(16));
        raiz.setTop(criarCabecalho());
        raiz.setCenter(criarTabela());
        raiz.setRight(criarFormulario());
        raiz.setBottom(criarRodape());

        Scene cena = new Scene(raiz, 980, 560);
        cena.getStylesheets().add(estilo);

        stage.setTitle("Folha de Pagamento");
        stage.setScene(cena);
        stage.setMinWidth(820);
        stage.setMinHeight(420);
        stage.show();

        try {
            folha.iniciar();
        } catch (SQLException e) {
            mostrarErro("Não foi possível abrir o banco de dados: " + e.getMessage());
            Platform.exit();
            return;
        }
        executar(this::recarregar);
    }

    private String carregarEstilo() {
        URL css = getClass().getResource("/folha.css");
        if (css == null) {
            throw new IllegalStateException("folha.css não encontrado em src/main/resources.");
        }
        return css.toExternalForm();
    }

    // ---------------------------------------------------------------- building the window

    private Label criarCabecalho() {
        Label titulo = new Label("Folha de Pagamento");
        titulo.getStyleClass().add("titulo");
        BorderPane.setMargin(titulo, new Insets(0, 0, 12, 0));
        return titulo;
    }

    private TableView<Funcionario> criarTabela() {
        TableColumn<Funcionario, Integer> colunaId = coluna("Id", Funcionario::getId);
        colunaId.setPrefWidth(60);
        colunaId.setMaxWidth(80);

        TableColumn<Funcionario, String> colunaNome = coluna("Nome", Funcionario::getNome);
        colunaNome.setPrefWidth(200);

        tabela.getColumns().addAll(List.of(
                colunaId,
                colunaNome,
                colunaDinheiro("Salário bruto", Funcionario::getSalarioBruto),
                colunaDinheiro("Imposto", Funcionario::getImposto),
                colunaDinheiro("Salário líquido", Funcionario::salarioLiquido)));

        tabela.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        tabela.setPlaceholder(new Label("Nenhum funcionário cadastrado."));
        tabela.setOnKeyPressed(evento -> {
            if (evento.getCode() == KeyCode.DELETE) {
                executar(this::excluir);
            }
        });
        return tabela;
    }

    private static <T> TableColumn<Funcionario, T> coluna(
            String titulo, Function<Funcionario, T> valor) {
        TableColumn<Funcionario, T> coluna = new TableColumn<>(titulo);
        coluna.setCellValueFactory(
                linha -> new ReadOnlyObjectWrapper<>(valor.apply(linha.getValue())));
        return coluna;
    }

    private static TableColumn<Funcionario, Double> colunaDinheiro(
            String titulo, Function<Funcionario, Double> valor) {
        TableColumn<Funcionario, Double> coluna = coluna(titulo, valor);
        coluna.setCellFactory(c -> new TableCell<>() {
            @Override
            protected void updateItem(Double quantia, boolean vazia) {
                super.updateItem(quantia, vazia);
                setText(vazia || quantia == null ? null : REAIS.format(quantia));
                setAlignment(Pos.CENTER_RIGHT);
            }
        });
        return coluna;
    }

    private VBox criarFormulario() {
        Label titulo = new Label("Novo funcionário");
        titulo.getStyleClass().add("subtitulo");

        campoNome.setPromptText("Ana Souza");
        campoSalario.setPromptText("3500,00");
        campoImposto.setPromptText("420,00");

        GridPane grade = new GridPane();
        grade.setHgap(8);
        grade.setVgap(8);
        grade.addRow(0, new Label("Nome"), campoNome);
        grade.addRow(1, new Label("Salário bruto"), campoSalario);
        grade.addRow(2, new Label("Imposto"), campoImposto);

        for (TextField campo : List.of(campoNome, campoSalario, campoImposto)) {
            GridPane.setHgrow(campo, Priority.ALWAYS);
            campo.setOnAction(evento -> executar(this::cadastrar));   // Enter in a field
        }

        Button botaoCadastrar = new Button("Cadastrar");
        botaoCadastrar.setMaxWidth(Double.MAX_VALUE);
        botaoCadastrar.setOnAction(evento -> executar(this::cadastrar));

        VBox formulario = new VBox(12, titulo, grade, botaoCadastrar);
        formulario.setPadding(new Insets(16));
        formulario.setPrefWidth(320);
        formulario.getStyleClass().add("formulario");
        BorderPane.setMargin(formulario, new Insets(0, 0, 0, 16));
        return formulario;
    }

    private HBox criarRodape() {
        Button botaoAumentar = new Button("Aumentar salário…");
        botaoAumentar.setOnAction(evento -> executar(this::aumentarSalario));

        Button botaoExcluir = new Button("Excluir");
        botaoExcluir.getStyleClass().add("perigo");
        botaoExcluir.setOnAction(evento -> executar(this::excluir));

        BooleanBinding nadaSelecionado = tabela.getSelectionModel().selectedItemProperty().isNull();
        botaoAumentar.disableProperty().bind(nadaSelecionado);
        botaoExcluir.disableProperty().bind(nadaSelecionado);

        mensagem.getStyleClass().add("mensagem");
        mensagem.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(mensagem, Priority.ALWAYS);

        total.getStyleClass().add("total");

        HBox rodape = new HBox(10, botaoAumentar, botaoExcluir, mensagem, total);
        rodape.setAlignment(Pos.CENTER_LEFT);
        rodape.setPadding(new Insets(12, 0, 0, 0));
        rodape.getStyleClass().add("rodape");
        BorderPane.setMargin(rodape, new Insets(12, 0, 0, 0));
        return rodape;
    }

    // ---------------------------------------------------------------- the user's actions

    private void executar(Acao acao) {
        try {
            acao.executar();
        } catch (FuncionarioNaoEncontradoException | IllegalArgumentException e) {
            mostrarErro(e.getMessage());
        } catch (SQLException e) {
            mostrarErro("Erro no banco de dados: " + e.getMessage());
        }
    }

    private void recarregar() throws SQLException {
        funcionarios.setAll(folha.listar());
        total.setText("Total líquido: " + REAIS.format(folha.totalFolhaLiquida()));
    }

    private void selecionar(int id) {
        for (Funcionario funcionario : funcionarios) {
            if (funcionario.getId() == id) {
                tabela.getSelectionModel().select(funcionario);
                tabela.scrollTo(funcionario);
                return;
            }
        }
    }

    private void cadastrar() throws SQLException {
        double salarioBruto = lerNumero(campoSalario.getText(), "Salário bruto");
        double imposto = lerNumero(campoImposto.getText(), "Imposto");
        Funcionario novo = folha.cadastrar(campoNome.getText(), salarioBruto, imposto);

        campoNome.clear();
        campoSalario.clear();
        campoImposto.clear();
        campoNome.requestFocus();

        recarregar();
        selecionar(novo.getId());
        mensagem.setText("Funcionário " + novo.getNome()
                + " cadastrado (id " + novo.getId() + ").");
    }

    private void aumentarSalario() throws SQLException {
        Funcionario selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            return;
        }
        TextInputDialog dialogo = new TextInputDialog("10");
        prepararDialogo(dialogo, "Aumentar salário");
        dialogo.setHeaderText(selecionado.getNome() + ": "
                + REAIS.format(selecionado.getSalarioBruto()) + " bruto");
        dialogo.setContentText("Percentual de aumento (%):");

        Optional<String> resposta = dialogo.showAndWait();
        if (resposta.isEmpty()) {
            return;                                    // Cancel, or the dialog was closed
        }
        double porcentagem = lerNumero(resposta.get(), "Percentual");
        Funcionario atualizado = folha.aplicarAumento(selecionado.getId(), porcentagem);

        recarregar();
        selecionar(atualizado.getId());
        mensagem.setText("Novo salário bruto de " + atualizado.getNome() + ": "
                + REAIS.format(atualizado.getSalarioBruto()) + ".");
    }

    private void excluir() throws SQLException {
        Funcionario selecionado = tabela.getSelectionModel().getSelectedItem();
        if (selecionado == null) {
            return;
        }
        ButtonType botaoExcluir = new ButtonType("Excluir", ButtonBar.ButtonData.OK_DONE);
        ButtonType botaoCancelar = new ButtonType("Cancelar", ButtonBar.ButtonData.CANCEL_CLOSE);
        Alert confirmacao = new Alert(Alert.AlertType.CONFIRMATION,
                "Esta ação não pode ser desfeita.", botaoExcluir, botaoCancelar);
        prepararDialogo(confirmacao, "Excluir funcionário");
        confirmacao.setHeaderText("Excluir " + selecionado.getNome() + "?");

        Optional<ButtonType> escolha = confirmacao.showAndWait();
        if (escolha.isEmpty() || escolha.get() != botaoExcluir) {
            return;
        }
        Funcionario excluido = folha.deletarFuncionario(selecionado.getId());
        recarregar();
        mensagem.setText("Funcionário " + excluido.getNome() + " excluído.");
    }

    // ---------------------------------------------------------------- helpers

    private static double lerNumero(String texto, String campo) {
        if (texto == null || texto.isBlank()) {
            throw new IllegalArgumentException("Preencha o campo " + campo + ".");
        }
        try {
            return Double.parseDouble(texto.trim().replace(',', '.'));
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(
                    campo + ": \"" + texto.trim() + "\" não é um número.");
        }
    }

    private void prepararDialogo(Dialog<?> dialogo, String titulo) {
        dialogo.initOwner(janela);
        dialogo.setTitle(titulo);
        dialogo.getDialogPane().getStylesheets().add(estilo);
    }

    private void mostrarErro(String texto) {
        Alert alerta = new Alert(Alert.AlertType.ERROR, texto);
        prepararDialogo(alerta, "Erro");
        alerta.setHeaderText(null);
        alerta.showAndWait();
        mensagem.setText("");
    }
}
