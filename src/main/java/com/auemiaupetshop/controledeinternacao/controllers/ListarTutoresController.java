package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Tutor;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.util.Duration;
import java.io.IOException;

public class ListarTutoresController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================
    @FXML private TextField txtPesquisa;
    @FXML private TableView<Tutor> tabelaTutores;
    @FXML private TableColumn<Tutor, Integer> colId;
    @FXML private TableColumn<Tutor, String> colNome;
    @FXML private TableColumn<Tutor, String> colTelefone;
    @FXML private TableColumn<Tutor, String> colEmail;
    @FXML private TableColumn<Tutor, Void> colAcoes;

    // =========================================================
    // ======================= ATRIBUTOS =======================
    // =========================================================
    private final TutorDAO tutorDAO = new TutorDAO(); // DAO responsável por Tutores
    private ObservableList<Tutor> listaOriginal;       // Lista completa antes de filtros

    // =========================================================
    // ==================== INICIALIZAÇÃO ======================
    // =========================================================
    @FXML
    public void initialize() {

        configurarColunas();   // Configura todas as colunas da tabela
        configurarAcoes();     // Configura eventos e botões dentro da tabela
        carregarTutores();     // Carrega todos os tutores iniciais
        configurarPesquisa();  // Adiciona filtro automático no campo de busca
    }

    // =========================================================
    // ==================== CONFIGURAÇÕES ======================
    // =========================================================
    private void configurarColunas() {

        // ----- Vinculação de valores às colunas -----
        colId.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());

        colNome.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getNome()));

        colTelefone.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getTelefone()));

        colEmail.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getEmail()));

        tabelaTutores.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);

        colAcoes.setResizable(false); // Mantém coluna de ações com tamanho fixo
    }

    private void configurarAcoes() {

        // ----- Criação da coluna com botão Excluir -----
        colAcoes.setCellFactory(col -> new TableCell<>() {

            private final Button btnExcluir = new Button("", new FontIcon("fas-trash"));
            private final HBox box = new HBox(10, btnExcluir);

            {
                box.setAlignment(Pos.CENTER);                     // Centraliza conteúdo
                btnExcluir.getStyleClass().add("botao-excluir");  // Classe CSS personalizada

                btnExcluir.setOnAction(e ->
                        excluirTutor(getTableView().getItems().get(getIndex()))); // Chamada ao excluir
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box); // Exibe caixa somente quando houver linha válida
            }
        });

        // ----- Ação ao dar dois cliques para editar -----
        tabelaTutores.setRowFactory(tv -> {

            TableRow<Tutor> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    abrirEditorTutor(row.getItem()); // Abre janela de edição
                }
            });

            return row;
        });
    }

    private void configurarPesquisa() {

        // ----- Filtro acionado enquanto o usuário digita -----
        txtPesquisa.textProperty().addListener((obs, o, n) -> filtrarTutores(n));
    }

    // =========================================================
    // ========================= AÇÕES =========================
    // =========================================================
    private void carregarTutores() {

        // ----- Carrega lista original -----
        listaOriginal = FXCollections.observableArrayList(tutorDAO.listarTodos());
        tabelaTutores.setItems(listaOriginal);
    }

    private void filtrarTutores(String filtro) {

        // ----- Lista completa quando filtro vazio -----
        if (filtro == null || filtro.isBlank()) {
            tabelaTutores.setItems(listaOriginal);
            return;
        }

        String termo = filtro.toLowerCase();

        // ----- Filtragem por nome, telefone ou email -----
        ObservableList<Tutor> filtrada = listaOriginal.filtered(t ->
                t.getNome().toLowerCase().contains(termo)
                        || (t.getTelefone() != null && t.getTelefone().toLowerCase().contains(termo))
                        || (t.getEmail() != null && t.getEmail().toLowerCase().contains(termo))
        );

        tabelaTutores.setItems(filtrada);
    }

    private void excluirTutor(Tutor tutor) {

        // ----- Caixa de confirmação -----
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar exclusão");
        confirm.setHeaderText("Excluir tutor " + tutor.getNome() + "?");
        confirm.setContentText("Esta ação removerá o tutor permanentemente.");

        // ===========================
        // APLICAR CSS AO ALERT
        // ===========================
        DialogPane dialogPane = confirm.getDialogPane();
        dialogPane.getStylesheets().add(
                getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css").toExternalForm()
        );
        dialogPane.getStyleClass().add("dialog-pane"); // aplica classe do CSS
        // ===========================

        confirm.showAndWait().ifPresent(result -> {

            if (result == ButtonType.OK) {

                tutorDAO.excluir(tutor.getId()); // Remove no banco
                carregarTutores();               // Atualiza tabela

                // ----- Notificação visual -----
                Notifications notification = Notifications.create()
                        .title("Tutor removido")
                        .text("Tutor excluído com sucesso!")
                        .hideAfter(Duration.seconds(3))
                        .position(Pos.BOTTOM_RIGHT);

                notification.show();

                // ================================
                // Aplicar CSS ao popup da notificação
                // ================================
                Platform.runLater(() -> {
                    for (Window window : Window.getWindows()) {
                        if (window instanceof PopupWindow) {
                            Scene scene = ((PopupWindow) window).getScene();
                            if (scene != null) {
                                scene.getStylesheets().add(
                                        getClass()
                                                .getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                                                .toExternalForm()
                                );
                            }
                        }
                    }
                });
            }
        });
    }

    private void abrirEditorTutor(Tutor tutor) {

        try {
            // ----- Carrega o FXML de edição -----
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditTutor.fxml"));

            Parent root = loader.load();

            // Passa o tutor selecionado para o controller da tela
            EditTutorController controller = loader.getController();
            controller.setTutor(tutor);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                            .toExternalForm()
            );

            Stage stage = new Stage();

            // ----- ÍCONE DA JANELA -----
            stage.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            stage.setTitle("Editar Tutor - " + tutor.getNome());
            stage.initOwner(tabelaTutores.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.setMinWidth(400);
            stage.showAndWait();

            carregarTutores(); // Recarrega lista após edição

        } catch (IOException e) {
            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor: " + e.getMessage()).showAndWait();
        }
    }
}