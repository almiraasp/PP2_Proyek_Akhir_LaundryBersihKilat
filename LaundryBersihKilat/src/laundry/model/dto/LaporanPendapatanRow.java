package laundry.model.dto;

import laundry.model.Metode;
import laundry.model.Tahap;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class LaporanPendapatanRow {
    public final LocalDateTime tglBayar;
    public final String noNota;
    public final String namaPelanggan;
    public final Tahap tahap;
    public final Metode metode;
    public final BigDecimal jumlah;

    public LaporanPendapatanRow(LocalDateTime tglBayar, String noNota, String namaPelanggan,
                                Tahap tahap, Metode metode, BigDecimal jumlah) {
        this.tglBayar = tglBayar;
        this.noNota = noNota;
        this.namaPelanggan = namaPelanggan;
        this.tahap = tahap;
        this.metode = metode;
        this.jumlah = jumlah;
    }
}
