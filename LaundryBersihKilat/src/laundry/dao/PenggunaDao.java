package laundry.dao;

import laundry.model.Pengguna;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PenggunaDao extends CrudDao<Pengguna, Integer> {
    Optional<Pengguna> findByUsername(Connection c, String username) throws SQLException;
    boolean existsByUsername(Connection c, String username, Integer excludeId) throws SQLException;
    List<Pengguna> search(Connection c, String keyword) throws SQLException;
    boolean setAktif(Connection c, int id, boolean aktif) throws SQLException;
    boolean updatePassword(Connection c, int id, String passwordHash) throws SQLException;
}
