package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;

public class EditMedicamentoController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private TextField txtNome;
    @FXML private ComboBox<String> cbFreq;
    @FXML private TextField txtHorario;
    @FXML private ComboBox<String> cbModo;
    @FXML private TextField txtDosagem;
    @FXML private Button btnSalvar;
    @FXML private Button btnCancelar;
    @FXML private Label lblStatus;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================

    private Medicamento medicamento;
    private boolean saved = false;

    // =========================================================
    // ==================== CONFIGURAÇÃO INICIAL ================
    // =========================================================

    @FXML
    public void initialize() {

        cbFreq.getItems().addAll("SID", "BID", "TID", "QID");

        cbModo.getItems().addAll(
                "SC - subcutâneo",
                "IM - intramuscular",
                "IV - intravenoso"
        );

        btnSalvar.setOnAction(e -> onSalvar());
        btnCancelar.setOnAction(e -> onCancelar());
    }

    public void setMedicamento(Medicamento m) {

        if (m == null) {
            this.medicamento = new Medicamento();
            return;
        }

        this.medicamento = m;

        txtNome.setText(m.getNome());
        if (m.getFrequencia() != null) cbFreq.setValue(m.getFrequencia().name());
        txtHorario.setText(m.getHorarioInicial());
        if (m.getModo() != null) cbModo.setValue(m.getModo().name());
        txtDosagem.setText(String.valueOf(m.getDosagemMlPorKg()));
    }

    // =========================================================
    // ======================= AÇÕES ============================
    // =========================================================

    private void onSalvar() {

        try {

            // nome
            String nome = txtNome.getText();
            if (nome == null || nome.isBlank()) {
                throw new IllegalArgumentException("Nome vazio");
            }

            // frequência
            String freq = cbFreq.getValue();
            if (freq == null) {
                throw new IllegalArgumentException("Frequência não selecionada");
            }

            // horário
            String horario = txtHorario.getText();
            DateTimeFormatter fmt = DateTimeFormatter.ofPattern("HH:mm");

            try {
                LocalTime.parse(horario, fmt);
            } catch (Exception ex) {
                throw new IllegalArgumentException("Horário inválido (use HH:mm)");
            }

            // modo de aplicação
            String modoStr = cbModo.getValue();
            if (modoStr == null) {
                throw new IllegalArgumentException("Modo não selecionado");
            }

            // dosagem
            String dosStr = txtDosagem.getText();
            double dos = Double.parseDouble(dosStr);

            // aplica valores
            medicamento.setNome(nome);
            medicamento.setFrequencia(Medicamento.Frequencia.valueOf(freq));
            medicamento.setHorarioInicial(horario);
            medicamento.setModo(Medicamento.Modo.valueOf(
                    modoStr.length() >= 2 ? modoStr.substring(0, 2) : modoStr
            ));
            medicamento.setDosagemMlPorKg(dos);

            saved = true;

            Stage s = (Stage) btnSalvar.getScene().getWindow();
            s.close();

        } catch (IllegalArgumentException ex) {

            lblStatus.setText("⚠️ " + ex.getMessage());
        }
    }

    private void onCancelar() {
        saved = false;
        Stage s = (Stage) btnCancelar.getScene().getWindow();
        s.close();
    }

    // =========================================================
    // ====================== GETTERS ===========================
    // =========================================================

    public boolean isSaved() {
        return saved;
    }

    public Medicamento getMedicamento() {
        return medicamento;
    }
}