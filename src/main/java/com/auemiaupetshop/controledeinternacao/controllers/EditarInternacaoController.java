package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class EditarInternacaoController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private ComboBox<String> comboPet;
    @FXML private ComboBox<String> comboTerapeutica;
    @FXML private TextField txtBaia;
    @FXML private TextField txtPeso;
    @FXML private TextField txtMotivo;
    @FXML private TextArea txtObservacao;
    @FXML private VBox medsDisplay;
    @FXML private DatePicker dataEntrada;
    @FXML private Button btnSalvar;
    @FXML private Button btnCancelar;
    @FXML private Button btnExcluir;
    @FXML private Label lblStatus;

    // =========================================================
    // ======================== ATRIBUTOS ======================
    // =========================================================

    private final InternacaoDAO internacaoDAO = new InternacaoDAO();
    private final PetDAO petDAO = new PetDAO();
    private final TerapeuticaDAO terapeuticaDAO = new TerapeuticaDAO();

    private Internacao internacao;

    private Map<String, Terapeutica> terapeuticaMap;
    private Map<Integer, Pet> petsPorId; // busca direta por ID

    // =========================================================
    // ====================== INITIALIZE ========================
    // =========================================================

    @FXML
    private void initialize() {

        // carregar pets
        List<Pet> pets = petDAO.listarTodos();
        petsPorId = pets.stream().collect(Collectors.toMap(Pet::getId, p -> p));

        // carregar terapeuticas
        List<Terapeutica> tlist = terapeuticaDAO.listarTodas();
        terapeuticaMap = tlist.stream().collect(Collectors.toMap(Terapeutica::getDescricao, t -> t));

        comboTerapeutica.setItems(FXCollections.observableArrayList(terapeuticaMap.keySet()));

        comboTerapeutica.setOnAction(e -> montarMedicacoes());
        txtPeso.textProperty().addListener((obs, oldVal, newVal) -> montarMedicacoes());

        btnSalvar.setOnAction(e -> salvar());
        btnCancelar.setOnAction(e -> fechar());
        btnExcluir.setOnAction(e -> excluir());
    }

    // =========================================================
    // ================= CARREGAR INTERNAÇÃO ===================
    // =========================================================

    public void setInternacao(Internacao i) {
        this.internacao = i;
        preencherCampos();
    }

    private void preencherCampos() {

        if (internacao == null) return;

        // montagem da exibição do pet
        String exibicaoPet = internacao.getPetNome() + " — (" + internacao.getTutorNome() + ")";
        comboPet.getItems().add(exibicaoPet);
        comboPet.getSelectionModel().select(exibicaoPet);

        // bloqueia alteração do pet
        comboPet.setDisable(true);
        comboPet.setStyle("-fx-opacity: 0.8; -fx-background-color: #EEE;");

        // selecionar terapêutica se existir
        if (internacao.getTerapeuticaId() != null) {
            String desc = terapeuticaDAO.buscarNomePorId(internacao.getTerapeuticaId());
            comboTerapeutica.getSelectionModel().select(desc);
        }

        txtBaia.setText(internacao.getBaia() == null ? "" : String.valueOf(internacao.getBaia()));
        txtPeso.setText(internacao.getPeso() == null ? "" : String.valueOf(internacao.getPeso()));
        txtMotivo.setText(internacao.getMotivo());
        txtObservacao.setText(internacao.getObservacao());
        dataEntrada.setValue(internacao.getDataEntrada() == null ? LocalDate.now() : internacao.getDataEntrada());

        montarMedicacoes();
    }

    // =========================================================
    // ===================== MEDICAÇÕES =========================
    // =========================================================

    private void montarMedicacoes() {

        medsDisplay.getChildren().clear();

        String desc = comboTerapeutica.getValue();
        if (desc == null || desc.isBlank()) return;

        Terapeutica t = terapeuticaMap.get(desc);
        if (t == null || t.getMedicamentos() == null) return;

        Double peso = null;

        try {
            if (!txtPeso.getText().isBlank()) {
                peso = Double.parseDouble(txtPeso.getText().replace(",", "."));
            }
        } catch (Exception ignored) {}

        for (Medicamento m : t.getMedicamentos()) {

            double doseTotal = peso != null ? peso * m.getDosagemMlPorKg() : -1;

            HBox linha = new HBox(10);
            linha.setPadding(new Insets(6));
            linha.setStyle("-fx-border-color: #DDD; -fx-border-width: 0 0 1 0;");

            Label nome = new Label(m.getNome());
            nome.setMinWidth(140);
            nome.setStyle("-fx-font-weight: bold;");

            Label modo = new Label(m.getModo() != null ? m.getModo().name() : "-");
            modo.setMinWidth(70);

            Label porKg = new Label(String.format("%.2f ml/kg", m.getDosagemMlPorKg()));
            porKg.setMinWidth(80);

            Label total = new Label(
                    doseTotal >= 0 ? "Dose: %.2f ml".formatted(doseTotal) : "Dose: —"
            );
            total.setMinWidth(110);

            if (doseTotal >= 0)
                total.setStyle("-fx-font-weight: bold; -fx-text-fill: #D18BFF;");

            Label horarios = new Label(m.horariosFormatados());

            linha.getChildren().addAll(nome, modo, porKg, total, horarios);
            medsDisplay.getChildren().add(linha);
        }
    }

    // =========================================================
    // ======================== SALVAR ==========================
    // =========================================================

    private void salvar() {

        Pet pet = petsPorId.get(internacao.getPetId());
        if (pet == null) {
            lblStatus.setText("❌ Pet não encontrado.");
            return;
        }

        internacao.setPetId(pet.getId());
        internacao.setPetNome(pet.getNome());
        internacao.setTutorNome(pet.getTutorNome());

        internacao.setMotivo(txtMotivo.getText());
        internacao.setObservacao(txtObservacao.getText());
        internacao.setDataEntrada(dataEntrada.getValue());

        try {
            internacao.setBaia(txtBaia.getText().isBlank() ? null : Integer.parseInt(txtBaia.getText()));
        } catch (NumberFormatException e) {
            lblStatus.setText("⚠️ Baia inválida.");
            return;
        }

        try {
            internacao.setPeso(txtPeso.getText().isBlank() ? null :
                    Double.parseDouble(txtPeso.getText().replace(",", ".")));
        } catch (NumberFormatException e) {
            lblStatus.setText("⚠️ Peso inválido.");
            return;
        }

        String desc = comboTerapeutica.getValue();
        if (desc != null && !desc.isBlank()) {
            Terapeutica t = terapeuticaMap.get(desc);
            internacao.setTerapeuticaId(t != null ? t.getId() : null);
        } else {
            internacao.setTerapeuticaId(null);
        }

        internacaoDAO.atualizar(internacao);
        lblStatus.setText("✅ Internação atualizada com sucesso!");

        fechar();
    }

    // =========================================================
    // ======================== EXCLUIR =========================
    // =========================================================

    private void excluir() {

        Alert a = new Alert(Alert.AlertType.CONFIRMATION,
                "Deseja realmente excluir esta internação?",
                ButtonType.YES, ButtonType.CANCEL);

        a.showAndWait().ifPresent(bt -> {
            if (bt == ButtonType.YES) {
                internacaoDAO.excluir(internacao.getId());
                fechar();
            }
        });
    }

    // =========================================================
    // ======================== FECHAR ==========================
    // =========================================================

    private void fechar() {
        Stage s = (Stage) btnCancelar.getScene().getWindow();
        s.close();
    }
}