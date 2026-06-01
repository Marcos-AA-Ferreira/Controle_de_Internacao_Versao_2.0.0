package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import org.kordamp.ikonli.javafx.FontIcon;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class CadastrarTerapeuticaController {

    // =========================================================
    // =============== COMPONENTES DA INTERFACE ===============
    // =========================================================
    @FXML private TextField txtIdentificacao;
    @FXML private VBox medsContainer;
    @FXML private Button btnAddMed;
    @FXML private TextArea txtObservacao;
    @FXML private Button btnSalvar;
    @FXML private Label lblStatus;

    // =========================================================
    // ======================== DAO ============================
    // =========================================================
    private final TerapeuticaDAO terapeuticaDAO = new TerapeuticaDAO();

    // =========================================================
    // =================== INICIALIZAÇÃO =======================
    // =========================================================
    @FXML
    public void initialize() {
        // inicia com um bloco vazio de medicamento
        adicionarBlocoMedicamento(null);
    }

    // =========================================================
    // ===================== AÇÃO: ADICIONAR ====================
    // =========================================================
    @FXML
    private void onAddMed() {
        adicionarBlocoMedicamento(null);
    }

    // =========================================================
    // ====================== AÇÃO: SALVAR ======================
    // =========================================================
    @FXML
    private void onSalvar() {

        // identificação
        String descricao = txtIdentificacao.getText();
        if (descricao == null || descricao.isBlank()) {
            lblStatus.setText("⚠️ Informe a identificação/nome da terapêutica");
            lblStatus.setStyle("-fx-text-fill: red;");
            return;
        }

        // coleta de medicamentos da tela
        List<Medicamento> meds = new ArrayList<>();
        for (Node node : medsContainer.getChildren()) {
            if (!(node instanceof HBox)) continue;

            try {
                Medicamento m = extrairMedicamentoDoBloco((HBox) node);
                if (m != null) meds.add(m);

            } catch (Exception e) {
                lblStatus.setText("⚠️ Erro em algum medicamento: " + e.getMessage());
                lblStatus.setStyle("-fx-text-fill: red;");
                System.err.println("Erro: " + e.getMessage());
                return;
            }
        }

        // monta objeto principal
        Terapeutica t = new Terapeutica(0, descricao, meds, txtObservacao.getText());
        terapeuticaDAO.inserir(t);

        lblStatus.setText("✅ Terapêutica salva!");
        lblStatus.setStyle("-fx-text-fill: green;");
        limparCampos();
    }

    // =========================================================
    // ============ EXTRAÇÃO DOS CAMPOS DO BLOCO ===============
    // =========================================================
    private Medicamento extrairMedicamentoDoBloco(HBox bloco) {

        VBox boxLinhas = (VBox) bloco.getChildren().get(0);

        // duas linhas
        HBox linha1 = (HBox) boxLinhas.getChildren().get(0);
        HBox linha2 = (HBox) boxLinhas.getChildren().get(1);

        // -------- Linha 1 --------
        TextField txtNome = (TextField) linha1.getChildren().get(1);
        ComboBox<String> cbModo = (ComboBox<String>) linha1.getChildren().get(3);
        TextField txtDosagem = (TextField) linha1.getChildren().get(5);

        // -------- Linha 2 --------
        ComboBox<String> cbFreq = (ComboBox<String>) linha2.getChildren().get(1);
        TextField txtHorario = (TextField) linha2.getChildren().get(3);

        // ---------------- VALIDAÇÕES ----------------

        String nome = txtNome.getText();
        if (nome == null || nome.isBlank())
            throw new IllegalArgumentException("Nome da medicação vazio.");

        String modoStr = cbModo.getValue();
        if (modoStr == null)
            throw new IllegalArgumentException("Modo de aplicação não selecionado.");

        // cbModo contém "IM - intramuscular", pegando só "IM"
        Medicamento.Modo modo = Medicamento.Modo.valueOf(modoStr.substring(0, 2));

        String freqStr = cbFreq.getValue();
        if (freqStr == null)
            throw new IllegalArgumentException("Frequência não selecionada.");

        Medicamento.Frequencia freq = Medicamento.Frequencia.valueOf(freqStr);

        String horario = txtHorario.getText();
        if (horario == null || horario.isBlank())
            throw new IllegalArgumentException("Horário inicial vazio.");

        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");
        try {
            LocalTime.parse(horario, fmt);
        } catch (Exception e) {
            throw new IllegalArgumentException("Horário inválido (use HH:mm)");
        }

        String dosStr = txtDosagem.getText();
        if (dosStr == null || dosStr.isBlank())
            throw new IllegalArgumentException("Dosagem vazia.");

        double dos = Double.parseDouble(dosStr);

        // retorna objeto final
        return new Medicamento(nome, freq, horario, modo, dos);
    }

    // =========================================================
    // ==================== LIMPAR CAMPOS =======================
    // =========================================================
    private void limparCampos() {
        txtIdentificacao.clear();
        txtObservacao.clear();
        medsContainer.getChildren().clear();
        adicionarBlocoMedicamento(null);
    }

    // =========================================================
    // ============ CRIAÇÃO DINÂMICA DO BLOCO UI ===============
    // =========================================================
    private void adicionarBlocoMedicamento(Medicamento pre) {

        // bloco principal horizontal
        HBox bloco = new HBox(10);
        bloco.setPadding(new Insets(8));
        bloco.getStyleClass().add("bloco-terapeutica");
        bloco.setAlignment(Pos.CENTER_LEFT);

        // coluna com as duas linhas
        VBox boxLinhas = new VBox(5);

        // -------------------------------------------------------
        // ------------------------ LINHA 1 -----------------------
        // -------------------------------------------------------
        HBox linha1 = new HBox(10);
        linha1.setAlignment(Pos.CENTER_LEFT);

        Label lblNome = new Label("Medicação:");
        lblNome.setMinWidth(60);

        TextField txtNome = new TextField();
        txtNome.setPromptText("Nome da Medicação");
        txtNome.setPrefWidth(160);
        if (pre != null) txtNome.setText(pre.getNome());

        Label lblModo = new Label("Modo de aplicação:");
        lblModo.setMinWidth(110);

        ComboBox<String> cbModo = new ComboBox<>();
        cbModo.getItems().addAll("SC - subcutâneo","IM - intramuscular","IV - intravenoso");
        cbModo.setPrefWidth(100);
        cbModo.setPromptText("Modo");
        if (pre != null && pre.getModo() != null)
            cbModo.setValue(pre.getModo().name());

        Label lblDose = new Label("Dosagem:");
        lblDose.setMinWidth(60);

        TextField txtDosagem = new TextField();
        txtDosagem.setPromptText("Dosagem (ml por kg)");
        txtDosagem.setPrefWidth(60);

        Label lblDoseKg = new Label(" ml por Kg");
        lblDoseKg.setMinWidth(60);

        if (pre != null)
            txtDosagem.setText(String.valueOf(pre.getDosagemMlPorKg()));

        linha1.getChildren().addAll(
                lblNome, txtNome,
                lblModo, cbModo,
                lblDose, txtDosagem, lblDoseKg
        );

        // -------------------------------------------------------
        // ------------------------ LINHA 2 -----------------------
        // -------------------------------------------------------
        HBox linha2 = new HBox(10);
        linha2.setAlignment(Pos.CENTER_LEFT);

        Label lblFreq = new Label("Frequência:");
        lblFreq.setMinWidth(70);

        ComboBox<String> cbFreq = new ComboBox<>();
        cbFreq.setPromptText("---");
        cbFreq.getItems().addAll("SID","BID","TID","QID");
        cbFreq.setPrefWidth(120);

        if (pre != null && pre.getFrequencia() != null)
            cbFreq.setValue(pre.getFrequencia().name());

        Label lblHora = new Label("Primeira dose:");
        lblHora.setMinWidth(80);

        TextField txtHorario = new TextField();
        txtHorario.setPromptText("HH:mm");
        txtHorario.setPrefWidth(120);
        if (pre != null) txtHorario.setText(pre.getHorarioInicial());

        Label lblProxHora = new Label("Horários:");
        lblProxHora.setMinWidth(80);

        Label lblPreview = new Label();
        lblPreview.setPrefWidth(250);
        lblPreview.setStyle("-fx-text-fill: #333;");
        lblPreview.setWrapText(true);

        linha2.getChildren().addAll(
                lblFreq, cbFreq,
                lblHora, txtHorario,
                lblProxHora, lblPreview
        );

        boxLinhas.getChildren().addAll(linha1, linha2);

        // -------------------------------------------------------
        // --------------------- BOTÃO REMOVER --------------------
        // -------------------------------------------------------
        Button btnRemove = new Button("Remover");
        btnRemove.getStyleClass().add("botao-excluir");
        btnRemove.setPrefWidth(100);
        btnRemove.setOnAction(e -> medsContainer.getChildren().remove(bloco));

        Region espaco = new Region();
        HBox.setHgrow(espaco, Priority.ALWAYS);

        bloco.getChildren().addAll(boxLinhas, espaco, btnRemove);

        // adiciona ao container principal
        medsContainer.getChildren().add(bloco);

        // =========================================================
        // =================== PREVIEW AUTOMÁTICO ==================
        // =========================================================
        Runnable atualizarPreview = () -> {
            String freq = cbFreq.getValue();
            String horario = txtHorario.getText();

            String preview;

            if (freq == null || horario == null || horario.isBlank()) {
                preview = "";
            } else {
                try {
                    Medicamento tmp = new Medicamento(
                            txtNome.getText(),
                            Medicamento.Frequencia.valueOf(freq),
                            horario,
                            cbModo.getValue() != null
                                    ? Medicamento.Modo.valueOf(cbModo.getValue().substring(0, 2))
                                    : Medicamento.Modo.SC,
                            txtDosagem.getText().isBlank()
                                    ? 0.0
                                    : Double.parseDouble(txtDosagem.getText())
                    );
                    preview = tmp.horariosFormatados();
                } catch (Exception ex) {
                    preview = "Horário inválido";
                }
            }
            lblPreview.setText(preview);
        };

        cbFreq.setOnAction(e -> atualizarPreview.run());
        txtHorario.textProperty().addListener((obs, o, n) -> atualizarPreview.run());
        cbModo.setOnAction(e -> atualizarPreview.run());
        txtNome.textProperty().addListener((obs, o, n) -> atualizarPreview.run());
        txtDosagem.textProperty().addListener((obs, o, n) -> atualizarPreview.run());

        if (pre != null) atualizarPreview.run();
    }
}