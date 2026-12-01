package com.eventos.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class ConnectionFactory {

    private static final String URL =
            System.getProperty("db.url", "jdbc:h2:./data/eventos-esports;AUTO_SERVER=TRUE");
    private static final String USER = System.getProperty("db.user", "sa");
    private static final String PASSWORD = System.getProperty("db.password", "");

    private ConnectionFactory() {
    }

    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (SQLException e) {
            throw new RuntimeException("Falha ao conectar ao banco de dados.", e);
        }
    }
}
