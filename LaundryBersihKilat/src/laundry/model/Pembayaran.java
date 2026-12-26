/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author MyBook Hype AMD
 */

public class Pembayaran {
    private int id;
    private int idTransaksi;
    private int idPengguna;
    private LocalDateTime tglBayar;
    private Tahap tahap;
    private Metode metode;
    private BigDecimal jumlah;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public LocalDateTime getTglBayar() { return tglBayar; }
    public void setTglBayar(LocalDateTime tglBayar) { this.tglBayar = tglBayar; }
    public Tahap getTahap() { return tahap; }
    public void setTahap(Tahap tahap) { this.tahap = tahap; }
    public Metode getMetode() { return metode; }
    public void setMetode(Metode metode) { this.metode = metode; }
    public BigDecimal getJumlah() { return jumlah; }
    public void setJumlah(BigDecimal jumlah) { this.jumlah = jumlah; }
}
