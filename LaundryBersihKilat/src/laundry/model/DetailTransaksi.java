/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model;

import java.math.BigDecimal;

/**
 *
 * @author MyBook Hype AMD
 */

public class DetailTransaksi {
    private int id;
    private int idTransaksi;
    private int idLayanan;
    private String kodeLayanan;
    private String namaLayanan;
    private JenisLayanan jenis;
    private BigDecimal beratKg;
    private Integer jumlah;
    private BigDecimal tarif;
    private BigDecimal faktor;
    private BigDecimal subtotal;

    /** Membuat baris detail (snapshot tarif/faktor) dari layanan dan kuantitas yang sudah divalidasi. */
    public static DetailTransaksi dari(Layanan l, BigDecimal kuantitas, BigDecimal subtotal) {
        DetailTransaksi d = new DetailTransaksi();
        d.idLayanan = l.getId();
        d.kodeLayanan = l.getKode();
        d.namaLayanan = l.getNama();
        d.jenis = l.getJenis();
        if (l.getJenis() == JenisLayanan.KILOAN) d.beratKg = kuantitas; else d.jumlah = kuantitas.intValueExact();
        d.tarif = l.getTarif();
        d.faktor = l.getFaktorKecepatan();
        d.subtotal = subtotal;
        return d;
    }

    public BigDecimal getKuantitas() { return jenis == JenisLayanan.KILOAN ? beratKg : BigDecimal.valueOf(jumlah == null ? 0 : jumlah); }
    public String getSatuanLabel() { return jenis == JenisLayanan.KILOAN ? "kg" : "pcs"; }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public int getIdLayanan() { return idLayanan; }
    public void setIdLayanan(int idLayanan) { this.idLayanan = idLayanan; }
    public String getKodeLayanan() { return kodeLayanan; }
    public void setKodeLayanan(String kodeLayanan) { this.kodeLayanan = kodeLayanan; }
    public String getNamaLayanan() { return namaLayanan; }
    public void setNamaLayanan(String namaLayanan) { this.namaLayanan = namaLayanan; }
    public JenisLayanan getJenis() { return jenis; }
    public void setJenis(JenisLayanan jenis) { this.jenis = jenis; }
    public BigDecimal getBeratKg() { return beratKg; }
    public void setBeratKg(BigDecimal beratKg) { this.beratKg = beratKg; }
    public Integer getJumlah() { return jumlah; }
    public void setJumlah(Integer jumlah) { this.jumlah = jumlah; }
    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = tarif; }
    public BigDecimal getFaktor() { return faktor; }
    public void setFaktor(BigDecimal faktor) { this.faktor = faktor; }
    public BigDecimal getSubtotal() { return subtotal; }
    public void setSubtotal(BigDecimal subtotal) { this.subtotal = subtotal; }
}


