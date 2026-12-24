/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.util;

import laundry.config.DbConfig;
import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author MyBook Hype AMD
 */

/** Pembuka koneksi dan pengatur transaksi. DAO tidak pernah membuka/menutup koneksi sendiri. */
public final class Db {
    private Db() {}

    /** Satu operasi (baca-saja atau satu perintah). Koneksi selalu ditutup. */
    public static <T> T execute(SqlFunction<T> work) {
        try (Connection c = DbConfig.getConnection()) {
            return work.apply(c);
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    /** Satu transaksi DB: commit bila sukses, rollback bila ada exception apa pun. */
    public static <T> T executeTx(SqlFunction<T> work) {
        try (Connection c = DbConfig.getConnection()) {
            c.setAutoCommit(false);
            try {
                T hasil = work.apply(c);
                c.commit();
                return hasil;
            } catch (SQLException e) {
                rollback(c);
                throw translate(e);
            } catch (RuntimeException e) {
                rollback(c);
                throw e;
            }
        } catch (SQLException e) {
            throw translate(e);
        }
    }

    private static void rollback(Connection c) {
        try { c.rollback(); } catch (SQLException ignored) { }
    }

    static RuntimeException translate(SQLException e) {
        int code = e.getErrorCode();
        if (code == 1062) return new IllegalArgumentException("Data sudah ada (duplikat). Periksa kembali isian Anda.", e);
        if (code == 1451 || code == 1452) return new IllegalStateException("Data masih terkait dengan data lain sehingga tidak dapat diproses.", e);
        if (code == 1406) return new IllegalArgumentException("Salah satu isian terlalu panjang.", e);
        String sqlState = e.getSQLState() == null ? "" : e.getSQLState();
        if (sqlState.startsWith("08") || (e.getMessage() != null && e.getMessage().contains("Communications link failure"))) {
            return new RuntimeException("Database tidak dapat diakses. Pastikan MySQL (Laragon) aktif.", e);
        }
        return new RuntimeException("Terjadi kesalahan database: " + e.getMessage(), e);
    }
}