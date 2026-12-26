/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.Metode;
import laundry.model.dto.NotaLengkap;
import laundry.util.Rupiah;
import laundry.util.Validator;
import laundry.view.component.NotaAksiPanel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;

/**
 *
 * @author macbook
 */

/** Proses 4: pengambilan. Hanya berhasil bila status SIAP dan pembayaran lunas. */
public class PengambilanPanel extends NotaAksiPanel {
    private final JTextField txtPengambil = new JTextField(22);
    private final JTextField txtBayar = new JTextField(12);
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JLabel lblHint = new JLabel("Pilih nota yang akan diambil.");

    public PengambilanPanel(AppContext ctx) {
        super(ctx);
        JButton btnAmbil = kunci(new JButton("Proses Pengambilan"));
        JPanel aksi = new JPanel(new BorderLayout());
        aksi.add(lblHint, BorderLayout.NORTH);
        aksi.add(UiKit.form(new String[]{"Nama pengambil *", "Bayar saat ambil (Rp)", "Metode"},
                new JComponent[]{txtPengambil, txtBayar, cmbMetode}), BorderLayout.CENTER);
        aksi.add(UiKit.baris(btnAmbil), BorderLayout.SOUTH);
        susun(aksi);

        btnAmbil.addActionListener(e -> aksi(() -> {
            if (!adaNota()) return;
            String nama = txtPengambil.getText();
            String b = txtBayar.getText().trim();
            BigDecimal bayar = b.isEmpty() ? BigDecimal.ZERO : Validator.uang("Pembayaran saat ambil", b);
            Metode m = (Metode) cmbMetode.getSelectedItem();
            int id = terpilih.idTransaksi;
            jalankan(() -> ctx.pengambilan.ambil(id, nama, bayar, m), p -> {
                info("Cucian diserahkan kepada " + p.getNamaPengambil() + ". Nota selesai.");
                segarkanNota();
            });
        }));
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        BigDecimal sisa = n.transaksi.sisa();
        txtPengambil.setText(n.transaksi.getNamaPelanggan());
        txtBayar.setText(sisa.signum() == 0 ? "" : sisa.toPlainString());
        lblHint.setText("Status: " + n.transaksi.getStatus() + "  |  Sisa tagihan: " + Rupiah.format(sisa)
                + "  |  Syarat: status SIAP dan lunas");
    }
}
