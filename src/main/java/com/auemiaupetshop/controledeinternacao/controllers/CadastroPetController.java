package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.PetDAO;
import com.auemiaupetshop.controledeinternacao.dao.TutorDAO;
import com.auemiaupetshop.controledeinternacao.models.Pet;
import com.auemiaupetshop.controledeinternacao.models.Tutor;
import com.auemiaupetshop.controledeinternacao.utils.ImageUtils;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.FileChooser;
import javafx.scene.layout.BorderPane;

import java.io.File;
import java.time.LocalDate;

public class CadastroPetController {

    // =========================================================
    // =============== COMPONENTES DA INTERFACE ===============
    // =========================================================
    @FXML private TextField txtNome;
    @FXML private TextField txtEspecie;
    @FXML private TextField txtRaca;
    @FXML private DatePicker dpDataNascimento;
    @FXML private TextField txtPeso;
    @FXML private TextField txtTutor;
    @FXML private TextField txtTelefoneTutor;
    @FXML private TextField txtEmailTutor;
    @FXML private Label lblStatus;
    @FXML private ImageView imgPet;
    @FXML private BorderPane rootPane;

    // =========================================================
    // ======================== DAOS ===========================
    // =========================================================
    private final PetDAO petDAO = new PetDAO();
    private final TutorDAO tutorDAO = new TutorDAO();

    // imagem padrão
    private static final String IMAGEM_PADRAO =
            "/com/auemiaupetshop/controledeinternacao/imagens/images.jpeg";

    // caminho da imagem selecionada (URI file:/...)
    private String caminhoImagemSelecionada = null;

    // =========================================================
    // =================== INICIALIZAÇÃO =======================
    // =========================================================
    @FXML
    public void initialize() {

        // imagem inicial padrão
        imgPet.setPreserveRatio(true);
        imgPet.setSmooth(true);
        imgPet.setCache(true);

        try {
            imgPet.setImage(new Image(getClass().getResourceAsStream(IMAGEM_PADRAO)));
            caminhoImagemSelecionada = null;
        } catch (Exception e) {
            imgPet.setImage(null);
            caminhoImagemSelecionada = null;
        }

        aplicarMascaraTelefone();
        aplicarMascaraPeso();

        // ajusta tamanho conforme painel
        Platform.runLater(this::ajustarPreview);
        rootPane.widthProperty().addListener((obs, o, n) -> ajustarPreview());
    }

    // =========================================================
    // ================= AJUSTE DA IMAGEM ======================
    // =========================================================
    private void ajustarPreview() {
        double w = Math.max(100, rootPane.getWidth() * 0.22);
        imgPet.setFitWidth(w);
        imgPet.setFitHeight(w);
    }

    // =========================================================
    // ============== MÁSCARA PARA PESO ========================
    // =========================================================
    private void aplicarMascaraPeso() {
        txtPeso.textProperty().addListener((obs, old, novo) -> {
            if (novo == null) return;
            if (novo.contains(",")) txtPeso.setText(novo.replace(",", "."));
        });
    }

    // =========================================================
    // ============== MÁSCARA PARA TELEFONE ====================
    // =========================================================
    private void aplicarMascaraTelefone() {

        // insere "(" ao focar
        txtTelefoneTutor.focusedProperty().addListener((obs, old, focoNovo) -> {
            if (focoNovo && txtTelefoneTutor.getText().isBlank()) {
                txtTelefoneTutor.setText("(");
                txtTelefoneTutor.positionCaret(1);
            }
        });

        // formata automaticamente
        txtTelefoneTutor.textProperty().addListener((obs, old, novo) -> {
            if (novo == null) return;

            String digits = novo.replaceAll("[^0-9]", "");
            StringBuilder f = new StringBuilder();

            if (digits.length() >= 1) f.append("(").append(digits.charAt(0));
            if (digits.length() >= 2) f.append(digits.charAt(1)).append(")");
            if (digits.length() >= 3) f.append(" ").append(digits.substring(2, Math.min(7, digits.length())));
            if (digits.length() >= 7) f.append("-").append(digits.substring(7, Math.min(11, digits.length())));

            txtTelefoneTutor.setText(f.toString());
            txtTelefoneTutor.positionCaret(txtTelefoneTutor.getText().length());
        });
    }

    // =========================================================
    // =================== SELECIONAR IMAGEM ===================
    // =========================================================
    @FXML
    private void selecionarImagem() {

        FileChooser fileChooser = new FileChooser();
        fileChooser.setTitle("Selecionar Imagem do Pet");
        fileChooser.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("Imagens", "*.png", "*.jpg", "*.jpeg")
        );

        File arquivo = fileChooser.showOpenDialog(imgPet.getScene().getWindow());
        if (arquivo != null) {

            String uri = ImageUtils.saveImage(arquivo);
            if (uri != null) {
                caminhoImagemSelecionada = uri;
                imgPet.setImage(new Image(caminhoImagemSelecionada, true));
            } else {
                lblStatus.setText("⚠️ Erro ao salvar imagem (formato inválido).");
            }
        }
    }

    // =========================================================
    // ======================== SALVAR =========================
    // =========================================================
    @FXML
    private void salvarPet() {

        // campos obrigatórios
        if (txtNome.getText().isBlank() ||
                txtEspecie.getText().isBlank() ||
                txtTutor.getText().isBlank() ||
                txtTelefoneTutor.getText().isBlank() ||
                txtPeso.getText().isBlank()) {

            exibirStatus("⚠️ Campos obrigatórios: Nome, Espécie, Peso, Tutor e Telefone!", "red");
            return;
        }

        // peso
        double peso;
        try {
            peso = Double.parseDouble(txtPeso.getText().replace(",", "."));
        } catch (Exception e) {
            exibirStatus("⚠️ Peso inválido!", "red");
            return;
        }

        // tutor existente ou novo
        String nomeTutor = txtTutor.getText();
        String telefoneTutor = txtTelefoneTutor.getText();
        String emailTutor = txtEmailTutor.getText();

        Tutor tutor = tutorDAO.buscarPorNomeETelefone(nomeTutor, telefoneTutor);
        if (tutor == null) {
            Tutor novoTutor = new Tutor(0, nomeTutor, telefoneTutor, emailTutor);
            tutorDAO.inserir(novoTutor);
            tutor = tutorDAO.buscarPorNomeETelefone(nomeTutor, telefoneTutor);
        }

        if (tutor == null) {
            exibirStatus("❌ Erro inesperado ao salvar tutor!", "red");
            return;
        }

        // impedindo duplicidade de pet
        if (petDAO.petJaExiste(txtNome.getText(), txtEspecie.getText(), tutor.getId())) {
            exibirStatus("⚠️ Já existe um pet com este nome e tutor!", "orange");
            return;
        }

        LocalDate dataNasc = dpDataNascimento.getValue();

        // imagem salva (ou null -> usar padrão)
        String imagemParaSalvar = caminhoImagemSelecionada;

        // registra pet
        Pet pet = new Pet(
                0,
                txtNome.getText(),
                txtEspecie.getText(),
                txtRaca.getText(),
                dataNasc,
                peso,
                tutor.getId(),
                imagemParaSalvar
        );

        petDAO.inserir(pet);

        exibirStatus("✅ Pet cadastrado com sucesso!", "green");
        limparCampos();
    }

    // =========================================================
    // ==================== LIMPAR CAMPOS =======================
    // =========================================================
    private void limparCampos() {

        txtNome.clear();
        txtEspecie.clear();
        txtRaca.clear();
        dpDataNascimento.setValue(null);
        txtPeso.clear();
        txtTutor.clear();
        txtTelefoneTutor.clear();
        txtEmailTutor.clear();

        try {
            imgPet.setImage(new Image(getClass().getResourceAsStream(IMAGEM_PADRAO)));
        } catch (Exception e) {
            imgPet.setImage(null);
        }

        caminhoImagemSelecionada = null;
    }

    // =========================================================
    // ====================== EXIBIR STATUS =====================
    // =========================================================
    private void exibirStatus(String mensagem, String cor) {
        lblStatus.setText(mensagem);
        lblStatus.setStyle("-fx-text-fill: " + cor + ";");
    }
}