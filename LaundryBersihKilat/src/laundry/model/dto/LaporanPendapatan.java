package laundry.model.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public final class LaporanPendapatan {
    public final LocalDate dari;
    public final LocalDate sampai;
    public final List<LaporanPendapatanRow> baris;
    public final BigDecimal totalPendapatan;
    public final int jumlahPembayaran;

    public LaporanPendapatan(LocalDate dari, LocalDate sampai, List<LaporanPendapatanRow> baris, BigDecimal total) {
        this.dari = dari;
        this.sampai = sampai;
        this.baris = baris;
        this.totalPendapatan = total;
        this.jumlahPembayaran = baris.size();
    }
}
