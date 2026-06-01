package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Tutor;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

public class EditTutorController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private TextField txtNome;
    @FXML private TextField txtTelefone;
    @FXML private TextField txtEmail;
    @FXML private Label lblStatus;
    @FXML private Button btnSalvar;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================

    private final TutorDAO tutorDAO = new TutorDAO();
    private Tutor tutor;

    // =========================================================
    // ================ CONFIGURAÇÃO INICIAL ====================
    // =========================================================

    public void setTutor(Tutor tutor) {

        // recebe objeto vindo da tela anterior
        this.tutor = tutor;

        // preenche campos com dados existentes
        preencherCampos();
    }

    private void preencherCampos() {

        // evita erro caso tutor não seja enviado
        if (tutor == null) return;

        txtNome.setText(tutor.getNome());
        txtTelefone.setText(tutor.getTelefone());
        txtEmail.setText(tutor.getEmail());
    }

    // =========================================================
    // ========================== AÇÕES =========================
    // =========================================================

    @FXML
    private void salvar() {

        // garante que o objeto está carregado
        if (tutor == null) return;

        // atualiza informações
        tutor.setNome(txtNome.getText());
        tutor.setTelefone(txtTelefone.getText());
        tutor.setEmail(txtEmail.getText());

        // envia para o DAO registrar alteração
        tutorDAO.atualizar(tutor);

        lblStatus.setText("✅ Atualizado com sucesso!");

        fecharJanela();
    }

    @FXML
    private void cancelar() {

        // apenas fecha janela sem salvar
        fecharJanela();
    }

    private void fecharJanela() {

        // obtém janela atual e fecha
        Stage stage = (Stage) btnSalvar.getScene().getWindow();
        stage.close();
    }
}