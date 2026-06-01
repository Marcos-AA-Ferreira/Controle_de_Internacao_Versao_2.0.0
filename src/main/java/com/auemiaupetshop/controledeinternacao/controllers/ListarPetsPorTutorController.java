package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.collections.transformation.SortedList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.AnchorPane;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;

public class ListarPetsPorTutorController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================
    @FXML private AnchorPane rootPane;
    @FXML private ComboBox<String> comboTutor;
    @FXML private TableView<Pet> tabelaPets;
    @FXML private TableColumn<Pet, Integer> colId;
    @FXML private TableColumn<Pet, String> colNome;
    @FXML private TableColumn<Pet, String> colEspecie;
    @FXML private TableColumn<Pet, String> colRaca;
    @FXML private TableColumn<Pet, LocalDate> colDataNascimento;
    @FXML private TableColumn<Pet, Integer> colIdade;
    @FXML private TableColumn<Pet, Double> colPeso;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================
    private final PetDAO petDAO = new PetDAO();        // Acesso aos dados dos pets
    private final TutorDAO tutorDAO = new TutorDAO();  // Acesso aos dados dos tutores

    private ObservableList<String> tutoresOriginais;   // Lista completa de nomes
    private FilteredList<String> tutoresFiltrados;     // Lista filtrada dinamicamente
    private boolean atualizandoEditor = false;         // Previne loop ao ajustar editor

    // =========================================================
    // ==================== INICIALIZAÇÃO ======================
    // =========================================================
    @FXML
    public void initialize() {
        configurarTabela();        // Monta colunas e vinculação
        carregarTutores();         // Monta listas iniciais dos tutores
        configurarComboTutor();    // Configura filtragem dinâmica
        prepararInterface();       // Ajusta foco inicial
    }

    // =========================================================
    // ======================= CONFIGURAÇÕES ====================
    // =========================================================
    private void configurarTabela() {

        colId.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getId()).asObject());

        colNome.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getNome()));

        colEspecie.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getEspecie()));

        colRaca.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getRaca()));

        colDataNascimento.setCellValueFactory(c ->
                new javafx.beans.property.SimpleObjectProperty<>(c.getValue().getDataNascimento()));

        colIdade.setCellValueFactory(c ->
                new javafx.beans.property.SimpleIntegerProperty(c.getValue().getIdade()).asObject());

        colPeso.setCellValueFactory(c ->
                new javafx.beans.property.SimpleDoubleProperty(c.getValue().getPeso()).asObject());

        tabelaPets.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    private void carregarTutores() {

        if (tutoresOriginais == null) {
            tutoresOriginais = FXCollections.observableArrayList();
        } else {
            tutoresOriginais.clear();
        }

        // Monta lista de nomes disponíveis
        for (Tutor t : tutorDAO.listarTodos()) {
            tutoresOriginais.add(t.getNome());
        }

        // Inicializa filtered list na primeira execução
        if (tutoresFiltrados == null) {
            tutoresFiltrados = new FilteredList<>(tutoresOriginais, s -> true);
            SortedList<String> ordenada = new SortedList<>(tutoresFiltrados);
            comboTutor.setItems(ordenada);
        }
    }

    private String normalizar(String s) {

        if (s == null) return "";

        s = java.text.Normalizer.normalize(s, java.text.Normalizer.Form.NFD);

        return s.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "")
                .toLowerCase();
    }

    private void configurarComboTutor() {

        comboTutor.setEditable(true);
        TextField editor = comboTutor.getEditor();

        if (tutoresOriginais == null) {
            tutoresOriginais = FXCollections.observableArrayList();
        }

        if (tutoresFiltrados == null) {
            tutoresFiltrados = new FilteredList<>(tutoresOriginais, s -> true);
            comboTutor.setItems(new SortedList<>(tutoresFiltrados));
        }

        // ----- Filtro dinâmico enquanto digita -----
        editor.textProperty().addListener((obs, oldTxt, newTxt) -> {

            if (atualizandoEditor) return;

            String termo = normalizar(newTxt);

            tutoresFiltrados.setPredicate(item -> {

                if (termo.isBlank()) return true;

                return normalizar(item).contains(termo);
            });

            Platform.runLater(() -> {
                if (!comboTutor.isShowing()) comboTutor.show();
            });
        });

        // ----- Ação ao selecionar tutor -----
        comboTutor.valueProperty().addListener((obs, oldVal, newVal) -> {

            if (newVal == null || newVal.isBlank()) {
                tabelaPets.getItems().clear();
                return;
            }

            atualizandoEditor = true;
            try {
                editor.setText(newVal);
            } finally {
                atualizandoEditor = false;
            }

            int tutorId = tutorDAO.obterIdPorNome(newVal);

            if (tutorId > 0) {
                atualizarTabela(tutorId);
            } else {
                tabelaPets.getItems().clear();
            }
        });

        // Exibe lista ao clicar no combo
        comboTutor.setOnMouseClicked(e -> {
            Platform.runLater(() -> {
                if (!comboTutor.isShowing()) comboTutor.show();
                editor.requestFocus();
            });
        });

        editor.focusedProperty().addListener((obs, w, focused) -> {
            if (focused) Platform.runLater(comboTutor::show);
        });
    }

    private void prepararInterface() {

        Platform.runLater(() -> {
            if (rootPane != null) rootPane.requestFocus();
        });
    }

    // =========================================================
    // =========================== AÇÕES ========================
    // =========================================================
    private void atualizarTabela(int tutorId) {

        ObservableList<Pet> lista =
                FXCollections.observableArrayList(petDAO.listarPorTutor(tutorId));

        tabelaPets.setItems(lista);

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

    private void abrirEditorPet(Pet pet) {

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditPet.fxml"));

            Parent root = loader.load();

            var controller = loader.getController();

            ((com.auemiaupetshop.controledeinternacao.controllers.EditPetController) controller)
                    .setPet(pet);

            Stage stage = new Stage();

            // ===== ÍCONE DA JANELA =====
            stage.getIcons().add(new Image(
                    getClass().getResourceAsStream(
                            "/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            stage.setTitle("Editar Pet - " + pet.getNome());
            stage.initOwner(tabelaPets.getScene().getWindow());
            stage.initModality(Modality.APPLICATION_MODAL);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/css/estilo.css"
            ).toExternalForm());

            stage.setScene(scene);
            stage.setMinWidth(600);
            stage.showAndWait();

            // Após editor fechar, atualiza combos e tabela
            carregarTutores();

            String tutorSelecionado = comboTutor.getSelectionModel().getSelectedItem();

            if (tutorSelecionado != null && !tutorSelecionado.isEmpty()) {

                int tutorId = tutorDAO.obterIdPorNome(tutorSelecionado);
                atualizarTabela(tutorId);

            } else {
                tabelaPets.getItems().clear();
            }

        } catch (IOException e) {

            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor: " + e.getMessage()).showAndWait();
        }
    }
}