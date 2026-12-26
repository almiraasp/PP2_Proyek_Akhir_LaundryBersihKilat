/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */

/** Header nota. KOMPOSISI: memiliki daftar DetailTransaksi. */
public class Transaksi {
    private int id;
    private String noNota;
    private int idPelanggan;
    private String namaPelanggan;
    private String teleponPelanggan;
    private int idPengguna;
    private LocalDateTime tglMasuk;
    private LocalDate tglEstimasi;
    private StatusCucian status = StatusCucian.DITERIMA;
    private BigDecimal total = BigDecimal.ZERO;
    private BigDecimal totalDibayar = BigDecimal.ZERO;
    private String catatan;
    private final List<DetailTransaksi> details = new ArrayList<>();

    /** Total hanya bertambah lewat penambahan detail (menjaga konsistensi). */
    public void tambahDetail(DetailTransaksi d) {
        details.add(d);
        total = total.add(d.getSubtotal());
    }

    public BigDecimal sisa() { return total.subtract(totalDibayar).max(BigDecimal.ZERO); }
    public boolean lunas() { return totalDibayar.compareTo(total) >= 0; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getNoNota() { return noNota; }
    public void setNoNota(String noNota) { this.noNota = noNota; }
    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public String getNamaPelanggan() { return namaPelanggan; }
    public void setNamaPelanggan(String namaPelanggan) { this.namaPelanggan = namaPelanggan; }
    public String getTeleponPelanggan() { return teleponPelanggan; }
    public void setTeleponPelanggan(String t) { this.teleponPelanggan = t; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public LocalDateTime getTglMasuk() { return tglMasuk; }
    public void setTglMasuk(LocalDateTime tglMasuk) { this.tglMasuk = tglMasuk; }
    public LocalDate getTglEstimasi() { return tglEstimasi; }
    public void setTglEstimasi(LocalDate tglEstimasi) { this.tglEstimasi = tglEstimasi; }
    public StatusCucian getStatus() { return status; }
    public void setStatus(StatusCucian status) { this.status = status; }
    public BigDecimal getTotal() { return total; }
    public void setTotal(BigDecimal total) { this.total = total; }
    public BigDecimal getTotalDibayar() { return totalDibayar; }
    public void setTotalDibayar(BigDecimal totalDibayar) { this.totalDibayar = totalDibayar; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
    public List<DetailTransaksi> getDetails() { return details; }
}
