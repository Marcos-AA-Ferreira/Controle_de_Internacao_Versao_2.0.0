package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import com.auemiaupetshop.controledeinternacao.models.Medicamento;
import com.auemiaupetshop.controledeinternacao.models.Terapeutica;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.*;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.StageStyle;
import org.controlsfx.control.Notifications;

import java.time.format.DateTimeFormatter;

public class DetalhesInternacaoController {

    // =========================================================
    // =============== COMPONENTES DA INTERFACE ===============
    // =========================================================

    @FXML private BorderPane rootPane;
    @FXML private VBox containerDetalhes;
    @FXML private Button btnImprimir;
    @FXML private Button btnFechar;
    @FXML private ImageView logoClinica;

    private Internacao internacao;
    private final TerapeuticaDAO terapeuticaDAO = new TerapeuticaDAO();

    // =========================================================
    // =============== RECEBE A INTERNAÇÃO ====================
    // =========================================================
    public void setInternacao(Internacao internacao) {
        this.internacao = internacao;
        preencherDetalhes();
    }

    // =========================================================
    // =================== CONFIGURAÇÕES =======================
    // =========================================================
    @FXML
    private void initialize() {
        btnFechar.setOnAction(e -> ((Stage) btnFechar.getScene().getWindow()).close());
        btnImprimir.setOnAction(e -> abrirPreVisualizacao());
    }

    // =========================================================
    // ============= CARREGA DADOS NA TELA =====================
    // =========================================================
    private void preencherDetalhes() {
        containerDetalhes.getChildren().clear();
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        adicionarCampo("🐾 Pet:", internacao.getPetNome());
        adicionarCampo("👤 Tutor:", internacao.getTutorNome());
        adicionarCampo("📅 Entrada:", internacao.getDataEntrada().format(fmt));
        adicionarCampo("📅 Saída:",
                internacao.getDataSaida() != null ? internacao.getDataSaida().format(fmt) : "—");
        adicionarCampo("📋 Motivo:", internacao.getMotivo());
        adicionarCampo("🩺 Status:", internacao.isAtiva() ? "Ativa" : "Encerrada");

        if (internacao.getBaia() != null)
            adicionarCampo("🐕 Baia:", String.valueOf(internacao.getBaia()));

        if (internacao.getPeso() != null)
            adicionarCampo("⚖ Peso:", internacao.getPeso() + " kg");

        adicionarObservacaoInternacao();
        adicionarTerapêutica();
    }

    // =========================================================
    // =================== OBSERVAÇÃO GERAL ====================
    // =========================================================
    private void adicionarObservacaoInternacao() {
        Label obs = new Label("📘 Observações:\n" +
                (internacao.getObservacao() == null ? "—" : internacao.getObservacao()));
        obs.setWrapText(true);
        obs.setFont(Font.font("System", 13));
        containerDetalhes.getChildren().add(obs);
    }

    // =========================================================
    // ==================== SEÇÃO TERAPÊUTICA ==================
    // =========================================================
    private void adicionarTerapêutica() {

        Label titulo = new Label("🧪 Terapêutica");
        titulo.setFont(Font.font("System", FontWeight.BOLD, 16));
        titulo.setStyle("-fx-padding: 10 0 5 0;");
        containerDetalhes.getChildren().add(titulo);

        Integer id = internacao.getTerapeuticaId();
        if (id == null) {
            containerDetalhes.getChildren().add(new Label("Nenhuma terapêutica vinculada."));
            return;
        }

        Terapeutica t = terapeuticaDAO.listarTodas().stream()
                .filter(x -> x.getId() == id)
                .findFirst()
                .orElse(null);

        if (t == null) {
            containerDetalhes.getChildren().add(new Label("Terapêutica não localizada no banco."));
            return;
        }

        adicionarCampo("Descrição:", t.getDescricao());

        if (t.getObservacao() != null && !t.getObservacao().isBlank()) {
            Label obs = new Label("📝 Obs. da terapêutica:\n" + t.getObservacao());
            obs.setWrapText(true);
            containerDetalhes.getChildren().add(obs);
        }

        if (t.getMedicamentos() == null || t.getMedicamentos().isEmpty()) {
            containerDetalhes.getChildren().add(new Label("Nenhum medicamento cadastrado."));
            return;
        }

        Label tituloMeds = new Label("💊 Medicamentos");
        tituloMeds.setFont(Font.font("System", FontWeight.BOLD, 14));
        tituloMeds.setStyle("-fx-padding: 10 0 5 0;");
        containerDetalhes.getChildren().add(tituloMeds);

        VBox lista = new VBox(8);

        for (Medicamento m : t.getMedicamentos()) {

            VBox bloco = new VBox(2);
            bloco.setStyle("-fx-background-color:#f5f5f5; -fx-padding: 8; -fx-background-radius: 5; -fx-border-radius: 5;");

            Label nome = new Label("• " + m.getNome());
            nome.setFont(Font.font("System", FontWeight.BOLD, 13));

            Label modo = new Label("Modo: " + m.getModo().name());
            Label dose = new Label("Dosagem: " + m.getDosagemMlPorKg() + " ml/kg");
            Label freq = new Label("Frequência: " + m.getFrequencia().name());
            Label horarios = new Label("Horários: " + m.horariosFormatados());

            bloco.getChildren().addAll(nome, modo, dose, freq, horarios);
            lista.getChildren().add(bloco);
        }

        containerDetalhes.getChildren().add(lista);
    }

    // =========================================================
    // =================== CAMPOS DE TEXTO ======================
    // =========================================================
    private void adicionarCampo(String titulo, String valor) {
        HBox linha = new HBox(10);
        linha.setAlignment(Pos.CENTER_LEFT);

        Label lblTitulo = new Label(titulo);
        lblTitulo.setFont(Font.font("System", FontWeight.BOLD, 13));

        Label lblValor = new Label(valor);
        lblValor.setFont(Font.font("System", 13));

        linha.getChildren().addAll(lblTitulo, lblValor);
        containerDetalhes.getChildren().add(linha);
    }

    // =========================================================
    // ==================== PRÉ-VISUALIZAÇÃO ====================
    // =========================================================
    private void abrirPreVisualizacao() {
        try {
            // oculta botões durante snapshot
            btnImprimir.setVisible(false);
            btnFechar.setVisible(false);

            WritableImage snapshot = rootPane.snapshot(new SnapshotParameters(), null);

            ImageView preview = new ImageView(snapshot);
            preview.setPreserveRatio(true);
            preview.setFitWidth(600);

            VBox box = new VBox(15,
                    new Label("🖨️ Pré-visualização"),
                    new ScrollPane(preview),
                    criarBotoesPreVisualizacao(snapshot)
            );
            box.setAlignment(Pos.CENTER);
            box.setStyle("-fx-padding: 20; -fx-background-color: white;");

            Stage previewStage = new Stage(StageStyle.DECORATED);
            previewStage.initModality(Modality.APPLICATION_MODAL);
            previewStage.setTitle("Pré-visualização");
            previewStage.setScene(new Scene(box, 700, 700));
            previewStage.show();

        } finally {
            btnImprimir.setVisible(true);
            btnFechar.setVisible(true);
        }
    }

    private HBox criarBotoesPreVisualizacao(WritableImage snapshot) {
        Button btnImprimirFinal = new Button("🖨️ Imprimir");
        btnImprimirFinal.setStyle("-fx-background-color: #2ecc71; -fx-text-fill: white;");
        btnImprimirFinal.setOnAction(e -> imprimir(rootPane));

        HBox botoes = new HBox(15, btnImprimirFinal);
        botoes.setAlignment(Pos.CENTER);
        return botoes;
    }

    // =========================================================
    // ======================== IMPRESSÃO =======================
    // =========================================================
    private void imprimir(Node node) {

        btnImprimir.setVisible(false);
        btnFechar.setVisible(false);

        PrinterJob job = PrinterJob.createPrinterJob(Printer.getDefaultPrinter());
        if (job != null && job.showPrintDialog(node.getScene().getWindow())) {

            PageLayout layout = job.getJobSettings().getPageLayout();

            double scaleX = layout.getPrintableWidth() / node.getBoundsInParent().getWidth();
            double scaleY = layout.getPrintableHeight() / node.getBoundsInParent().getHeight();
            double scale = Math.min(scaleX, scaleY);

            node.setScaleX(scale);
            node.setScaleY(scale);

            boolean sucesso = job.printPage(node);

            if (sucesso) {
                job.endJob();
                Notifications.create()
                        .title("Impressão concluída")
                        .text("Relatório impresso com sucesso!")
                        .position(Pos.BOTTOM_RIGHT)
                        .showInformation();
            }

            node.setScaleX(1);
            node.setScaleY(1);
        }

        btnImprimir.setVisible(true);
        btnFechar.setVisible(true);
    }
}