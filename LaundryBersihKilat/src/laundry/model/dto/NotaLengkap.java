/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model.dto;

import laundry.model.Pembayaran;
import laundry.model.RiwayatStatus;
import laundry.model.Transaksi;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */

/** Nota beserta detail (di dalam Transaksi), pembayaran, dan riwayat status. */
public final class NotaLengkap {
    public final Transaksi transaksi;
    public final List<Pembayaran> pembayaran;
    public final List<RiwayatStatus> riwayat;

    public NotaLengkap(Transaksi transaksi, List<Pembayaran> pembayaran, List<RiwayatStatus> riwayat) {
        this.transaksi = transaksi;
        this.pembayaran = pembayaran;
        this.riwayat = riwayat;
    }
}
