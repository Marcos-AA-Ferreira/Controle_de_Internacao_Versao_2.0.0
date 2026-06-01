package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.util.Duration;

import java.io.IOException;

public class ListarTerapeuticasController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================
    @FXML private TableView<Terapeutica> tabelaTerap;
    @FXML private TableColumn<Terapeutica, String> colDesc;
    @FXML private TableColumn<Terapeutica, String> colResumo;
    @FXML private TableColumn<Terapeutica, String> colQtdMed;
    @FXML private TableColumn<Terapeutica, String> colObs;
    @FXML private TableColumn<Terapeutica, Void> colAcoes;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================
    private final TerapeuticaDAO dao = new TerapeuticaDAO(); // Acesso ao banco
    private ObservableList<Terapeutica> lista;               // Lista principal exibida

    // =========================================================
    // ==================== INICIALIZAÇÃO ======================
    // =========================================================
    @FXML
    public void initialize() {
        configurarColunas();  // Configuração visual das colunas
        configurarAcoes();    // Botões e duplo clique
        carregarTerap();      // Carregamento inicial
    }

    // =========================================================
    // ================= CONFIGURAÇÃO DAS COLUNAS ==============
    // =========================================================
    private void configurarColunas() {

        // ----- Descrição da terapêutica -----
        colDesc.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getDescricao())
        );

        // ----- Quantidade de medicamentos -----
        colQtdMed.setCellValueFactory(c -> {
            int qtd = (c.getValue().getMedicamentos() != null)
                    ? c.getValue().getMedicamentos().size()
                    : 0;

            return new javafx.beans.property.SimpleStringProperty(qtd + " med.");
        });

        // ----- Resumo dos medicamentos -----
        colResumo.setCellValueFactory(c -> {

            if (c.getValue().getMedicamentos() == null
                    || c.getValue().getMedicamentos().isEmpty()) {
                return new javafx.beans.property.SimpleStringProperty("Nenhum");
            }

            StringBuilder sb = new StringBuilder();

            for (Medicamento m : c.getValue().getMedicamentos()) {
                sb.append(m.getNome())
                        .append(" (")
                        .append(m.horariosFormatados())
                        .append(")\n");
            }

            return new javafx.beans.property.SimpleStringProperty(sb.toString().trim());
        });

        // ----- Observações -----
        colObs.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getObservacao())
        );

        tabelaTerap.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colAcoes.setResizable(false);
    }

    // =========================================================
    // ====================== AÇÕES DA TABELA ===================
    // =========================================================
    private void configurarAcoes() {

        // ----- Coluna com botão excluir -----
        colAcoes.setCellFactory(col -> new TableCell<>() {

            private final Button btnExcluir = new Button("", new FontIcon("fas-trash"));
            private final HBox box = new HBox(10, btnExcluir);

            {
                box.setAlignment(Pos.CENTER);
                btnExcluir.getStyleClass().add("botao-excluir");

                btnExcluir.setOnAction(e -> {
                    Terapeutica t = getTableView().getItems().get(getIndex());
                    excluirTerapeutica(t);
                });
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        // ----- Ação de duplo clique para editar -----
        tabelaTerap.setRowFactory(tv -> {
            TableRow<Terapeutica> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    abrirEditorTerap(row.getItem());
                }
            });

            return row;
        });
    }

    // =========================================================
    // ==================== FUNÇÕES PRINCIPAIS =================
    // =========================================================
    private void carregarTerap() {
        lista = FXCollections.observableArrayList(dao.listarTodas());
        tabelaTerap.setItems(lista);
    }

    private void excluirTerapeutica(Terapeutica t) {

        // ----- Caixa de confirmação -----
        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar exclusão");
        confirm.setHeaderText("Excluir terapêutica \"" + t.getDescricao() + "\"?");
        confirm.setContentText("Esta ação não poderá ser desfeita.");

        // ===========================
        // APLICAR CSS AO ALERT
        // ===========================
        DialogPane dialogPane = confirm.getDialogPane();
        dialogPane.getStylesheets().add(
                getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css").toExternalForm()
        );
        dialogPane.getStyleClass().add("dialog-pane"); // classe do CSS
        // ===========================

        confirm.showAndWait().ifPresent(result -> {

            if (result == ButtonType.OK) {

                dao.excluir(t.getId());
                carregarTerap();

                // ----- Notificação visual -----
                Notifications notification = Notifications.create()
                        .title("Terapêutica removida")
                        .text("A terapêutica foi excluída com sucesso!")
                        .hideAfter(Duration.seconds(3))
                        .position(Pos.BOTTOM_RIGHT);

                notification.show();

                // ================================
                // Aplicar CSS no popup da notificação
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

    private void abrirEditorTerap(Terapeutica terap) {

        try {

            // ----- Carrega tela de edição -----
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditTerapeutica.fxml"
            ));

            Parent root = loader.load();

            EditTerapeuticaController controller = loader.getController();
            controller.setTerapeutica(terap);

            // ----- Cena configurada com CSS -----
            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                            .toExternalForm()
            );

            Stage stage = new Stage();

            // ===== ÍCONE DA JANELA =====
            stage.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            stage.setTitle("Editar Terapêutica - " + terap.getDescricao());
            stage.initOwner(tabelaTerap.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.setMinWidth(600);
            stage.showAndWait();

            carregarTerap();

        } catch (IOException e) {

            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor: " + e.getMessage()).showAndWait();

            e.printStackTrace();
        }
    }
}