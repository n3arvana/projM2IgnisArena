package com.eventos.dao;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Executa o schema.sql na inicialização, criando as tabelas caso
 * ainda não existam (idempotente, graças ao IF NOT EXISTS).
 */
public final class DatabaseInitializer {

    private DatabaseInitializer() {
    }

    public static void inicializar() {
        String script = lerScript();
        try (Connection con = ConnectionFactory.getConnection();
             Statement stmt = con.createStatement()) {
            for (String comando : script.split(";")) {
                if (!comando.isBlank()) {
                    stmt.execute(comando);
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Erro ao inicializar schema do banco.", e);
        }
    }

    private static String lerScript() {
        try (InputStream in = DatabaseInitializer.class.getResourceAsStream("/schema.sql")) {
            if (in == null) {
                throw new IllegalStateException("schema.sql não encontrado no classpath.");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new RuntimeException("Erro ao ler schema.sql.", e);
        }
    }
}
