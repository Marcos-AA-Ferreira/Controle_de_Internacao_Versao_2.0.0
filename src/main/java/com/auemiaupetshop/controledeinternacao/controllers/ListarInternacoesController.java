package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.geometry.Pos;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;

import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.List;

public class ListarInternacoesController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private TableView<Internacao> tabelaInternacoes;
    @FXML private TableColumn<Internacao, String> colPet;
    @FXML private TableColumn<Internacao, String> colTutor;
    @FXML private TableColumn<Internacao, String> colEntrada;
    @FXML private TableColumn<Internacao, String> colSaida;
    @FXML private TableColumn<Internacao, String> colStatus;
    @FXML private TableColumn<Internacao, String> colMotivo;
    @FXML private TableColumn<Internacao, String> colTerapeutica;
    @FXML private TableColumn<Internacao, Void> colAcoes;

    @FXML private VBox painelSemInternacoes;
    @FXML private VBox painelInternacoes;
    @FXML private ImageView logoImagem;
    @FXML private ComboBox<String> comboFiltro;
    @FXML private TextField txtPesquisa;
    @FXML private HBox boxPesquisa;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================

    private final InternacaoDAO internacaoDAO = new InternacaoDAO();
    private final TerapeuticaDAO terapeuticaDAO = new TerapeuticaDAO();
    private ObservableList<Internacao> listaOriginal;
    private static final DateTimeFormatter DATA_FMT = DateTimeFormatter.ofPattern("dd/MM/yyyy");

    // =========================================================
    // ======================== INICIALIZA ======================
    // =========================================================

    @FXML
    public void initialize() {
        configurarLogo();     // define imagem superior
        configurarTabela();   // monta colunas e ações
        configurarFiltros();  // ativa filtros e pesquisa
        carregarInternacoes();// traz dados do banco
    }

    // =========================================================
    // ==================== CONFIGURAÇÕES =======================
    // =========================================================

    private void configurarLogo() {

        // carrega imagem do cabeçalho
        logoImagem.setImage(new Image(getClass().getResourceAsStream(
                "/com/auemiaupetshop/controledeinternacao/imagens/images.png")));
    }

    private void configurarFiltros() {

        // lista de opções de filtro por status
        comboFiltro.setItems(FXCollections.observableArrayList("Ativas", "Encerradas", "Todas"));
        comboFiltro.getSelectionModel().select("Ativas");

        // aplica novamente filtros após mudança
        comboFiltro.setOnAction(e -> aplicarFiltros());
        txtPesquisa.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());
    }

    private void configurarTabela() {

        // vincula cada coluna a dados da internação
        colPet.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPetNome()));
        colTutor.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTutorNome()));

        colEntrada.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(formatarData(c.getValue().getDataEntrada())));

        colSaida.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(formatarData(c.getValue().getDataSaida())));

        colStatus.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().isAtiva() ? "Ativa" : "Encerrada"));

        colMotivo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getMotivo()));

        // mostra o nome da terapêutica associada
        colTerapeutica.setCellValueFactory(c -> {
            Integer id = c.getValue().getTerapeuticaId();
            if (id == null) return new javafx.beans.property.SimpleStringProperty("—");

            String nome = terapeuticaDAO.buscarNomePorId(id);
            return new javafx.beans.property.SimpleStringProperty(nome != null ? nome : "—");
        });

        // cria célula com botão para finalizar internação
        colAcoes.setCellFactory(col -> new TableCell<>() {

            private final Button btnFinalizar = new Button("Finalizar");

            {
                btnFinalizar.getStyleClass().add("botao-finalizar");

                // ação ao clicar no botão
                btnFinalizar.setOnAction(e -> finalizarInternacao(getItemAtual()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);

                if (empty) {
                    setGraphic(null);
                    return;
                }

                Internacao atual = getItemAtual();
                HBox box = new HBox(10);

                if (atual.isAtiva()) {
                    box.getChildren().add(btnFinalizar);
                }

                box.setAlignment(Pos.CENTER);
                setGraphic(box);
            }

            private Internacao getItemAtual() {
                return getTableView().getItems().get(getIndex());
            }
        });

        tabelaInternacoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        // evento de duplo clique para abrir detalhes
        tabelaInternacoes.setRowFactory(tv -> {
            TableRow<Internacao> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    mostrarDetalhes(row.getItem());
                }
            });

            return row;
        });
    }

    // =========================================================
    // ========================== AÇÕES =========================
    // =========================================================

    private void carregarInternacoes() {

        // obtém toda a lista do banco
        listaOriginal = FXCollections.observableArrayList(internacaoDAO.listarTodas());

        aplicarFiltros();
    }

    private void aplicarFiltros() {

        if (listaOriginal == null) return;

        String filtroStatus = comboFiltro.getSelectionModel().getSelectedItem();
        String termo = txtPesquisa.getText() != null ? txtPesquisa.getText().toLowerCase() : "";

        boolean mostrarPesquisa = !"Ativas".equals(filtroStatus);

        // mostra ou oculta barra de pesquisa
        boxPesquisa.setVisible(mostrarPesquisa);
        boxPesquisa.setManaged(mostrarPesquisa);

        // aplica filtros
        ObservableList<Internacao> filtradas = listaOriginal.filtered(i -> {

            boolean statusOk = switch (filtroStatus) {
                case "Encerradas" -> !i.isAtiva();
                case "Ativas" -> i.isAtiva();
                default -> true;
            };

            boolean textoOk =
                    termo.isBlank()
                            || i.getPetNome().toLowerCase().contains(termo)
                            || i.getTutorNome().toLowerCase().contains(termo)
                            || i.getMotivo().toLowerCase().contains(termo)
                            || i.getStatus().toLowerCase().contains(termo);

            return statusOk && textoOk;
        });

        tabelaInternacoes.setPlaceholder(new Label(
                filtradas.isEmpty()
                        ? "Nenhum resultado encontrado para os filtros aplicados."
                        : ""
        ));

        atualizarTabela(filtradas);
    }

    private void atualizarTabela(List<Internacao> lista) {

        boolean vazia = (lista == null || lista.isEmpty());
        boolean pesquisaVazia = txtPesquisa.getText() == null || txtPesquisa.getText().isBlank();

        if (vazia) {
            if (pesquisaVazia) {

                // nenhum registro na base
                painelInternacoes.setVisible(false);
                painelSemInternacoes.setVisible(true);

                tabelaInternacoes.setItems(FXCollections.observableArrayList());
            } else {

                // pesquisa sem resultados
                painelInternacoes.setVisible(true);
                painelSemInternacoes.setVisible(true);

                tabelaInternacoes.setItems(FXCollections.observableArrayList());
            }
        } else {
            tabelaInternacoes.setItems(FXCollections.observableArrayList(lista));

            painelInternacoes.setVisible(true);
            painelSemInternacoes.setVisible(false);
        }
    }

    private void finalizarInternacao(Internacao i) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "A data de saída será registrada como hoje.",
                ButtonType.OK, ButtonType.CANCEL);

        alert.setTitle("Finalizar Internação");
        alert.setHeaderText("Deseja encerrar a internação de " + i.getPetNome() + "?");

        // ---- APLICA CSS AO ALERT ----
        DialogPane dialogPane = alert.getDialogPane();

        String cssAlert = "/com/auemiaupetshop/controledeinternacao/css/estilo.css";
        URL cssURL = getClass().getResource(cssAlert);

        if (cssURL != null) {
            dialogPane.getStylesheets().add(cssURL.toExternalForm());
            dialogPane.getStyleClass().add("alert-pane");
        } else {
            System.out.println("❌ CSS do alerta NÃO encontrado: " + cssAlert);
        }

        // ---- EXIBE ALERTA ----
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {

                internacaoDAO.finalizarInternacao(i.getId(), LocalDate.now());

                // -------------------------
                // NOTIFICAÇÃO
                // -------------------------
                var notification = Notifications.create()
                        .title("Internação Encerrada")
                        .text("Internação do pet " + i.getPetNome() + " foi finalizada com sucesso!")
                        .position(Pos.BOTTOM_RIGHT);

                notification.showInformation();

                // ---- APLICA CSS NA NOTIFICAÇÃO ----
                Platform.runLater(() -> {
                    String cssNotif = "/com/auemiaupetshop/controledeinternacao/css/estilo.css";
                    URL cssNotifURL = getClass().getResource(cssNotif);

                    if (cssNotifURL == null) {
                        System.out.println("❌ CSS da notificação NÃO encontrado");
                        return;
                    }

                    for (Window w : Window.getWindows()) {
                        if (w instanceof PopupWindow popup) {

                            Scene s = popup.getScene();
                            if (s != null && !s.getStylesheets().contains(cssNotifURL.toExternalForm())) {
                                s.getStylesheets().add(cssNotifURL.toExternalForm());
                                s.getRoot().getStyleClass().add("notification-pane");
                            }
                        }
                    }
                });

                listaOriginal = FXCollections.observableArrayList(internacaoDAO.listarTodas());
                aplicarFiltros();
            }
        });
    }

    private void mostrarDetalhes(Internacao i) {
        try {
        // =========================================================
        // 🔮 FUTURO: abrir janela de Detalhes da Internação
        // (mantido exatamente como estava, apenas comentado)
        // =========================================================
        /*
        FXMLLoader loader = new FXMLLoader(getClass().getResource(
                "/com/auemiaupetshop/controledeinternacao/fxml/DetalhesInternacao.fxml"));
        Parent root = loader.load();

        DetalhesInternacaoController controller = loader.getController();
        controller.setInternacao(i);

        Scene scene = new Scene(root);

        scene.getStylesheets().add(
                getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                        .toExternalForm()
        );

        Stage stage = new Stage();
        stage.setTitle("Relatório de Internação - " + i.getPetNome());
        stage.setScene(scene);
        stage.setResizable(false);
        stage.show();
        */

            // =========================================================
            // ========== ABERTURA DO EDITOR DE INTERNAÇÃO =============
            // =========================================================

            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditInternacao.fxml"));
            Parent root = loader.load();

            EditarInternacaoController controller = loader.getController();
            controller.setInternacao(i);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/css/estilo.css").toExternalForm());

            Stage stage = new Stage();

            stage.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            stage.setTitle("Editar Internação - " + i.getPetNome());
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabelaInternacoes.getScene().getWindow());
            stage.setMinWidth(600);
            stage.setMinHeight(600);
            stage.showAndWait();

            // após edição, recarrega lista
            listaOriginal = FXCollections.observableArrayList(internacaoDAO.listarTodas());
            aplicarFiltros();

        } catch (Exception e) {

            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR, "Erro ao abrir editor: " + e.getMessage()).showAndWait();
        }
    }

    // =========================================================
    // ======================= UTILITÁRIOS ======================
    // =========================================================

    private String formatarData(LocalDate data) {
        return data != null ? data.format(DATA_FMT) : "—";
    }
}