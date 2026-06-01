package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;
import com.auemiaupetshop.controledeinternacao.utils.ImageUtils;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;

public class EditPetController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================

    @FXML private ImageView imgPet;
    @FXML private TextField txtNome;
    @FXML private TextField txtEspecie;
    @FXML private TextField txtRaca;
    @FXML private DatePicker dpDataNascimento;
    @FXML private TextField txtPeso;
    @FXML private TextField txtTutor;
    @FXML private TextField txtTutorTelefone;
    @FXML private TextField txtTutorEmail;
    @FXML private Label lblStatus;
    @FXML private Button btnSalvar;

    // =========================================================
    // ======================== ATRIBUTOS =======================
    // =========================================================

    private final PetDAO petDAO = new PetDAO();
    private final TutorDAO tutorDAO = new TutorDAO();

    private Pet pet;
    private String caminhoImagemSelecionada; // URI atual da imagem exibida

    // =========================================================
    // ==================== CONFIGURAÇÃO INICIAL ================
    // =========================================================

    public void setPet(Pet pet) {
        this.pet = pet;
        preencherCampos();
    }

    private void preencherCampos() {
        if (pet == null) return;

        txtNome.setText(pet.getNome());
        txtEspecie.setText(pet.getEspecie());
        txtRaca.setText(pet.getRaca());
        txtPeso.setText(String.valueOf(pet.getPeso()));

        if (pet.getDataNascimento() != null) {
            dpDataNascimento.setValue(pet.getDataNascimento());
        }

        // --------- Dados do tutor ---------
        if (pet.getTutorId() > 0) {
            Tutor t = tutorDAO.buscarPorId(pet.getTutorId());
            if (t != null) {
                txtTutor.setText(t.getNome());
                txtTutorTelefone.setText(t.getTelefone());
                txtTutorEmail.setText(t.getEmail());
            } else {
                txtTutor.setText(pet.getTutorNome() != null ? pet.getTutorNome() : "");
            }
        } else {
            txtTutor.setText(pet.getTutorNome() != null ? pet.getTutorNome() : "");
        }

        // --------- Imagem do pet ---------
        if (pet.getImagemCaminho() != null && !pet.getImagemCaminho().isBlank()) {
            try {
                imgPet.setImage(new Image(pet.getImagemCaminho(), true));
                caminhoImagemSelecionada = pet.getImagemCaminho();
            } catch (Exception e) {
                caminhoImagemSelecionada = null;
                imgPet.setImage(new Image(
                        getClass().getResourceAsStream(
                                "/com/auemiaupetshop/controledeinternacao/imagens/images.jpeg"
                        )
                ));
            }
        } else {
            caminhoImagemSelecionada = null;
            imgPet.setImage(new Image(
                    getClass().getResourceAsStream(
                            "/com/auemiaupetshop/controledeinternacao/imagens/images.jpeg"
                    )
            ));
        }

        aplicarMascaraPeso();
    }

    private void aplicarMascaraPeso() {
        txtPeso.textProperty().addListener((obs, old, novo) -> {
            if (novo == null) return;
            if (novo.contains(",")) txtPeso.setText(novo.replace(",", "."));
        });
    }

    // =========================================================
    // ======================= AÇÕES ============================
    // =========================================================

    @FXML
    private void selecionarImagem() {

        FileChooser chooser = new FileChooser();
        chooser.setTitle("Selecionar Imagem");
        chooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg")
        );

        File arquivo = chooser.showOpenDialog(imgPet.getScene().getWindow());

        if (arquivo != null) {

            String novaUri = ImageUtils.saveImage(arquivo);

            if (novaUri != null) {

                ImageUtils.deleteIfLocal(caminhoImagemSelecionada);

                caminhoImagemSelecionada = novaUri;
                imgPet.setImage(new Image(caminhoImagemSelecionada, true));

            } else {
                lblStatus.setText("⚠️ Erro ao salvar imagem.");
            }
        }
    }

    @FXML
    private void salvar() {

        if (pet == null) return;

        String nomePet = txtNome.getText();
        String especie = txtEspecie.getText();
        String tutorNome = txtTutor.getText();
        String telefoneTutor = txtTutorTelefone.getText();

        // validação simples
        if (nomePet == null || nomePet.isBlank()
                || especie == null || especie.isBlank()
                || tutorNome == null || tutorNome.isBlank()
                || telefoneTutor == null || telefoneTutor.isBlank()) {

            lblStatus.setText("⚠️ Preencha nome, espécie, tutor e telefone do tutor.");
            return;
        }

        // peso
        double peso;
        try {
            peso = txtPeso.getText().isBlank()
                    ? 0
                    : Double.parseDouble(txtPeso.getText());
        } catch (NumberFormatException e) {
            lblStatus.setText("⚠️ Peso inválido.");
            return;
        }

        // --------- Resolve tutor ---------
        Tutor tutor = tutorDAO.buscarPorNomeETelefone(tutorNome, telefoneTutor);

        if (tutor == null) {
            Tutor novo = new Tutor(0, tutorNome, telefoneTutor, txtTutorEmail.getText());
            tutorDAO.inserir(novo);
            tutor = tutorDAO.buscarPorNomeETelefone(novo.getNome(), novo.getTelefone());
        }

        if (tutor == null) {
            lblStatus.setText("❌ Erro ao resolver tutor.");
            return;
        }

        // --------- Grava alterações do pet ---------
        pet.setNome(nomePet);
        pet.setEspecie(especie);
        pet.setRaca(txtRaca.getText());
        pet.setDataNascimento(dpDataNascimento.getValue());
        pet.setPeso(peso);
        pet.setTutorId(tutor.getId());
        pet.setTutorNome(tutor.getNome());
        pet.setImagemCaminho(caminhoImagemSelecionada);

        petDAO.atualizar(pet);

        lblStatus.setText("✅ Atualizado com sucesso!");

        Stage s = (Stage) btnSalvar.getScene().getWindow();
        s.close();
    }

    @FXML
    private void cancelar() {
        Stage s = (Stage) btnSalvar.getScene().getWindow();
        s.close();
    }
}