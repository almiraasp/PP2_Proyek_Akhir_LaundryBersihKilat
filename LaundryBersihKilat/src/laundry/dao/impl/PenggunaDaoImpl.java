package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.PenggunaDao;
import laundry.model.Pengguna;
import laundry.model.Peran;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class PenggunaDaoImpl implements PenggunaDao {
    private static final String KOLOM = "id_pengguna, username, password_hash, nama_lengkap, peran, aktif";

    private static Pengguna map(ResultSet rs) throws SQLException {
        Pengguna p = new Pengguna();
        p.setId(rs.getInt("id_pengguna"));
        p.setUsername(rs.getString("username"));
        p.setPasswordHash(rs.getString("password_hash"));
        p.setNamaLengkap(rs.getString("nama_lengkap"));
        p.setPeran(Peran.valueOf(rs.getString("peran")));
        p.setAktif(rs.getBoolean("aktif"));
        return p;
    }

    @Override
    public Integer insert(Connection c, Pengguna p) throws SQLException {
        try (PreparedStatement ps = prepInsert(c,
                "INSERT INTO pengguna (username, password_hash, nama_lengkap, peran, aktif) VALUES (?,?,?,?,?)")) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getPasswordHash());
            ps.setString(3, p.getNamaLengkap());
            ps.setString(4, p.getPeran().name());
            ps.setBoolean(5, p.isAktif());
            return insertDapatId(ps);
        }
    }

    @Override
    public boolean update(Connection c, Pengguna p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(
                "UPDATE pengguna SET username=?, nama_lengkap=?, peran=?, aktif=? WHERE id_pengguna=?")) {
            ps.setString(1, p.getUsername());
            ps.setString(2, p.getNamaLengkap());
            ps.setString(3, p.getPeran().name());
            ps.setBoolean(4, p.isAktif());
            ps.setInt(5, p.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean updatePassword(Connection c, int id, String passwordHash) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE pengguna SET password_hash=? WHERE id_pengguna=?")) {
            ps.setString(1, passwordHash);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM pengguna WHERE id_pengguna=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Pengguna> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pengguna WHERE id_pengguna=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Pengguna> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pengguna ORDER BY username");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, PenggunaDaoImpl::map);
        }
    }

    @Override
    public Optional<Pengguna> findByUsername(Connection c, String username) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM pengguna WHERE username=?")) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public boolean existsByUsername(Connection c, String username, Integer excludeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM pengguna WHERE username=? AND id_pengguna<>?")) {
            ps.setString(1, username);
            ps.setInt(2, excludeId == null ? -1 : excludeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public List<Pengguna> search(Connection c, String keyword) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM
                + " FROM pengguna WHERE username LIKE ? OR nama_lengkap LIKE ? ORDER BY username")) {
            ps.setString(1, like(keyword));
            ps.setString(2, like(keyword));
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, PenggunaDaoImpl::map); }
        }
    }

    @Override
    public boolean setAktif(Connection c, int id, boolean aktif) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE pengguna SET aktif=? WHERE id_pengguna=?")) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}
