/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 *
 * @author MyBook Hype AMD
 */

/** Membaca db.properties (di folder kerja) dan membuka koneksi JDBC. */
public final class DbConfig {
    private static final String FILE = "db.properties";
    private static Properties props;

    private DbConfig() {}

    public static synchronized void init() {
        if (props != null) return;
        Path f = Paths.get(FILE);
        if (!Files.exists(f)) {
            throw new IllegalStateException("File db.properties tidak ditemukan di "
                    + f.toAbsolutePath().getParent()
                    + ". Salin db.properties.example menjadi db.properties lalu atur working directory ke folder proyek.");
        }
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(f)) {
            p.load(in);
        } catch (IOException e) {
            throw new IllegalStateException("Gagal membaca db.properties", e);
        }
        if (p.getProperty("db.url", "").trim().isEmpty() || p.getProperty("db.user") == null) {
            throw new IllegalStateException("db.properties belum lengkap (db.url dan db.user wajib).");
        }
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("Driver MySQL tidak ditemukan. Tambahkan mysql-connector-j-8.x.jar ke Libraries proyek.", e);
        }
        int timeoutMs = Integer.parseInt(p.getProperty("db.connectTimeoutMs", "5000").trim());
        DriverManager.setLoginTimeout(Math.max(1, timeoutMs / 1000));
        props = p;
    }

    public static Connection getConnection() throws SQLException {
        init();
        return DriverManager.getConnection(
                props.getProperty("db.url").trim(),
                props.getProperty("db.user").trim(),
                props.getProperty("db.password", "")
        );
    }
}