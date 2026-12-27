/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.RiwayatStatusDao;
import laundry.model.RiwayatStatus;
import laundry.model.StatusCucian;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

public class RiwayatStatusDaoImpl implements RiwayatStatusDao {
    private static final String SELECT =
            "SELECT r.id_riwayat, r.id_transaksi, r.status_lama, r.status_baru, r.waktu, r.id_pengguna, "
            + "u.nama_lengkap, r.catatan FROM riwayat_status r JOIN pengguna u ON u.id_pengguna = r.id_pengguna ";

    private static RiwayatStatus map(ResultSet rs) throws SQLException {
        RiwayatStatus r = new RiwayatStatus();
        r.setId(rs.getInt("id_riwayat"));
        r.setIdTransaksi(rs.getInt("id_transaksi"));
        String lama = rs.getString("status_lama");
        r.setStatusLama(lama == null ? null : StatusCucian.valueOf(lama));
        r.setStatusBaru(StatusCucian.valueOf(rs.getString("status_baru")));
        r.setWaktu(ldt(rs, "waktu"));
        r.setIdPengguna(rs.getInt("id_pengguna"));
        r.setNamaPengguna(rs.getString("nama_lengkap"));
        r.setCatatan(rs.getString("catatan"));
        return r;
    }

    @Override
    public Integer insert(Connection c, RiwayatStatus r) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, "INSERT INTO riwayat_status (id_transaksi, status_lama, status_baru, "
                + "waktu, id_pengguna, catatan) VALUES (?,?,?,?,?,?)")) {
            ps.setInt(1, r.getIdTransaksi());
            if (r.getStatusLama() == null) ps.setNull(2, Types.VARCHAR); else ps.setString(2, r.getStatusLama().name());
            ps.setString(3, r.getStatusBaru().name());
            ps.setTimestamp(4, ts(r.getWaktu()));
            ps.setInt(5, r.getIdPengguna());
            setStringOrNull(ps, 6, r.getCatatan());
            return insertDapatId(ps);
        }
    }

    @Override
    public Optional<RiwayatStatus> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE r.id_riwayat=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<RiwayatStatus> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY r.id_riwayat");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, RiwayatStatusDaoImpl::map);
        }
    }

    @Override
    public List<RiwayatStatus> findByTransaksi(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE r.id_transaksi=? ORDER BY r.waktu, r.id_riwayat")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, RiwayatStatusDaoImpl::map); }
        }
    }

    @Override
    public Optional<RiwayatStatus> findTerakhir(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE r.id_transaksi=? ORDER BY r.waktu DESC, r.id_riwayat DESC LIMIT 1")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }
}
