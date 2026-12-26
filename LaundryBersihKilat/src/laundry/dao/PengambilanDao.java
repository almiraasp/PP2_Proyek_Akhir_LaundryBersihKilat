/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao;

import laundry.model.Pengambilan;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */


public interface PengambilanDao extends BaseDao<Pengambilan, Integer> {
    Optional<Pengambilan> findByTransaksi(Connection c, int idTransaksi) throws SQLException;
    boolean existsByTransaksi(Connection c, int idTransaksi) throws SQLException;
    List<Pengambilan> findByRentang(Connection c, LocalDate dari, LocalDate sampai) throws SQLException;
}
