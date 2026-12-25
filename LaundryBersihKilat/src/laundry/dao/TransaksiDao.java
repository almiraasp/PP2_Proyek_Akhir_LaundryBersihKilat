/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao;

import laundry.model.StatusCucian;
import laundry.model.Transaksi;
import laundry.model.dto.TransaksiRingkas;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

public interface TransaksiDao extends BaseDao<Transaksi, Integer> {
    Optional<Transaksi> findByNoNota(Connection c, String noNota) throws SQLException;
    /** Mengunci baris (SELECT ... FOR UPDATE); hanya bermakna di dalam transaksi DB. */
    Optional<Transaksi> findByIdForUpdate(Connection c, int id) throws SQLException;
    /** Nomor nota terbesar dengan prefix tertentu, atau null. */
    String maxNotaDenganPrefix(Connection c, String prefix) throws SQLException;
    /** Optimistic: hanya berhasil bila status saat ini masih sama dengan lama. */
    boolean updateStatus(Connection c, int id, StatusCucian lama, StatusCucian baru) throws SQLException;
    boolean addTotalDibayar(Connection c, int id, BigDecimal tambahan) throws SQLException;
    /** Semua parameter boleh null/kosong. Pencarian dikerjakan di SQL (F5). */
    List<TransaksiRingkas> search(Connection c, String keyword, StatusCucian status,
                                  LocalDate dari, LocalDate sampai) throws SQLException;
    List<TransaksiRingkas> findBelumDiambil(Connection c) throws SQLException;
    Map<StatusCucian, Integer> countGroupByStatus(Connection c) throws SQLException;
}
