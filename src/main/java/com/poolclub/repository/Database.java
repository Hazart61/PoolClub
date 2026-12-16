package com.poolclub.repository;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public final class Database {
    private static final String URL = "jdbc:sqlite:data/poolclub.db";

    private Database() {
    }

    public static Connection open() throws SQLException {
        try {
            Files.createDirectories(Path.of("data"));
        } catch (IOException e) {
            throw new SQLException(e);
        }
        Connection c = DriverManager.getConnection(URL);
        try (Statement s = c.createStatement()) {
            s.execute("PRAGMA foreign_keys=ON");
        }
        return c;
    }

    public static void initialize() {
        String sql;
        try (InputStream in = Database.class.getResourceAsStream("/schema.sql")) {
            if (in == null) throw new IllegalStateException("schema.sql not found");
            sql = new String(in.readAllBytes());
        } catch (Exception e) {
            throw new RuntimeException(e);
        }
        try (Connection c = open(); Statement s = c.createStatement()) {
            for (String q : sql.split(";")) if (!q.isBlank()) s.execute(q);
        } catch (SQLException e) {
            throw new RuntimeException(e);
        }
    }
}