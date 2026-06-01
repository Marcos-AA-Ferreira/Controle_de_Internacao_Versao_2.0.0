package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Modality;
import javafx.stage.Stage;
import org.kordamp.ikonli.javafx.FontIcon;

import java.io.IOException;
import java.util.ArrayList;

public class EditTerapeuticaController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private TextField txtDescricao;
    @FXML private TextArea txtObservacao;
    @FXML private ListView<Medicamento> listMeds;
    @FXML private Button btnAddMed;
    @FXML private Button btnSalvar;
    @FXML private Button btnCancelar;
    @FXML private Label lblStatus;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================

    private final TerapeuticaDAO dao = new TerapeuticaDAO();
    private Terapeutica terapeutica;
    private final ObservableList<Medicamento> meds = FXCollections.observableArrayList();

    // =========================================================
    // ================ CONFIGURAÇÃO INICIAL ====================
    // =========================================================

    public void setTerapeutica(Terapeutica t) {
        this.terapeutica = t;
        carregarDados();
    }

    @FXML
    public void initialize() {

        // vincula lista ao ListView
        listMeds.setItems(meds);

        // monta células customizadas dos medicamentos
        listMeds.setCellFactory(lv -> new ListCell<>() {
            @Override
            protected void updateItem(Medicamento item, boolean empty) {
                super.updateItem(item, empty);

                if (empty || item == null) {
                    setGraphic(null);
                    setText(null);
                } else {

                    // texto principal da linha
                    Label lbl = new Label(
                            item.getNome() + " — " +
                                    item.horariosFormatados() + " — " +
                                    item.getDosagemMlPorKg() + " ml/kg (" +
                                    (item.getModo() != null ? item.getModo().name() : "") + ")"
                    );

                    HBox.setHgrow(lbl, Priority.ALWAYS);

                    // botão editar
                    Button btnEdit = new Button("", new FontIcon("fas-edit"));
                    btnEdit.getStyleClass().add("botao-adicionar");
                    btnEdit.setOnAction(e -> editarMedicamento(item, getIndex()));

                    // botão remover
                    Button btnRemove = new Button("", new FontIcon("fas-trash"));
                    btnRemove.getStyleClass().add("botao-excluir");
                    btnRemove.setOnAction(e -> meds.remove(item));

                    Region spacer = new Region();
                    HBox.setHgrow(spacer, Priority.ALWAYS);

                    HBox box = new HBox(8, lbl, spacer, btnEdit, btnRemove);
                    setGraphic(box);
                }
            }
        });

        btnAddMed.setOnAction(e -> adicionarMedicamento());
        btnSalvar.setOnAction(e -> salvar());
        btnCancelar.setOnAction(e -> cancelar());
    }

    // =========================================================
    // ========================== AÇÕES =========================
    // =========================================================

    private void carregarDados() {

        // carrega informações existentes da terapêutica
        if (terapeutica == null) return;

        txtDescricao.setText(terapeutica.getDescricao());
        txtObservacao.setText(terapeutica.getObservacao());

        meds.setAll(
                terapeutica.getMedicamentos() != null
                        ? terapeutica.getMedicamentos()
                        : new ArrayList<>()
        );
    }

    private void adicionarMedicamento() {
        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditMedicamento.fxml"));

            Parent root = loader.load();

            EditMedicamentoController ctr = loader.getController();
            ctr.setMedicamento(null); // novo medicamento

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                            .toExternalForm()
            );

            Stage st = new Stage();

            // ===== ÍCONE DA JANELA =====
            st.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            st.setMaxHeight(400);
            st.setMaxWidth(600);
            st.setTitle("Adicionar Medicamento");
            st.initOwner(btnAddMed.getScene().getWindow());
            st.initModality(Modality.APPLICATION_MODAL);
            st.setScene(scene);
            st.showAndWait();

            // adiciona medicamento se salvo
            if (ctr.isSaved()) meds.add(ctr.getMedicamento());

        } catch (IOException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor de medicamento: " + ex.getMessage()
            ).showAndWait();
        }
    }

    private void editarMedicamento(Medicamento m, int index) {

        if (m == null) return;

        try {

            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditMedicamento.fxml"));

            Parent root = loader.load();

            EditMedicamentoController ctr = loader.getController();

            // cria cópia para edição segura
            Medicamento copia = new Medicamento(
                    m.getNome(),
                    m.getFrequencia(),
                    m.getHorarioInicial(),
                    m.getModo(),
                    m.getDosagemMlPorKg()
            );

            ctr.setMedicamento(copia);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(
                    getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css")
                            .toExternalForm()
            );

            Stage st = new Stage();

            // ===== ÍCONE DA JANELA =====
            st.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            st.setMaxHeight(400);
            st.setMaxWidth(600);
            st.setTitle("Editar Medicamento");
            st.initOwner(listMeds.getScene().getWindow());
            st.initModality(Modality.APPLICATION_MODAL);
            st.setScene(scene);
            st.showAndWait();

            // substitui medicamento na lista
            if (ctr.isSaved()) meds.set(index, ctr.getMedicamento());

        } catch (IOException ex) {
            ex.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor de medicamento: " + ex.getMessage()
            ).showAndWait();
        }
    }

    private void salvar() {

        if (terapeutica == null) return;

        String desc = txtDescricao.getText();

        if (desc == null || desc.isBlank()) {
            lblStatus.setText("⚠️ Informe a identificação da terapêutica");
            return;
        }

        // grava alterações
        terapeutica.setDescricao(desc);
        terapeutica.setObservacao(txtObservacao.getText());
        terapeutica.setMedicamentos(new ArrayList<>(meds));

        dao.atualizar(terapeutica);

        lblStatus.setText("✅ Terapêutica atualizada!");

        // fecha janela
        Stage stage = (Stage) btnSalvar.getScene().getWindow();
        stage.close();
    }

    private void cancelar() {

        Stage stage = (Stage) btnCancelar.getScene().getWindow();
        stage.close();
    }
}