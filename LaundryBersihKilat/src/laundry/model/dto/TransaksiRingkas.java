/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model.dto;

import laundry.model.StatusCucian;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 *
 * @author MyBook Hype AMD
 */


/** Baris ringkas untuk tabel pencarian/laporan (hasil JOIN transaksi + pelanggan). */
public final class TransaksiRingkas {
    public final int idTransaksi;
    public final String noNota;
    public final String namaPelanggan;
    public final String telepon;
    public final LocalDateTime tglMasuk;
    public final LocalDate tglEstimasi;
    public final StatusCucian status;
    public final BigDecimal total;
    public final BigDecimal totalDibayar;

    public TransaksiRingkas(int idTransaksi, String noNota, String namaPelanggan, String telepon,
                            LocalDateTime tglMasuk, LocalDate tglEstimasi, StatusCucian status,
                            BigDecimal total, BigDecimal totalDibayar) {
        this.idTransaksi = idTransaksi;
        this.noNota = noNota;
        this.namaPelanggan = namaPelanggan;
        this.telepon = telepon;
        this.tglMasuk = tglMasuk;
        this.tglEstimasi = tglEstimasi;
        this.status = status;
        this.total = total;
        this.totalDibayar = totalDibayar;
    }

    public BigDecimal sisa() { return total.subtract(totalDibayar).max(BigDecimal.ZERO); }
}
