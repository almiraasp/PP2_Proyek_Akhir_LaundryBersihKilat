/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.TransaksiDao;
import laundry.model.StatusCucian;
import laundry.model.Transaksi;
import laundry.model.dto.TransaksiRingkas;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

public class TransaksiDaoImpl implements TransaksiDao {
    private static final String SELECT_FULL =
            "SELECT t.id_transaksi, t.no_nota, t.id_pelanggan, p.nama AS nama_pelanggan, p.telepon, t.id_pengguna, "
            + "t.tgl_masuk, t.tgl_estimasi, t.status, t.total, t.total_dibayar, t.catatan "
            + "FROM transaksi t JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan ";
    private static final String SELECT_RINGKAS =
            "SELECT t.id_transaksi, t.no_nota, p.nama AS nama_pelanggan, p.telepon, t.tgl_masuk, t.tgl_estimasi, "
            + "t.status, t.total, t.total_dibayar "
            + "FROM transaksi t JOIN pelanggan p ON p.id_pelanggan = t.id_pelanggan ";

    private static Transaksi map(ResultSet rs) throws SQLException {
        Transaksi t = new Transaksi();
        t.setId(rs.getInt("id_transaksi"));
        t.setNoNota(rs.getString("no_nota"));
        t.setIdPelanggan(rs.getInt("id_pelanggan"));
        t.setNamaPelanggan(rs.getString("nama_pelanggan"));
        t.setTeleponPelanggan(rs.getString("telepon"));
        t.setIdPengguna(rs.getInt("id_pengguna"));
        t.setTglMasuk(ldt(rs, "tgl_masuk"));
        t.setTglEstimasi(ld(rs, "tgl_estimasi"));
        t.setStatus(StatusCucian.valueOf(rs.getString("status")));
        t.setTotal(rs.getBigDecimal("total"));
        t.setTotalDibayar(rs.getBigDecimal("total_dibayar"));
        t.setCatatan(rs.getString("catatan"));
        return t;
    }

    private static TransaksiRingkas mapRingkas(ResultSet rs) throws SQLException {
        return new TransaksiRingkas(rs.getInt("id_transaksi"), rs.getString("no_nota"), rs.getString("nama_pelanggan"),
                rs.getString("telepon"), ldt(rs, "tgl_masuk"), ld(rs, "tgl_estimasi"),
                StatusCucian.valueOf(rs.getString("status")), rs.getBigDecimal("total"), rs.getBigDecimal("total_dibayar"));
    }

    @Override
    public Integer insert(Connection c, Transaksi t) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, "INSERT INTO transaksi (no_nota, id_pelanggan, id_pengguna, tgl_masuk, "
                + "tgl_estimasi, status, total, total_dibayar, catatan) VALUES (?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, t.getNoNota());
            ps.setInt(2, t.getIdPelanggan());
            ps.setInt(3, t.getIdPengguna());
            ps.setTimestamp(4, ts(t.getTglMasuk()));
            ps.setDate(5, java.sql.Date.valueOf(t.getTglEstimasi()));
            ps.setString(6, t.getStatus().name());
            ps.setBigDecimal(7, t.getTotal());
            ps.setBigDecimal(8, t.getTotalDibayar());
            setStringOrNull(ps, 9, t.getCatatan());
            return insertDapatId(ps);
        }
    }

    @Override
    public Optional<Transaksi> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_FULL + "WHERE t.id_transaksi=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public Optional<Transaksi> findByIdForUpdate(Connection c, int id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_FULL + "WHERE t.id_transaksi=? FOR UPDATE")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public Optional<Transaksi> findByNoNota(Connection c, String noNota) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_FULL + "WHERE t.no_nota=?")) {
            ps.setString(1, noNota);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Transaksi> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_FULL + "ORDER BY t.tgl_masuk DESC");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, TransaksiDaoImpl::map);
        }
    }

    @Override
    public String maxNotaDenganPrefix(Connection c, String prefix) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT MAX(no_nota) FROM transaksi WHERE no_nota LIKE ?")) {
            ps.setString(1, prefix + "%");
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? rs.getString(1) : null; }
        }
    }

    @Override
    public boolean updateStatus(Connection c, int id, StatusCucian lama, StatusCucian baru) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE transaksi SET status=? WHERE id_transaksi=? AND status=?")) {
            ps.setString(1, baru.name());
            ps.setInt(2, id);
            ps.setString(3, lama.name());
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public boolean addTotalDibayar(Connection c, int id, BigDecimal tambahan) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE transaksi SET total_dibayar = total_dibayar + ? WHERE id_transaksi=?")) {
            ps.setBigDecimal(1, tambahan);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        }
    }

    @Override
    public List<TransaksiRingkas> search(Connection c, String keyword, StatusCucian status,
                                         LocalDate dari, LocalDate sampai) throws SQLException {
        StringBuilder sql = new StringBuilder(SELECT_RINGKAS).append("WHERE 1=1 ");
        List<Object> param = new ArrayList<>();
        if (!kosong(keyword)) {
            sql.append("AND (t.no_nota LIKE ? OR p.nama LIKE ? OR p.telepon LIKE ?) ");
            String k = like(keyword);
            param.add(k); param.add(k); param.add(k);
        }
        if (status != null) { sql.append("AND t.status=? "); param.add(status.name()); }
        if (dari != null) { sql.append("AND t.tgl_masuk >= ? "); param.add(Timestamp.valueOf(dari.atStartOfDay())); }
        if (sampai != null) { sql.append("AND t.tgl_masuk < ? "); param.add(Timestamp.valueOf(sampai.plusDays(1).atStartOfDay())); }
        sql.append("ORDER BY t.tgl_masuk DESC, t.id_transaksi DESC");
        try (PreparedStatement ps = c.prepareStatement(sql.toString())) {
            for (int i = 0; i < param.size(); i++) ps.setObject(i + 1, param.get(i));
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, TransaksiDaoImpl::mapRingkas); }
        }
    }

    @Override
    public List<TransaksiRingkas> findBelumDiambil(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT_RINGKAS
                + "WHERE t.status <> 'DIAMBIL' ORDER BY t.tgl_masuk, t.id_transaksi");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, TransaksiDaoImpl::mapRingkas);
        }
    }

    @Override
    public Map<StatusCucian, Integer> countGroupByStatus(Connection c) throws SQLException {
        Map<StatusCucian, Integer> hasil = new EnumMap<>(StatusCucian.class);
        for (StatusCucian s : StatusCucian.values()) hasil.put(s, 0);
        try (PreparedStatement ps = c.prepareStatement("SELECT status, COUNT(*) AS n FROM transaksi GROUP BY status");
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) hasil.put(StatusCucian.valueOf(rs.getString("status")), rs.getInt("n"));
        }
        return hasil;
    }
}
