package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.text.Normalizer;
import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

public class CadastrarInternacaoController {

    // ============================================================
    // ================ COMPONENTES DA INTERFACE ==================
    // ============================================================
    @FXML private ComboBox<String> comboPet;
    @FXML private ComboBox<String> comboTerapeutica;
    @FXML private TextField txtBaia;
    @FXML private TextField txtPeso;
    @FXML private TextField txtMotivo;
    @FXML private TextArea txtObservacao;
    @FXML private DatePicker dataEntrada;
    @FXML private Button btnSalvar;
    @FXML private Label lblStatus;
    @FXML private VBox medsDisplay;

    // ============================================================
    // =========================== DAO ============================
    // ============================================================
    private final PetDAO petDAO = new PetDAO();
    private final TerapeuticaDAO terapeuticaDAO = new TerapeuticaDAO();
    private final InternacaoDAO internacaoDAO = new InternacaoDAO();

    // ============================================================
    // ========================= CACHE ============================
    // ============================================================
    private List<Pet> petsCache = new ArrayList<>();
    private Map<String, Terapeutica> terapeuticaMap = new HashMap<>();

    // ============================================================
    // ========================= INICIALIZE ========================
    // ============================================================
    @FXML
    public void initialize() {

        // -------- CARREGAR PETS FORMATADOS (NOME + TUTOR) --------
        petsCache = petDAO.listarTodos();

        ObservableList<String> petsFormatados = FXCollections.observableArrayList(
                petsCache.stream()
                        .map(p -> p.getNome() + " — (" + p.getTutorNome() + ")")
                        .toList()
        );

        comboPet.setItems(petsFormatados);
        enableAutoComplete(comboPet);
        comboPet.setOnAction(e -> preencherPeso());

        // -------- CARREGAR TERAPÊUTICAS --------
        List<Terapeutica> terapeuticas = terapeuticaDAO.listarTodas();

        terapeuticaMap = terapeuticas.stream()
                .collect(Collectors.toMap(Terapeutica::getDescricao, t -> t));

        comboTerapeutica.setItems(FXCollections.observableArrayList(terapeuticaMap.keySet()));
        enableAutoComplete(comboTerapeutica);
        comboTerapeutica.setOnAction(e -> montarMedicacoes());

        // Recalcula doses ao alterar peso
        txtPeso.textProperty().addListener((obs, o, n) -> montarMedicacoes());

        // Preenche data atual por padrão
        if (dataEntrada.getValue() == null)
            dataEntrada.setValue(LocalDate.now());
    }

    // ============================================================
    // =================== PREENCHER PESO DO PET ==================
    // ============================================================
    private void preencherPeso() {
        String item = comboPet.getValue();
        if (item == null || item.isBlank()) return;

        Pet pet = petsCache.stream()
                .filter(p -> (p.getNome() + " — (" + p.getTutorNome() + ")").equalsIgnoreCase(item))
                .findFirst()
                .orElse(null);

        if (pet != null)
            txtPeso.setText(String.valueOf(pet.getPeso()));
    }

    // ============================================================
    // ======================== AUTOCOMPLETE =======================
    // ============================================================
    private void enableAutoComplete(ComboBox<String> combo) {

        combo.setEditable(true);
        ObservableList<String> itensOriginais = FXCollections.observableArrayList(combo.getItems());

        combo.getEditor().textProperty().addListener((obs, old, novo) -> {

            if (combo.getSelectionModel().getSelectedItem() != null &&
                    combo.getSelectionModel().getSelectedItem().equals(novo))
                return;

            Platform.runLater(() -> {

                String termo = normalizar(novo);

                List<String> filtrados = itensOriginais.stream()
                        .filter(item -> normalizar(item).contains(termo))
                        .toList();

                String textoDigitado = combo.getEditor().getText();
                int caret = combo.getEditor().getCaretPosition();

                combo.setItems(FXCollections.observableArrayList(filtrados));

                combo.getEditor().setText(textoDigitado);
                combo.getEditor().positionCaret(Math.min(caret, textoDigitado.length()));

                if (!filtrados.isEmpty() && !termo.isBlank())
                    combo.show();
                else
                    combo.hide();
            });
        });

        combo.setOnMouseClicked(e -> {
            if (combo.getEditor().getText().isBlank()) {
                combo.setItems(itensOriginais);
                combo.show();
            }
        });
    }

    // Remove acentos para pesquisa
    private String normalizar(String s) {
        if (s == null) return "";
        s = Normalizer.normalize(s, Normalizer.Form.NFD);
        return s.replaceAll("[\\p{InCombiningDiacriticalMarks}]", "").toLowerCase();
    }

    // ============================================================
    // ================== MOSTRAR MEDICAÇÕES ======================
    // ============================================================
    private void montarMedicacoes() {
        medsDisplay.getChildren().clear();

        String desc = comboTerapeutica.getValue();
        if (desc == null || desc.isBlank()) return;

        Terapeutica t = terapeuticaMap.get(desc);
        if (t == null || t.getMedicamentos() == null) return;

        Double peso = null;
        try {
            if (!txtPeso.getText().isBlank())
                peso = Double.parseDouble(txtPeso.getText().replace(",", "."));
        } catch (Exception ignored) { }

        for (Medicamento m : t.getMedicamentos()) {

            String doseCalc;

            if (peso != null) {
                double dose = peso * m.getDosagemMlPorKg();
                doseCalc = String.format("%.2f ml", dose);
            } else {
                doseCalc = "— (Inf. Peso)";
            }

            HBox linha = new HBox(8);
            linha.setPadding(new Insets(6));
            linha.setStyle("-fx-border-color: #ddd; -fx-border-width: 0 0 1 0;");

            Label nome = new Label(m.getNome());
            nome.setMinWidth(150);
            nome.setStyle("-fx-font-weight: bold;");

            Label modo = new Label(m.getModo() != null ? m.getModo().name() : "-");
            modo.setMinWidth(80);

            Label doseKg = new Label(String.format("%.2f ml/kg", m.getDosagemMlPorKg()));
            doseKg.setMinWidth(80);

            Label doseLabel = new Label("Dose: " + doseCalc);
            doseLabel.setMinWidth(120);
            if (peso != null)
                doseLabel.setStyle("-fx-text-fill: #D18BFF; -fx-font-weight: bold;");

            Label horarios = new Label(m.horariosFormatados());

            linha.getChildren().addAll(nome, modo, doseKg, doseLabel, horarios);
            medsDisplay.getChildren().add(linha);
        }
    }

    // ============================================================
    // ========================== SALVAR ===========================
    // ============================================================
    @FXML
    private void salvarInternacao() {

        String itemSelecionado = comboPet.getValue();
        if (itemSelecionado == null || itemSelecionado.isBlank()) {
            exibirStatus("⚠️ Selecione o pet!", "red");
            return;
        }

        // Busca o pet formatado (nome + tutor)
        Pet pet = petsCache.stream()
                .filter(p -> (p.getNome() + " — (" + p.getTutorNome() + ")")
                        .equalsIgnoreCase(itemSelecionado))
                .findFirst()
                .orElse(null);

        if (pet == null) {
            exibirStatus("⚠️ Pet não encontrado!", "red");
            return;
        }

        // Verifica internação ativa
        boolean jaInternado = internacaoDAO.existeInternacaoAtiva(pet.getId());
        if (jaInternado) {
            exibirStatus("⚠️ Este pet já possui uma internação ativa!", "red");
            return;
        }

        // Motivo obrigatório
        String motivo = txtMotivo.getText();
        if (motivo == null || motivo.isBlank()) {
            exibirStatus("⚠️ Informe o motivo!", "red");
            return;
        }

        // Baia
        Integer baia = null;
        try { if (!txtBaia.getText().isBlank()) baia = Integer.parseInt(txtBaia.getText()); }
        catch (Exception ex) { exibirStatus("⚠️ Baia inválida!", "red"); return; }

        // Peso
        Double peso = null;
        try { if (!txtPeso.getText().isBlank()) peso = Double.parseDouble(txtPeso.getText()); }
        catch (Exception ex) { exibirStatus("⚠️ Peso inválido!", "red"); return; }

        // Terapêutica vinculada
        Integer terapeuticaId = null;
        if (comboTerapeutica.getValue() != null) {
            Terapeutica t = terapeuticaMap.get(comboTerapeutica.getValue());
            if (t != null) terapeuticaId = t.getId();
        }

        // Criar objeto
        Internacao internacao = new Internacao(
                0,
                pet.getId(),
                pet.getNome(),
                pet.getTutorNome(),
                dataEntrada.getValue(),
                null,
                motivo,
                txtObservacao.getText(),
                true,
                baia,
                peso,
                terapeuticaId
        );

        internacaoDAO.inserir(internacao);

        exibirStatus("✅ Internação cadastrada!", "green");
        limparCampos();
    }

    // ============================================================
    // ======================== UTILITÁRIOS ========================
    // ============================================================
    private void limparCampos() {
        comboPet.getSelectionModel().clearSelection();
        comboTerapeutica.getSelectionModel().clearSelection();
        txtBaia.clear();
        txtPeso.clear();
        txtMotivo.clear();
        txtObservacao.clear();
        medsDisplay.getChildren().clear();
        dataEntrada.setValue(LocalDate.now());
    }

    private void exibirStatus(String mensagem, String cor) {
        lblStatus.setText(mensagem);
        lblStatus.setStyle("-fx-text-fill: " + cor);
    }
}