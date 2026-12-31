package laundry.report;

import laundry.model.dto.LaporanPendapatan;
import laundry.model.dto.LaporanPendapatanRow;
import laundry.util.Rupiah;
import laundry.util.Tanggal;

public final class LaporanPendapatanReport {
    private LaporanPendapatanReport() {}

    public static ReportData susun(LaporanPendapatan l) {
        ReportData r = new ReportData("LAPORAN PENDAPATAN - LAUNDRY BERSIH KILAT",
                new String[]{"No", "Tanggal Bayar", "No. Nota", "Pelanggan", "Tahap", "Metode", "Jumlah"},
                new double[]{0.5, 1.7, 1.9, 2.3, 1.2, 1.1, 1.5},
                new int[]{ReportData.KANAN, ReportData.KIRI, ReportData.KIRI, ReportData.KIRI,
                          ReportData.KIRI, ReportData.KIRI, ReportData.KANAN});
        r.param("Periode: " + Tanggal.format(l.dari) + " s.d. " + Tanggal.format(l.sampai));
        int no = 1;
        for (LaporanPendapatanRow b : l.baris) {
            r.baris(String.valueOf(no++), Tanggal.format(b.tglBayar), b.noNota, b.namaPelanggan,
                    b.tahap.name(), b.metode.name(), Rupiah.format(b.jumlah));
        }
        r.ringkas("Jumlah pembayaran : " + l.jumlahPembayaran);
        r.ringkas("Total pendapatan  : " + Rupiah.format(l.totalPendapatan));
        return r;
    }
}
