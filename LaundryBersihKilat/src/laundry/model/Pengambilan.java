/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model;

import java.time.LocalDateTime;

/**
 *
 * @author MyBook Hype AMD
 */

public class Pengambilan {
    private int id;
    private int idTransaksi;
    private int idPengguna;
    private LocalDateTime tglAmbil;
    private String namaPengambil;
    private String catatan;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public LocalDateTime getTglAmbil() { return tglAmbil; }
    public void setTglAmbil(LocalDateTime tglAmbil) { this.tglAmbil = tglAmbil; }
    public String getNamaPengambil() { return namaPengambil; }
    public void setNamaPengambil(String namaPengambil) { this.namaPengambil = namaPengambil; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}

