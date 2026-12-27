/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model.dto;

import laundry.model.Metode;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */


/** Permintaan penerimaan cucian dari layar kasir. */
public final class TerimaRequest {
    public static final class ItemRequest {
        public final int idLayanan;
        public final BigDecimal kuantitas;
        /** Hanya untuk tampilan pratinjau di form; service selalu menghitung ulang. */
        public final String namaLayanan;
        public final String satuan;
        public final BigDecimal subtotalPratinjau;

        public ItemRequest(int idLayanan, BigDecimal kuantitas, String namaLayanan, String satuan, BigDecimal subtotalPratinjau) {
            this.idLayanan = idLayanan;
            this.kuantitas = kuantitas;
            this.namaLayanan = namaLayanan;
            this.satuan = satuan;
            this.subtotalPratinjau = subtotalPratinjau;
        }
    }

    private int idPelanggan;
    private final List<ItemRequest> items = new ArrayList<>();
    private BigDecimal bayarMuka = BigDecimal.ZERO;
    private Metode metode = Metode.TUNAI;
    private String catatan;

    public int getIdPelanggan() { return idPelanggan; }
    public void setIdPelanggan(int idPelanggan) { this.idPelanggan = idPelanggan; }
    public List<ItemRequest> getItems() { return items; }
    public BigDecimal getBayarMuka() { return bayarMuka; }
    public void setBayarMuka(BigDecimal bayarMuka) { this.bayarMuka = bayarMuka; }
    public Metode getMetode() { return metode; }
    public void setMetode(Metode metode) { this.metode = metode; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}
