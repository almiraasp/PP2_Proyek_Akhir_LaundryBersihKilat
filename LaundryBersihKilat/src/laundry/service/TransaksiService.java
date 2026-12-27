/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service;

import laundry.model.StatusCucian;
import laundry.model.Transaksi;
import laundry.model.dto.NotaLengkap;
import laundry.model.dto.TerimaRequest;
import laundry.model.dto.TransaksiRingkas;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

public interface TransaksiService {
    /** Proses 1 - Penerimaan. */
    Transaksi terima(TerimaRequest req);
    /** Proses 2 - Pengerjaan (hanya langkah berikutnya; DIAMBIL lewat PengambilanService). */
    void ubahStatus(int idTransaksi, StatusCucian baru, String catatan);
    Optional<Transaksi> cariNota(String noNota);
    NotaLengkap lengkap(int idTransaksi);
    List<TransaksiRingkas> cari(String keyword, StatusCucian status, LocalDate dari, LocalDate sampai);
    BigDecimal sisaTagihan(int idTransaksi);
}
