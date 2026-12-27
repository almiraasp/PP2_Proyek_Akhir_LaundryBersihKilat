/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.PengambilanDao;
import laundry.model.Pengambilan;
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

public class PengambilanDaoImpl implements PengambilanDao {
    private static final String KOLOM = "id_pengambilan, id_transaksi, id_pengguna, tgl_ambil, nama_pengambil, catatan";

    private static Pengambilan map(ResultSet rs) throws SQLException {
        Pengambilan p = new Pengambilan();
        p.setId(rs.getInt("id_pengambilan"));
        p.setIdTransaksi(rs.getInt("id_transaksi"));
        p.setIdPengguna(rs.getInt("id_pengguna"));
        p.setTglAmbil(ldt(rs, "tgl_ambil"));
        p.setNamaPengambil(rs.getString("nama_pengambil"));
        p.setCatatan(rs.getString("catatan"));
        return p;
    }

    @Override
    public Integer insert(Connection c, Pengambilan p) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, "INSERT INTO pengambilan (id_transaksi, id_pengguna, tgl_ambil, "
                + "nama_pengambil, catatan) VALUES (?,?,?,?,?)")) {
            ps.setInt(1, p.getIdTransaksi());
            ps.setInt(2, p.getIdPengguna());
            ps.setTimestamp(3, ts(p.getTglAmbil()));
            ps.setString(4, p.getNamaPengambil());
            setStringOrNull(ps, 5, p.getCatatan());
            return insertDapatId(ps);
        }
    }

    @Override
    public Optional<Pengambilan> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pengambilan WHERE id_pengambilan=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Pengambilan> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pengambilan ORDER BY tgl_ambil");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, PengambilanDaoImpl::map);
        }
    }

    @Override
    public Optional<Pengambilan> findByTransaksi(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pengambilan WHERE id_transaksi=?")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public boolean existsByTransaksi(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pengambilan WHERE id_transaksi=?")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public List<Pengambilan> findByRentang(Connection c, LocalDate dari, LocalDate sampai) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM
                + " FROM pengambilan WHERE tgl_ambil >= ? AND tgl_ambil < ? ORDER BY tgl_ambil")) {
            ps.setTimestamp(1, Timestamp.valueOf(dari.atStartOfDay()));
            ps.setTimestamp(2, Timestamp.valueOf(sampai.plusDays(1).atStartOfDay()));
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, PengambilanDaoImpl::map); }
        }
    }
}
