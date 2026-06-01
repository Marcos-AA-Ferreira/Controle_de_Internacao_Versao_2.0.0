package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.dao.InternacaoDAO;
import com.auemiaupetshop.controledeinternacao.dao.TerapeuticaDAO;
import com.auemiaupetshop.controledeinternacao.models.Internacao;
import javafx.application.Platform;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;
import org.controlsfx.control.Notifications;

import java.io.IOException;
import java.net.URL;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

public class PrincipalController {

    // =========================================================
    // ============== ELEMENTOS DA INTERFACE ===================
    // =========================================================
    @FXML private StackPane conteudoPrincipal;
    @FXML private VBox painelSemInternacoes, painelInternacoes;
    @FXML private TableView<Internacao> tabelaInternacoes;
    @FXML private TableColumn<Internacao, String> colPet, colTutor, colEntrada, colSaida, colStatus, colMotivo, colTerapeutica;
    @FXML private TableColumn<Internacao, Void> colAcoes;
    @FXML private ImageView logoImagem;
    @FXML private ComboBox<String> comboFiltro;
    @FXML private HBox boxPesquisa;
    @FXML private TextField txtPesquisa;
    @FXML private MenuBar menuBar;

    // =========================================================
    // ===== ATRIBUTOS E OBJETOS DE ACESSO A DADOS ============
    // =========================================================
    private final InternacaoDAO internacaoDAO = new InternacaoDAO();   // Acesso às internações
    private final TerapeuticaDAO terapeuticaDAO = new TerapeuticaDAO(); // Acesso às terapêuticas
    private ObservableList<Internacao> listaOriginal; // Lista antes de filtro/pesquisa

    // =========================================================
    // ===== METODO PRINCIPAL DE INICIALIZAÇÃO =================
    // =========================================================
    @FXML
    public void initialize() {
        configurarLogo();             // Seta a imagem da logo
        configurarTabela();           // Prepara colunas e eventos
        configurarFiltroEPesquisa();  // Configura filtros e barra de busca
        configurarMenuHover();        // Ativa menus ao passar o mouse
    }

    // =========================================================
    // ===== CONFIGURAÇÕES INICIAIS ============================
    // =========================================================
    private void configurarLogo() {
        // ----- DEFINE A LOGO SUPERIOR -----
        logoImagem.setImage(new Image(getClass().getResourceAsStream(
                "/com/auemiaupetshop/controledeinternacao/imagens/images.png")));
    }

    private void configurarFiltroEPesquisa() {
        // ----- DEFINE OPÇÕES DO COMBO -----
        comboFiltro.setItems(FXCollections.observableArrayList("Ativas", "Encerradas", "Todas"));
        comboFiltro.getSelectionModel().select("Ativas");

        // ----- CARREGA LISTA INICIAL -----
        listaOriginal = FXCollections.observableArrayList(internacaoDAO.listarTodas());
        aplicarFiltros();

        // ----- EVENTOS DE FILTRO -----
        comboFiltro.setOnAction(e -> aplicarFiltros());
        txtPesquisa.textProperty().addListener((obs, oldVal, newVal) -> aplicarFiltros());

        // ----- AJUSTE DA TABELA -----
        tabelaInternacoes.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
    }

    // =========================================================
    // ===== LÓGICA DE FILTRO E PESQUISA =======================
    // =========================================================
    private void aplicarFiltros() {
        if (listaOriginal == null) return;

        String filtroStatus = comboFiltro.getSelectionModel().getSelectedItem();
        String termoBusca = txtPesquisa.getText() != null ? txtPesquisa.getText().toLowerCase() : "";

        // ----- MOSTRA/ESCONDE A BARRA DE BUSCA -----
        boolean mostrarPesquisa = !"Ativas".equals(filtroStatus);
        boxPesquisa.setVisible(mostrarPesquisa);
        boxPesquisa.setManaged(mostrarPesquisa);

        // ----- FILTRO PRINCIPAL -----
        ObservableList<Internacao> filtradas = listaOriginal.filtered(i -> {
            boolean statusOk = switch (filtroStatus) {
                case "Encerradas" -> !i.isAtiva();
                case "Ativas" -> i.isAtiva();
                default -> true;
            };

            boolean textoOk = termoBusca.isBlank()
                    || i.getPetNome().toLowerCase().contains(termoBusca)
                    || i.getTutorNome().toLowerCase().contains(termoBusca)
                    || i.getMotivo().toLowerCase().contains(termoBusca)
                    || i.getStatus().toLowerCase().contains(termoBusca);

            return statusOk && textoOk;
        });

        // ----- MENSAGEM QUANDO NÃO HÁ RESULTADOS -----
        tabelaInternacoes.setPlaceholder(new Label(
                filtradas.isEmpty() ? "Nenhum resultado encontrado para os filtros aplicados." : ""));

        atualizarTabela(filtradas);
    }

    // =========================================================
    // ===== CONFIGURAÇÃO DA TABELA ============================
    // =========================================================
    private void configurarTabela() {
        DateTimeFormatter fmt = DateTimeFormatter.ofPattern("dd/MM/yyyy");

        // ----- COLUNAS DE TEXTO -----
        colPet.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getPetNome()));
        colTutor.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(c.getValue().getTutorNome()));

        colEntrada.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataEntrada() != null ? c.getValue().getDataEntrada().format(fmt) : ""));

        colSaida.setCellValueFactory(c -> new javafx.beans.property.SimpleStringProperty(
                c.getValue().getDataSaida() != null ? c.getValue().getDataSaida().format(fmt) : "—"));

        colStatus.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().isAtiva() ? "Ativa" : "Encerrada"));

        colMotivo.setCellValueFactory(c ->
                new javafx.beans.property.SimpleStringProperty(c.getValue().getMotivo()));

        // ----- COLUNA TERAPÊUTICA (BUSCA POR ID) -----
        colTerapeutica.setCellValueFactory(c -> {
            Integer id = c.getValue().getTerapeuticaId();
            if (id == null) return new javafx.beans.property.SimpleStringProperty("—");

            String nome = terapeuticaDAO.buscarNomePorId(id);
            return new javafx.beans.property.SimpleStringProperty(nome != null ? nome : "—");
        });

        // ----- COLUNA DE AÇÕES (BOTÃO FINALIZAR) -----
        colAcoes.setCellFactory(col -> new TableCell<>() {
            private final Button btnFinalizar = new Button("Finalizar");
            {
                btnFinalizar.getStyleClass().add("botao-finalizar");
                btnFinalizar.setOnAction(e -> finalizarInternacao(getItemAtual()));
            }

            @Override
            protected void updateItem(Void item, boolean empty) {
                super.updateItem(item, empty);
                if (empty) {
                    setGraphic(null);
                } else {
                    HBox box = new HBox(10);
                    box.setAlignment(Pos.CENTER);

                    // Mostra o botão somente se a internação estiver ativa
                    if (getTableView().getItems().get(getIndex()).isAtiva()) {
                        box.getChildren().add(btnFinalizar);
                    }

                    setGraphic(box);
                }
            }

            private Internacao getItemAtual() {
                return getTableView().getItems().get(getIndex());
            }
        });

        // ----- ABRIR DETALHES AO DAR 2 CLIQUES -----
        tabelaInternacoes.setRowFactory(tv -> {
            TableRow<Internacao> row = new TableRow<>();

            row.setOnMouseClicked(event -> {
                if (event.getClickCount() == 2 && !row.isEmpty()) {
                    mostrarDetalhes(row.getItem());
                }
            });

            return row;
        });
    }

    // =========================================================
    // ===== ATUALIZAÇÃO DA TABELA E VISUAL ===================
    // =========================================================
    private void atualizarTabela(List<Internacao> lista) {
        boolean vazia = lista.isEmpty();
        boolean pesquisaVazia = txtPesquisa.getText() == null || txtPesquisa.getText().isBlank();

        // ----- LOGICA DE EXIBIÇÃO ENTRE PAINEL E TABELA -----
        if (vazia) {
            if (pesquisaVazia) {
                painelInternacoes.setVisible(false);
                painelSemInternacoes.setVisible(true);
            } else {
                painelInternacoes.setVisible(true);
                painelSemInternacoes.setVisible(true);
                tabelaInternacoes.setItems(FXCollections.observableArrayList());
            }
        } else {
            painelInternacoes.setVisible(true);
            painelSemInternacoes.setVisible(false);
        }

        tabelaInternacoes.setItems(FXCollections.observableArrayList(lista));
    }

    // =========================================================
    // ===== FINALIZAR INTERNAÇÃO ==============================
    // =========================================================
    private void finalizarInternacao(Internacao i) {

        Alert alert = new Alert(Alert.AlertType.CONFIRMATION,
                "A data de saída será registrada como hoje.",
                ButtonType.OK, ButtonType.CANCEL);

        alert.setTitle("Finalizar Internação");
        alert.setHeaderText("Deseja encerrar a internação de " + i.getPetNome() + "?");

        // ---- APLICA CSS AO ALERT ----
        DialogPane dialogPane = alert.getDialogPane();

        String cssAlert = "/com/auemiaupetshop/controledeinternacao/css/estilo.css";
        URL cssURL = getClass().getResource(cssAlert);

        if (cssURL != null) {
            dialogPane.getStylesheets().add(cssURL.toExternalForm());
            dialogPane.getStyleClass().add("alert-pane");
        } else {
            System.out.println("❌ CSS do alerta NÃO encontrado: " + cssAlert);
        }

        // ---- EXIBE ALERTA ----
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {

                internacaoDAO.finalizarInternacao(i.getId(), LocalDate.now());

                // -------------------------
                // NOTIFICAÇÃO
                // -------------------------
                var notification = Notifications.create()
                        .title("Internação Encerrada")
                        .text("Internação do pet " + i.getPetNome() + " foi finalizada com sucesso!")
                        .position(Pos.BOTTOM_RIGHT);

                notification.showInformation();

                // ---- APLICA CSS NA NOTIFICAÇÃO ----
                Platform.runLater(() -> {
                    String cssNotif = "/com/auemiaupetshop/controledeinternacao/css/estilo.css";
                    URL cssNotifURL = getClass().getResource(cssNotif);

                    if (cssNotifURL == null) {
                        System.out.println("❌ CSS da notificação NÃO encontrado");
                        return;
                    }

                    for (Window w : Window.getWindows()) {
                        if (w instanceof PopupWindow popup) {

                            Scene s = popup.getScene();
                            if (s != null && !s.getStylesheets().contains(cssNotifURL.toExternalForm())) {
                                s.getStylesheets().add(cssNotifURL.toExternalForm());
                                s.getRoot().getStyleClass().add("notification-pane");
                            }
                        }
                    }
                });

                listaOriginal = FXCollections.observableArrayList(internacaoDAO.listarTodas());
                aplicarFiltros();
            }
        });
    }

    // =========================================================
    // ===== ABRIR DETALHES / EDIÇÃO DA INTERNAÇÃO ============
    // =========================================================
    private void mostrarDetalhes(Internacao i) {
        try {
            // ----- CARREGA JANELA DE EDIÇÃO -----
            FXMLLoader loader = new FXMLLoader(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/fxml/EditInternacao.fxml"));
            Parent root = loader.load();

            // Passa objeto para tela
            EditarInternacaoController controller = loader.getController();
            controller.setInternacao(i);

            Scene scene = new Scene(root);
            scene.getStylesheets().add(getClass().getResource(
                    "/com/auemiaupetshop/controledeinternacao/css/estilo.css").toExternalForm());

            Stage stage = new Stage();

            // ===== ÍCONE DA JANELA =====
            stage.getIcons().add(new Image(
                    getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
            ));

            stage.setTitle("Editar Internação - " + i.getPetNome());
            stage.setScene(scene);
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.initOwner(tabelaInternacoes.getScene().getWindow());
            stage.setMinWidth(600);
            stage.setMinHeight(600);
            stage.showAndWait();

            // Recarrega para refletir alterações
            listaOriginal = FXCollections.observableArrayList(internacaoDAO.listarTodas());
            aplicarFiltros();

        } catch (Exception e) {
            e.printStackTrace();
            new Alert(Alert.AlertType.ERROR,
                    "Erro ao abrir editor: " + e.getMessage()).showAndWait();
        }
    }

    // =========================================================
    // ===== MENU COM HOVER (MOSTRA AO PASSAR O MOUSE) =========
    // =========================================================
    private void configurarMenuHover() {
        Platform.runLater(() -> {
            Scene scene = logoImagem.getScene();
            if (scene == null) return;

            var menuNodes = new ArrayList<>(menuBar.lookupAll(".menu"));
            int totalMenus = Math.min(menuNodes.size(), menuBar.getMenus().size());

            // Ativa cada menu com hover
            for (int i = 0; i < totalMenus; i++) {
                Menu menu = menuBar.getMenus().get(i);
                Node menuNode = menuNodes.get(i);

                // Ao passar o mouse, abre
                menuNode.addEventHandler(MouseEvent.MOUSE_ENTERED, e -> menu.show());

                // Fecha automaticamente quando sai
                scene.addEventFilter(MouseEvent.MOUSE_MOVED, evt -> {
                    if (menu.isShowing() && !estaSobreMenuOuPopup(menu, menuNode, evt)) {
                        menu.hide();
                    }
                });
            }
        });
    }

    private boolean estaSobreMenuOuPopup(Menu menu, Node menuNode, MouseEvent evt) {
        boolean sobreMenu = menuNode.localToScene(menuNode.getBoundsInLocal())
                .contains(evt.getSceneX(), evt.getSceneY());

        boolean sobrePopup = false;

        // Verifica janelas popup abertas
        for (Window window : Window.getWindows()) {
            if (window.isShowing() && window != menuBar.getScene().getWindow()) {
                double x = evt.getScreenX(), y = evt.getScreenY();
                if (x >= window.getX() && x <= window.getX() + window.getWidth()
                        && y >= window.getY() && y <= window.getY() + window.getHeight()) {
                    sobrePopup = true;
                    break;
                }
            }
        }
        return sobreMenu || sobrePopup;
    }

    // =========================================================
    // ===== METODO PARA TROCAR TELAS INTERNAS =================
    // =========================================================
    private void carregarTela(String caminhoFXML) {
        try {
            Parent tela = FXMLLoader.load(getClass().getResource(caminhoFXML));
            conteudoPrincipal.getChildren().setAll(tela);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // =========================================================
    // ===== AÇÕES DO MENU SUPERIOR ============================
    // =========================================================
    @FXML private void abrirCadastroPet() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/CadastroPet.fxml"); }
    @FXML private void abrirListarPets() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/ListarPets.fxml"); }
    @FXML private void abrirListarTutores() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/ListarTutores.fxml"); }
    @FXML private void abrirPetsPorTutor() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/ListarPetsPorTutor.fxml"); }
    @FXML private void abrirListarInternacoes() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/ListarInternacoes.fxml"); }
    @FXML private void abrirCadastrarInternacao() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/CadastrarInternacao.fxml"); }
    @FXML private void abrirCadastrarTerapeutica() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/CadastrarTerapeutica.fxml"); }
    @FXML private void abrirListarTerapeuticas() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/ListarTerapeuticas.fxml"); }
    @FXML private void abrirAjuda() { carregarTela("/com/auemiaupetshop/controledeinternacao/fxml/Ajuda.fxml"); }
}