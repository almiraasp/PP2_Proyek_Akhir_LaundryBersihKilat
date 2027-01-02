/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import laundry.model.DetailTransaksi;
import laundry.model.Pembayaran;
import laundry.model.RiwayatStatus;
import laundry.model.Transaksi;
import laundry.model.dto.NotaLengkap;
import laundry.util.Rupiah;
import laundry.util.Tanggal;
import java.awt.Font;
import javax.swing.BorderFactory;
import javax.swing.JTextArea;

/**
 *
 * @author macbook
 */
public class NotaInfoArea extends JTextArea {
    public NotaInfoArea() {
        setEditable(false);
        setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
        setLineWrap(false);
        setOpaque(true);
        setBackground(UiKit.SURFACE);
        setForeground(UiKit.TEXT);
        setCaretColor(UiKit.TEXT);
        setBorder(BorderFactory.createEmptyBorder(8, 10, 8, 10));
        kosongkan();
    }

    public final void kosongkan() { setText("Pilih nota pada tabel di atas."); }

    public void tampilkan(NotaLengkap n) {
        Transaksi t = n.transaksi;
        StringBuilder sb = new StringBuilder();
        sb.append("NOTA      : ").append(t.getNoNota()).append('\n');
        sb.append("Pelanggan : ").append(t.getNamaPelanggan()).append(" (").append(t.getTeleponPelanggan()).append(")\n");
        sb.append("Masuk     : ").append(Tanggal.format(t.getTglMasuk()))
          .append("   Estimasi: ").append(Tanggal.format(t.getTglEstimasi())).append('\n');
        sb.append("STATUS    : ").append(t.getStatus()).append('\n');
        sb.append("\nRincian layanan\n");
        for (DetailTransaksi d : t.getDetails()) {
            sb.append(String.format(" - %-8s %s %s x %s%s = %s%n", d.getKodeLayanan(), d.getKuantitas().stripTrailingZeros().toPlainString(),
                    d.getSatuanLabel(), Rupiah.format(d.getTarif()),
                    d.getFaktor().compareTo(java.math.BigDecimal.ONE) == 0 ? "" : " x" + d.getFaktor().stripTrailingZeros().toPlainString(),
                    Rupiah.format(d.getSubtotal())));
        }
        sb.append(String.format("%nTOTAL    : %s%nDIBAYAR  : %s%nSISA     : %s%n",
                Rupiah.format(t.getTotal()), Rupiah.format(t.getTotalDibayar()), Rupiah.format(t.sisa())));
        sb.append("\nPembayaran\n");
        if (n.pembayaran.isEmpty()) sb.append(" (belum ada)\n");
        for (Pembayaran p : n.pembayaran)
            sb.append(String.format(" - %s  %-10s %-8s %s%n", Tanggal.format(p.getTglBayar()), p.getTahap(), p.getMetode(), Rupiah.format(p.getJumlah())));
        sb.append("\nRiwayat status\n");
        for (RiwayatStatus r : n.riwayat)
            sb.append(String.format(" - %s  %s -> %s  (%s)%n", Tanggal.format(r.getWaktu()),
                    r.getStatusLama() == null ? "-" : r.getStatusLama().name(), r.getStatusBaru(), r.getNamaPengguna()));
        setText(sb.toString());
        setCaretPosition(0);
    }
}