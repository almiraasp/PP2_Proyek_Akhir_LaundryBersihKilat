package laundry.dao;

import laundry.model.Pelanggan;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

public interface PelangganDao extends CrudDao<Pelanggan, Integer> {
    Optional<Pelanggan> findByTelepon(Connection c, String telepon) throws SQLException;
    boolean existsByTelepon(Connection c, String telepon, Integer excludeId) throws SQLException;
    List<Pelanggan> search(Connection c, String keyword) throws SQLException;
    boolean hasTransaksi(Connection c, int idPelanggan) throws SQLException;
}
