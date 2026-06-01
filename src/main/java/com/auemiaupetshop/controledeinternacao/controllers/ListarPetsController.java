package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.models.Pet;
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
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.geometry.Pos;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;
import org.kordamp.ikonli.javafx.FontIcon;
import javafx.util.Duration;
import java.io.IOException;
import java.time.LocalDate;

public class ListarPetsController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private TextField txtPesquisa;
    @FXML private TableView<Pet> tabelaPets;
    @FXML private TableColumn<Pet, Integer> colId;
    @FXML private TableColumn<Pet, String> colNome;
    @FXML private TableColumn<Pet, String> colEspecie;
    @FXML private TableColumn<Pet, String> colRaca;
    @FXML private TableColumn<Pet, LocalDate> colDataNascimento;
    @FXML private TableColumn<Pet, Integer> colIdade;
    @FXML private TableColumn<Pet, Double> colPeso;
    @FXML private TableColumn<Pet, String> colTutor;
    @FXML private TableColumn<Pet, Void> colAcoes;

    // =========================================================
    // ======================= ATRIBUTOS =======================
    // =========================================================

    private final PetDAO petDAO = new PetDAO();
    private ObservableList<Pet> listaOriginal;

    // =========================================================
    // ======================== INICIALIZA ======================
    // =========================================================

    @FXML
    public void initialize() {
        configurarColunas();     // define como cada coluna recebe os dados
        configurarAcoes();       // adiciona botões e ações por linha
        carregarPets();          // busca pets no banco
        configurarPesquisa();    // ativa filtro automático no campo de busca
    }

    // =========================================================
    // ===================== CONFIGURAÇÕES ======================
    // =========================================================

    private void configurarColunas() {

        // vincula propriedades do modelo às colunas da tabela
        colId.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());
        colNome.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getNome()));
        colEspecie.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getEspecie()));
        colRaca.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getRaca()));
        colDataNascimento.setCellValueFactory(c -> new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDataNascimento()));
        colIdade.setCellValueFactory(c -> new javafx.beans.property.SimpleIntegerProperty(c.getValue().getIdade()).asObject());
        colPeso.setCellValueFactory(c -> new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPeso()).asObject());
        colTutor.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTutorNome()));

        // ajuste visual da tabela
        tabelaPets.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        colAcoes.setResizable(false);
    }

    private void configurarAcoes() {

        // cria célula personalizada contendo o botão de exclusão
        colAcoes.setCellFactory(col -> new TableCell<>() {

            private final Button btnExcluir = new Button("", new FontIcon("fas-trash"));
            private final HBox box = new HBox(10, btnExcluir);

            {
                box.setAlignment(Pos.CENTER);
                btnExcluir.getStyleClass().add("botao-excluir");

                // ação do botão excluir
                btnExcluir.setOnAction(e -> excluirPet(getTableView().getItems().get(getIndex())));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : box);
            }
        });

        // duplo clique na linha abre o editor de pet
        tabelaPets.setRowFactory(tv -> {
            TableRow<Pet> row = new TableRow<>();
            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    abrirEditorPet(row.getItem());
                }
            });
            return row;
        });
    }

    private void configurarPesquisa() {

        // monitora cada digitação no campo de texto
        txtPesquisa.textProperty().addListener((obs, oldVal, newVal) -> filtrarPets(newVal));
    }

    // =========================================================
    // ========================== AÇÕES =========================
    // =========================================================

    private void carregarPets() {

        // carrega toda a lista do banco
        listaOriginal = FXCollections.observableArrayList(petDAO.listarTodos());
        tabelaPets.setItems(listaOriginal);
    }

    private void filtrarPets(String filtro) {

        // sem filtro, retorna lista completa
        if (filtro == null || filtro.isBlank()) {
            tabelaPets.setItems(listaOriginal);
            return;
        }

        // converte para minúsculo para busca mais flexível
        String termo = filtro.toLowerCase();

        // cria lista filtrada
        ObservableList<Pet> filtrada = listaOriginal.filtered(p ->
                p.getNome().toLowerCase().contains(termo) ||
                        p.getEspecie().toLowerCase().contains(termo) ||
                        (p.getRaca() != null && p.getRaca().toLowerCase().contains(termo)) ||
                        (p.getTutorNome() != null && p.getTutorNome().toLowerCase().contains(termo))
        );

        tabelaPets.setItems(filtrada);
    }

    private void excluirPet(Pet pet) {

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar exclusão");
        confirm.setHeaderText("Excluir pet " + pet.getNome() + "?");
        confirm.setContentText("Esta ação não poderá ser desfeita.");

        // ===========================
        // APLICAR CSS AO ALERT
        // ===========================
        DialogPane dialogPane = confirm.getDialogPane();
        dialogPane.getStylesheets().add(
                getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css").toExternalForm()
        );
        dialogPane.getStyleClass().add("dialog-pane"); // aplica classe do css
        // ===========================

        confirm.showAndWait().ifPresent(result -> {

            if (result == ButtonType.OK) {

                petDAO.excluir(pet.getId());
                carregarPets();

                Notifications notification = Notifications.create()
                        .title("Pet removido")
                        .text("O pet foi excluído com sucesso!")
                        .hideAfter(Duration.seconds(3))
                        .position(Pos.BOTTOM_RIGHT);

                // Mostra a notificação (sem ícone, sem confirmar)
                notification.show();

                // Aplica CSS personalizado
                Platform.runLater(() -> {
                    // Recupera todas as janelas e aplica no popup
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

    private void abrirEditorPet(Pet pet) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditPet.fxml"));
            Parent root = loader.load();

            // envia o pet para edição
            EditPetController controller = loader.getController();
            controller.setPet(pet);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                            .toExternalForm()
            );

            Stage stage = new Stage();

            // ícone personalizado
            stage.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            stage.setTitle("Editar Pet - " + pet.getNome());
            stage.initOwner(tabelaPets.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setScene(scene);
            stage.setMinWidth(600);

            // janela modal aguarda o fechamento
            stage.showAndWait();

            // recarrega tabela após edição
            carregarPets();

        } catch (IOException e) {

            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor: " + e.getMessage()).showAndWait();
        }
    }
}