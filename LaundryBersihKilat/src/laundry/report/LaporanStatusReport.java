package laundry.report;

import laundry.model.StatusCucian;
import laundry.model.dto.LaporanStatus;
import laundry.model.dto.TransaksiRingkas;
import laundry.util.Rupiah;
import laundry.util.Tanggal;
import java.math.BigDecimal;

public final class LaporanStatusReport {
    private LaporanStatusReport() {}

    public static ReportData susun(LaporanStatus l) {
        ReportData r = new ReportData("DAFTAR CUCIAN PER STATUS - LAUNDRY BERSIH KILAT",
                new String[]{"No", "No. Nota", "Pelanggan", "Masuk", "Estimasi", "Status", "Total", "Sisa"},
                new double[]{0.5, 1.9, 2.0, 1.6, 1.2, 1.2, 1.3, 1.3},
                new int[]{ReportData.KANAN, ReportData.KIRI, ReportData.KIRI, ReportData.KIRI,
                          ReportData.KIRI, ReportData.KIRI, ReportData.KANAN, ReportData.KANAN});
        r.param("Status: " + (l.filter == null ? "SEMUA" : l.filter.name()));
        int no = 1;
        BigDecimal totalSisa = BigDecimal.ZERO;
        for (TransaksiRingkas t : l.baris) {
            r.baris(String.valueOf(no++), t.noNota, t.namaPelanggan, Tanggal.format(t.tglMasuk),
                    Tanggal.format(t.tglEstimasi), t.status.name(), Rupiah.format(t.total), Rupiah.format(t.sisa()));
            totalSisa = totalSisa.add(t.sisa());
        }
        r.ringkas("Jumlah nota        : " + l.baris.size());
        StringBuilder sb = new StringBuilder("Rekap per status   : ");
        for (StatusCucian s : StatusCucian.values()) sb.append(s).append(' ').append(l.jumlahPerStatus.get(s)).append("   ");
        r.ringkas(sb.toString().trim());
        r.ringkas("Total sisa tagihan : " + Rupiah.format(totalSisa));
        return r;
    }
}
