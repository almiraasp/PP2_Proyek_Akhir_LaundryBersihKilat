/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao;

import laundry.model.DetailTransaksi;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */

public interface DetailTransaksiDao extends BaseDao<DetailTransaksi, Integer> {
    void insertBatch(Connection c, List<DetailTransaksi> details) throws SQLException;
    List<DetailTransaksi> findByTransaksi(Connection c, int idTransaksi) throws SQLException;
}
