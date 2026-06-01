package com.auemiaupetshop.controledeinternacao;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import javafx.scene.image.Image;

public class MainApp extends Application {

    @Override
    public void start(Stage stage) throws Exception {

        // ===== CARREGA O FXML PRINCIPAL =====
        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/auemiaupetshop/controledeinternacao/fxml/Principal.fxml"));

        // ===== CRIA A CENA PRINCIPAL =====
        Scene scene = new Scene(loader.load());

        // ===== APLICA O ARQUIVO DE ESTILO CSS =====
        scene.getStylesheets().add(getClass().getResource("/com/auemiaupetshop/controledeinternacao/css/estilo.css").toExternalForm());

        // ===== ÍCONE DA JANELA =====
        stage.getIcons().add(new Image(
                getClass().getResourceAsStream("/com/auemiaupetshop/controledeinternacao/imagens/images.png")
        ));

        // ===== CONFIGURAÇÕES DA JANELA =====
        // stage.setTitle("Controle de Internações - Auemiau Petshop"); // TÍTULO DA JANELA (DESATIVADO)
        stage.setMinWidth(500);   // LARGURA MÍNIMA DA JANELA
        stage.setMinHeight(250);  // ALTURA MÍNIMA DA JANELA

        stage.setScene(scene);    // DEFINE A CENA NO STAGE
        stage.show();             // EXIBE A JANELA
    }

    public static void main(String[] args) {
        // ===== INICIALIZA A APLICAÇÃO =====
        launch(args);
    }
}