/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao;

import laundry.model.Pembayaran;
import laundry.model.dto.LaporanPendapatanRow;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */


public interface PembayaranDao extends BaseDao<Pembayaran, Integer> {
    List<Pembayaran> findByTransaksi(Connection c, int idTransaksi) throws SQLException;
    BigDecimal sumByTransaksi(Connection c, int idTransaksi) throws SQLException;
    BigDecimal sumPendapatan(Connection c, LocalDate dari, LocalDate sampai) throws SQLException;
    List<LaporanPendapatanRow> laporanPendapatan(Connection c, LocalDate dari, LocalDate sampai) throws SQLException;
}

