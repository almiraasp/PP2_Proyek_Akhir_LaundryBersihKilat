package laundry.dao;

import laundry.model.JenisLayanan;
import laundry.model.Layanan;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface LayananDao extends CrudDao<Layanan, Integer> {
    Optional<Layanan> findByKode(Connection c, String kode) throws SQLException;
    List<Layanan> findAktif(Connection c) throws SQLException;

    List<Layanan> search(Connection c, String keyword, JenisLayanan jenis) throws SQLException;
    boolean existsByKode(Connection c, String kode, Integer excludeId) throws SQLException;
    boolean setAktif(Connection c, int id, boolean aktif) throws SQLException;
}
