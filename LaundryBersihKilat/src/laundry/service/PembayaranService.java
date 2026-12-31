/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service;

import laundry.model.Metode;
import laundry.model.Pembayaran;
import laundry.model.Tahap;
import java.math.BigDecimal;    
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */

public interface PembayaranService {
    /** Proses 3 - Pembayaran mandiri (tahap ditentukan otomatis dari status nota). */
    Pembayaran catat(int idTransaksi, BigDecimal jumlah, Metode metode);
    /** Varian yang dipakai di dalam transaksi DB milik proses lain (penerimaan / pengambilan). */
    Pembayaran catat(Connection c, int idTransaksi, BigDecimal jumlah, Metode metode, Tahap tahap) throws SQLException;
    List<Pembayaran> riwayat(int idTransaksi);
    boolean lunas(int idTransaksi);
}
