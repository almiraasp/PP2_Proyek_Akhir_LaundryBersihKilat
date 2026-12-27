/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.PembayaranDao;
import laundry.model.Metode;
import laundry.model.Pembayaran;
import laundry.model.Tahap;
import laundry.model.dto.LaporanPendapatanRow;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

public class PembayaranDaoImpl implements PembayaranDao {
    private static final String KOLOM = "id_pembayaran, id_transaksi, id_pengguna, tgl_bayar, tahap, metode, jumlah";

    private static Pembayaran map(ResultSet rs) throws SQLException {
        Pembayaran p = new Pembayaran();
        p.setId(rs.getInt("id_pembayaran"));
        p.setIdTransaksi(rs.getInt("id_transaksi"));
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setTglBayar(ldt(rs, "tgl_bayar"));
        p.setTahap(Tahap.valueOf(rs.getString("tahap")));
        p.setMetode(Metode.valueOf(rs.getString("metode")));
        p.setJumlah(rs.getBigDecimal("jumlah"));
        return p;
    }

    @Override
    public Integer insert(Connection c, Pembayaran p) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, "INSERT INTO pembayaran (id_transaksi, id_pengguna, tgl_bayar, tahap, "
                + "metode, jumlah) VALUES (?,?,?,?,?,?)")) {
            ps.setInt(1, p.getIdTransaksi());
            ps.setInt(2, p.getIdPengguna());
            ps.setTimestamp(3, ts(p.getTglBayar()));
            ps.setString(4, p.getTahap().name());
            ps.setString(5, p.getMetode().name());
            ps.setBigDecimal(6, p.getJumlah());
            return insertDapatId(ps);
        }
    }

    @Override
    public Optional<Pembayaran> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pembayaran WHERE id_pembayaran=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Pembayaran> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pembayaran ORDER BY tgl_bayar");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, PembayaranDaoImpl::map);
        }
    }

    @Override
    public List<Pembayaran> findByTransaksi(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM
                + " FROM pembayaran WHERE id_transaksi=? ORDER BY tgl_bayar, id_pembayaran")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, PembayaranDaoImpl::map); }
        }
    }

    @Override
    public BigDecimal sumByTransaksi(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT COALESCE(SUM(jumlah),0) FROM pembayaran WHERE id_transaksi=?")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }

    @Override
    public BigDecimal sumPendapatan(Connection c, LocalDate dari, LocalDate sampai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "SELECT COALESCE(SUM(jumlah),0) FROM pembayaran WHERE tgl_bayar >= ? AND tgl_bayar < ?")) {
            ps.setTimestamp(1, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) { rs.next(); return rs.getBigDecimal(1); }
        }
    }

    @Override
    public List<LaporanPendapatanRow> laporanPendapatan(Connection c, LocalDate dari, LocalDate sampai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT b.tgl_bayar, t.no_nota, p.nama, b.tahap, b.metode, b.jumlah "
                + "FROM pembayaran b JOIN transaksi t ON t.id_transaksi = b.id_transaksi "
                + "JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan "
                + "WHERE b.tgl_bayar >= ? AND b.tgl_bayar < ? ORDER BY b.tgl_bayar, b.id_pembayaran")) {
            ps.setTimestamp(1, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) {
                return kumpulkan(rs, r -> new LaporanPendapatanRow(ldt(r, "tgl_bayar"), r.getString("no_nota"),
                        r.getString("nama"), Tahap.valueOf(r.getString("tahap")),
                        Metode.valueOf(r.getString("metode")), r.getBigDecimal("jumlah")));
            }
        }
    }
}
