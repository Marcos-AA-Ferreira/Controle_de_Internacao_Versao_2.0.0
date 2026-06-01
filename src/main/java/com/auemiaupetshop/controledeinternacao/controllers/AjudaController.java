package com.auemiaupetshop.controledeinternacao.controllers;

import com.auemiaupetshop.controledeinternacao.utils.AppPaths;

import javafx.fxml.FXML;
import javafx.scene.control.Alert;
import javafx.stage.FileChooser;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;

import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;

public class AjudaController {

    private final String DB_ORIGEM = AppPaths.DB_PATH;
    private final String IMAGENS_ORIGEM = AppPaths.IMAGENS_DIR;

    @FXML
    public void initialize() {}

    // ==========================================================
    // BACKUP COMPLETO
    // ==========================================================
    @FXML
    private void realizarBackup() {
        try {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Selecione onde salvar o backup");

            File destino = chooser.showDialog(new Stage());
            if (destino == null) {
                mostrar("Operação cancelada.", Alert.AlertType.INFORMATION);
                return;
            }

            // banco
            File origemDB = new File(DB_ORIGEM);
            File backupDB = new File(destino, "backup_banco.db");
            Files.copy(origemDB.toPath(), backupDB.toPath(), StandardCopyOption.REPLACE_EXISTING);

            // imagens
            File origemImagens = new File(IMAGENS_ORIGEM);
            File destinoImagens = new File(destino, "backup_imagens");
            copiarPasta(origemImagens, destinoImagens);

            mostrar("Backup realizado!\nLocal: " + destino.getAbsolutePath(), Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            mostrar("Erro ao criar backup:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // ==========================================================
    // RESTAURAR BACKUP (ARQUIVO DB)
    // ==========================================================
    @FXML
    private void restaurarBackup() {
        try {
            FileChooser chooser = new FileChooser();
            chooser.setTitle("Selecione o arquivo de backup (.db)");
            chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Arquivo SQLite", "*.db"));

            File arquivoBackup = chooser.showOpenDialog(new Stage());
            if (arquivoBackup == null) {
                mostrar("Operação cancelada.", Alert.AlertType.INFORMATION);
                return;
            }

            File destinoDB = new File(DB_ORIGEM);

            Files.copy(arquivoBackup.toPath(), destinoDB.toPath(), StandardCopyOption.REPLACE_EXISTING);

            mostrar("Banco restaurado com sucesso!\nOrigem: " + arquivoBackup.getAbsolutePath(), Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            mostrar("Erro ao restaurar backup:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // ==========================================================
    // 🔹 RESTAURAR **PASTA DE IMAGENS** DOS PETS
    // ==========================================================
    @FXML
    private void restaurarImagens() {
        try {
            DirectoryChooser chooser = new DirectoryChooser();
            chooser.setTitle("Selecione a pasta contendo as imagens de backup");

            File pastaSelecionada = chooser.showDialog(new Stage());
            if (pastaSelecionada == null) {
                mostrar("Operação cancelada.", Alert.AlertType.INFORMATION);
                return;
            }

            File destino = new File(IMAGENS_ORIGEM);

            // Limpa a pasta atual antes de restaurar
            if (destino.exists()) {
                for (File f : destino.listFiles()) f.delete();
            }

            copiarPasta(pastaSelecionada, destino);

            mostrar("Imagens restauradas com sucesso!\nOrigem: " +
                    pastaSelecionada.getAbsolutePath(), Alert.AlertType.INFORMATION);

        } catch (Exception e) {
            mostrar("Erro ao restaurar imagens:\n" + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    // ==========================================================
    // UTILITÁRIO: COPIAR PASTA
    // ==========================================================
    private void copiarPasta(File origem, File destino) throws Exception {
        if (!destino.exists()) destino.mkdirs();

        for (File arquivo : origem.listFiles()) {
            File novo = new File(destino, arquivo.getName());

            if (arquivo.isDirectory()) {
                copiarPasta(arquivo, novo);
            } else {
                try (FileInputStream in = new FileInputStream(arquivo);
                     FileOutputStream out = new FileOutputStream(novo)) {
                    in.transferTo(out);
                }
            }
        }
    }

    private void mostrar(String msg, Alert.AlertType tipo) {
        Alert a = new Alert(tipo);
        a.setHeaderText(null);
        a.setContentText(msg);
        a.showAndWait();
    }
}