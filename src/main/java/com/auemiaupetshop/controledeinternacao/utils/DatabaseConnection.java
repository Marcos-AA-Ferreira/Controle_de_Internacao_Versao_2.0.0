package com.auemiaupetshop.controledeinternacao.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static Connection connection;

    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                String url = "jdbc:sqlite:" + AppPaths.DB_PATH;
                connection = DriverManager.getConnection(url);
                System.out.println("✅ Banco em: " + AppPaths.DB_PATH);
            }
        } catch (SQLException e) {
            System.err.println("❌ Erro ao conectar ao banco: " + e.getMessage());
        }
        return connection;
    }
}