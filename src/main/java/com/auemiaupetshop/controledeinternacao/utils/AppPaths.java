package com.auemiaupetshop.controledeinternacao.utils;

import java.io.File;

public final class AppPaths {

    private static final String BASE_DIR =
            System.getenv("ProgramData") + File.separator +
                    "AuEMiau" + File.separator +
                    "ControleInternacao";

    public static final String DB_PATH =
            BASE_DIR + File.separator + "banco.db";

    public static final String IMAGENS_DIR =
            BASE_DIR + File.separator + "imagens";

    static {
        new File(BASE_DIR).mkdirs();
        new File(IMAGENS_DIR).mkdirs();
    }

    private AppPaths() {}
}