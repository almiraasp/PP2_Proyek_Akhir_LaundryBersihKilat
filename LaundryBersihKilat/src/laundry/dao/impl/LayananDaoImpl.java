package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.LayananDao;
import laundry.model.JenisLayanan;
import laundry.model.Kecepatan;
import laundry.model.Layanan;
import laundry.model.LayananKiloan;
import laundry.model.LayananSatuan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public class LayananDaoImpl implements LayananDao {
    private static final String KOLOM =
            "id_layanan, kode, nama, jenis, kecepatan, tarif, faktor_kecepatan, minimum_kg, estimasi_hari, aktif";

    private static Layanan map(ResultSet rs) throws SQLException {
        Kecepatan kec = Kecepatan.valueOf(rs.getString("kecepatan"));
        Layanan l;
        if ("KILOAN".equals(rs.getString("jenis"))) {
            l = new LayananKiloan(rs.getString("kode"), rs.getString("nama"), rs.getBigDecimal("tarif"),
                    kec, rs.getBigDecimal("faktor_kecepatan"), rs.getBigDecimal("minimum_kg"));
        } else {
            l = new LayananSatuan(rs.getString("kode"), rs.getString("nama"), rs.getBigDecimal("tarif"),
                    kec, rs.getBigDecimal("faktor_kecepatan"));
        }
        l.setId(rs.getInt("id_layanan"));
        l.setEstimasiHari(rs.getInt("estimasi_hari"));
        l.setAktif(rs.getBoolean("aktif"));
        return l;
    }

    private static java.math.BigDecimal minimumKg(Layanan l) {
        return l instanceof LayananKiloan ? ((LayananKiloan) l).getMinimumKg() : java.math.BigDecimal.ONE;
    }

    @Override
    public Integer insert(Connection c, Layanan l) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, "INSERT INTO layanan (kode, nama, jenis, kecepatan, tarif, "
                + "faktor_kecepatan, minimum_kg, estimasi_hari, aktif) VALUES (?,?,?,?,?,?,?,?,?)")) {
            ps.setString(1, l.getKode());
            ps.setString(2, l.getNama());
            ps.setString(3, l.getJenis().name());
            ps.setString(4, l.getKecepatan().name());
            ps.setBigDecimal(5, l.getTarif());
            ps.setBigDecimal(6, l.getFaktorKecepatan());
            ps.setBigDecimal(7, minimumKg(l));
            ps.setInt(8, l.getEstimasiHari());
            ps.setBoolean(9, l.isAktif());
            return insertDapatId(ps);
        }
    }

    @Override
    public boolean update(Connection c, Layanan l) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE layanan SET kode=?, nama=?, jenis=?, kecepatan=?, tarif=?, "
                + "faktor_kecepatan=?, minimum_kg=?, estimasi_hari=?, aktif=? WHERE id_layanan=?")) {
            ps.setString(1, l.getKode());
            ps.setString(2, l.getNama());
            ps.setString(3, l.getJenis().name());
            ps.setString(4, l.getKecepatan().name());
            ps.setBigDecimal(5, l.getTarif());
            ps.setBigDecimal(6, l.getFaktorKecepatan());
            ps.setBigDecimal(7, minimumKg(l));
            ps.setInt(8, l.getEstimasiHari());
            ps.setBoolean(9, l.isAktif());
            ps.setInt(10, l.getId());
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public boolean deleteById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("DELETE FROM layanan WHERE id_layanan=?")) {
            ps.setInt(1, id);
            return ps.executeUpdate() > 0;
        }
    }

    @Override
    public Optional<Layanan> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM layanan WHERE id_layanan=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Layanan> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM layanan ORDER BY jenis, kode");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, LayananDaoImpl::map);
        }
    }

    @Override
    public Optional<Layanan> findByKode(Connection c, String kode) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM layanan WHERE kode=?")) {
            ps.setString(1, kode);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<Layanan> findAktif(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT " + KOLOM + " FROM layanan WHERE aktif=1 ORDER BY jenis, kode");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, LayananDaoImpl::map);
        }
    }

    @Override
    public List<Layanan> search(Connection c, String keyword, JenisLayanan jenis) throws SQLException {
        String sql = "SELECT " + KOLOM + " FROM layanan WHERE (kode LIKE ? OR nama LIKE ?)"
                + (jenis != null ? " AND jenis=?" : "") + " ORDER BY jenis, kode";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ps.setString(1, like(keyword));
            ps.setString(2, like(keyword));
            if (jenis != null) ps.setString(3, jenis.name());
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, LayananDaoImpl::map); }
        }
    }

    @Override
    public boolean existsByKode(Connection c, String kode, Integer excludeId) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("SELECT 1 FROM layanan WHERE kode=? AND id_layanan<>?")) {
            ps.setString(1, kode);
            ps.setInt(2, excludeId == null ? -1 : excludeId);
            try (ResultSet rs = ps.executeQuery()) { return rs.next(); }
        }
    }

    @Override
    public boolean setAktif(Connection c, int id, boolean aktif) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement("UPDATE layanan SET aktif=? WHERE id_layanan=?")) {
            ps.setBoolean(1, aktif);
            ps.setInt(2, id);
            return ps.executeUpdate() > 0;
        }
    }
}
