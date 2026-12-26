/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao.impl;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */


/** Fungsi bantu JDBC bersama seluruh DaoImpl. */
final class JdbcSupport {
    private JdbcSupport() {}

    /** Pola LIKE aman: karakter % _ \ pada input pengguna di-escape. */
    static String like(String keyword) {
        String k = keyword == null ? "" : keyword.trim();
        return "%" + k.replace("\\", "\\\\").replace("%", "\\%").replace("_", "\\_") + "%";
    }

    static boolean kosong(String s) { return s == null || s.trim().isEmpty(); }

    static Timestamp ts(LocalDateTime t) { return t == null ? null : Timestamp.valueOf(t); }

    static LocalDateTime ldt(ResultSet rs, String kolom) throws SQLException {
        Timestamp t = rs.getTimestamp(kolom);
        return t == null ? null : t.toLocalDateTime();
    }

    static LocalDate ld(ResultSet rs, String kolom) throws SQLException {
        java.sql.Date d = rs.getDate(kolom);
        return d == null ? null : d.toLocalDate();
    }

    static void setStringOrNull(PreparedStatement ps, int idx, String v) throws SQLException {
        if (v == null) ps.setNull(idx, Types.VARCHAR); else ps.setString(idx, v);
    }

    /** Menjalankan INSERT dan mengembalikan id auto-increment. */
    static int insertDapatId(PreparedStatement ps) throws SQLException {
        ps.executeUpdate();
        try (ResultSet k = ps.getGeneratedKeys()) {
            if (k.next()) return k.getInt(1);
        }
        throw new SQLException("ID hasil insert tidak tersedia");
    }

    static PreparedStatement prepInsert(java.sql.Connection c, String sql) throws SQLException {
        return c.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
    }

    static <T> List<T> kumpulkan(ResultSet rs, RowMapper<T> m) throws SQLException {
        List<T> hasil = new ArrayList<>();
        while (rs.next()) hasil.add(m.map(rs));
        return hasil;
    }

    @FunctionalInterface
    interface RowMapper<T> { T map(ResultSet rs) throws SQLException; }
}
