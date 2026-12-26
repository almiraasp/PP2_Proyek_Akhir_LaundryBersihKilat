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

public class RiwayatStatus {
    private int id;
    private int idTransaksi;
    private StatusCucian statusLama;
    private StatusCucian statusBaru;
    private LocalDateTime waktu;
    private int idPengguna;
    private String namaPengguna;
    private String catatan;

    public RiwayatStatus() { }

    public RiwayatStatus(int idTransaksi, StatusCucian lama, StatusCucian baru, LocalDateTime waktu,
                         int idPengguna, String catatan) {
        this.idTransaksi = idTransaksi;
        this.statusLama = lama;
        this.statusBaru = baru;
        this.waktu = waktu;
        this.idPengguna = idPengguna;
        this.catatan = catatan;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public int getIdTransaksi() { return idTransaksi; }
    public void setIdTransaksi(int idTransaksi) { this.idTransaksi = idTransaksi; }
    public StatusCucian getStatusLama() { return statusLama; }
    public void setStatusLama(StatusCucian statusLama) { this.statusLama = statusLama; }
    public StatusCucian getStatusBaru() { return statusBaru; }
    public void setStatusBaru(StatusCucian statusBaru) { this.statusBaru = statusBaru; }
    public LocalDateTime getWaktu() { return waktu; }
    public void setWaktu(LocalDateTime waktu) { this.waktu = waktu; }
    public int getIdPengguna() { return idPengguna; }
    public void setIdPengguna(int idPengguna) { this.idPengguna = idPengguna; }
    public String getNamaPengguna() { return namaPengguna; }
    public void setNamaPengguna(String namaPengguna) { this.namaPengguna = namaPengguna; }
    public String getCatatan() { return catatan; }
    public void setCatatan(String catatan) { this.catatan = catatan; }
}

