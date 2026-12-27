package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.PelangganDao;
import laundry.model.Pelanggan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PelangganDaoImpl implements PelangganDao {
    private static final String KOLOM = "id_pelanggan, nama, telepon, alamat";

    private static Pelanggan map(ResultSet rs) throws SQLException {
        Pelanggan p = new Pelanggan();
        p.setId(rs.getInt("id_pelanggan"));
        p.setNama(rs.getString("nama"));
        p.setTelepon(rs.getString("telepon"));
        p.setAlamat(rs.getString("alamat"));
        return p;
    }

    @Override
    public Integer insert(Connection c, Pelanggan p) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, "INSERT INTO pelanggan (nama, telepon, alamat) VALUES (?,?,?)")) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getTelepon());
            setStringOrNull(ps, 3, p.getAlamat());
            return insertDapatId(ps);
        }
    }

    @Override
    public boolean update(Connection c, Pelanggan p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE pelanggan SET nama=?, telepon=?, alamat=? WHERE id_pelanggan=?")) {
            ps.setString(1, p.getNama());
            ps.setString(2, p.getTelepon());
            setStringOrNull(ps, 3, p.getAlamat());
            ps.setInt(4, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pelanggan WHERE id_pelanggan=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Pelanggan> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pelanggan WHERE id_pelanggan=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Pelanggan> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pelanggan ORDER BY nama");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, PelangganDaoImpl::map);
        }
    }

    @Override
    public Optional<Pelanggan> findByTelepon(Connection c, String telepon) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pelanggan WHERE telepon=?")) {
            ps.setString(1, telepon);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public boolean existsByTelepon(Connection c, String telepon, Integer excludeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pelanggan WHERE telepon=? AND id_pelanggan<>?")) {
            ps.setString(1, telepon);
            ps.setInt(2, excludeId == null ? -1 : excludeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public List<Pelanggan> search(Connection c, String keyword) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM
                + " FROM pelanggan WHERE nama LIKE ? OR telepon LIKE ? ORDER BY nama")) {
            ps.setString(1, like(keyword));
            ps.setString(2, like(keyword));
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, PelangganDaoImpl::map); }
        }
    }

    @Override
    public boolean hasTransaksi(Connection c, int idPelanggan) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM transaksi WHERE id_pelanggan=? LIMIT 1")) {
            ps.setInt(1, idPelanggan);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }
}
