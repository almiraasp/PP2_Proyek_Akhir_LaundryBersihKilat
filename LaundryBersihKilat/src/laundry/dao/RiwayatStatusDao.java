/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao;

import laundry.model.RiwayatStatus;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */


public interface RiwayatStatusDao extends BaseDao<RiwayatStatus, Integer> {
    List<RiwayatStatus> findByTransaksi(Connection c, int idTransaksi) throws SQLException;
    Optional<RiwayatStatus> findTerakhir(Connection c, int idTransaksi) throws SQLException;
}

