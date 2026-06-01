package com.auemiaupetshop.controledeinternacao.utils;

import javafx.embed.swing.SwingFXUtils;
import javafx.scene.image.Image;

import javax.imageio.IIOImage;
import javax.imageio.ImageIO;
import javax.imageio.ImageWriteParam;
import javax.imageio.ImageWriter;
import javax.imageio.stream.ImageOutputStream;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.*;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Iterator;
import java.util.UUID;

public class ImageUtils {

    // Pasta onde as imagens ficam salvas
    public static final String IMAGES_DIR = "./imagens/";

    // Limite de tamanho para redimensionamento
    private static final int MAX_DIM = 800;

    // Limite de tamanho em bytes antes de alertar
    private static final long MAX_BYTES = 5L * 1024L * 1024L;

    static {
        // Garante que a pasta exista
        File dir = new File(IMAGES_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
    }

    // Salva a imagem, redimensiona e retorna a URI do arquivo
    public static String saveImage(File sourceFile) {
        if (sourceFile == null || !sourceFile.exists()) return null;

        try {
            String lower = sourceFile.getName().toLowerCase();

            // Validação simples de extensão
            if (!(lower.endsWith(".png") || lower.endsWith(".jpg") || lower.endsWith(".jpeg"))) {
                return null;
            }

            // Nome único para o arquivo
            String outName = System.currentTimeMillis() + "-" + UUID.randomUUID() + ".jpg";
            Path dest = Path.of(IMAGES_DIR, outName);

            // Lê a imagem de origem
            BufferedImage original = ImageIO.read(sourceFile);
            if (original == null) return null;

            // Redimensionamento
            BufferedImage resized = resizePreserveAspect(original, MAX_DIM, MAX_DIM);

            // Grava a imagem em JPEG
            try (OutputStream os = Files.newOutputStream(dest)) {
                writeJpeg(resized, os, 0.85f);
            }

            // Retorno da URI
            URI uri = dest.toAbsolutePath().toUri();
            return uri.toString();

        } catch (Exception ex) {
            ex.printStackTrace();
            return null;
        }
    }

    // Remove arquivo local dentro da pasta /imagens/
    public static boolean deleteIfLocal(String uriString) {
        if (uriString == null || uriString.isBlank()) return true;

        try {
            URI uri = new URI(uriString);

            // Ignora se não for um arquivo local
            if (!"file".equals(uri.getScheme())) return true;

            Path path = Path.of(uri);
            Path imagesDir = Path.of(IMAGES_DIR).toAbsolutePath().normalize();
            Path abs = path.toAbsolutePath().normalize();

            // Confirma que o arquivo pertence à pasta de imagens
            if (!abs.startsWith(imagesDir)) return true;

            // Deleta se existir
            Files.deleteIfExists(abs);
            return true;

        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // ----- Utilidades internas -----

    // Redimensiona mantendo proporção
    private static BufferedImage resizePreserveAspect(BufferedImage src, int maxW, int maxH) {
        int w = src.getWidth();
        int h = src.getHeight();
        if (w <= maxW && h <= maxH) return src;

        double scale = Math.min((double) maxW / w, (double) maxH / h);
        int nw = (int) Math.round(w * scale);
        int nh = (int) Math.round(h * scale);

        java.awt.Image tmp = src.getScaledInstance(nw, nh, java.awt.Image.SCALE_SMOOTH);

        BufferedImage dst = new BufferedImage(nw, nh, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = dst.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BICUBIC);
        g2.drawImage(tmp, 0, 0, null);
        g2.dispose();

        return dst;
    }

    // Grava JPEG com compressão
    private static void writeJpeg(BufferedImage img, OutputStream os, float quality) throws IOException {
        Iterator<ImageWriter> writers = ImageIO.getImageWritersByFormatName("jpg");
        ImageWriter writer = writers.hasNext() ? writers.next() : null;

        // Caso não encontre writer específico
        if (writer == null) {
            ImageIO.write(img, "jpg", os);
            return;
        }

        try (ImageOutputStream ios = ImageIO.createImageOutputStream(os)) {
            writer.setOutput(ios);
            ImageWriteParam param = writer.getDefaultWriteParam();

            // Configuração de compressão
            if (param.canWriteCompressed()) {
                param.setCompressionMode(ImageWriteParam.MODE_EXPLICIT);
                param.setCompressionQuality(quality);
            }

            writer.write(null, new IIOImage(img, null, null), param);

        } finally {
            writer.dispose();
        }
    }
}