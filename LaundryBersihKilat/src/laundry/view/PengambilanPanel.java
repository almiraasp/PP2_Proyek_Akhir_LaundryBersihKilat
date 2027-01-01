package laundry.view;

import laundry.AppContext;
import laundry.model.Metode;
import laundry.model.StatusCucian;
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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Proses 4: pengambilan. Hanya berhasil bila status SIAP dan pembayaran lunas. */
public class PengambilanPanel extends NotaAksiPanel {
    private final JTextField txtPengambil = new JTextField(22);
    private final JTextField txtBayar = new JTextField(12);
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JLabel lblHint = new JLabel("Pilih nota yang akan diambil.");
    private final JButton btnAmbil = kunci(new JButton("Proses Pengambilan"));

    public PengambilanPanel(AppContext ctx) {
        super(ctx);
        btnAmbil.setEnabled(false);

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.add(lblHint, BorderLayout.NORTH);
        aksi.add(UiKit.form(
                new String[]{"Nama pengambil *", "Bayar saat ambil (Rp)", "Metode"},
                new JComponent[]{txtPengambil, txtBayar, cmbMetode}
        ), BorderLayout.CENTER);
        aksi.add(UiKit.baris(btnAmbil), BorderLayout.SOUTH);
        susun(aksi);

        btnAmbil.addActionListener(e -> aksi(() -> {
            if (!adaNota() || terpilih == null) return;
            String nama = txtPengambil.getText().trim();
            if (nama.isEmpty()) {
                info("Nama pengambil wajib diisi.");
                return;
            }

            String b = txtBayar.getText().trim();
            BigDecimal bayar = b.isEmpty() ? BigDecimal.ZERO : Validator.uang("Pembayaran saat ambil", b);
            Metode m = (Metode) cmbMetode.getSelectedItem();
            if (m == null) return;

            int konfirm = JOptionPane.showConfirmDialog(
                    this,
                    "Serahkan nota #" + terpilih.idTransaksi + " kepada " + nama + "?",
                    "Konfirmasi Pengambilan",
                    JOptionPane.YES_NO_OPTION
            );
            if (konfirm != JOptionPane.YES_OPTION) return;

            int id = terpilih.idTransaksi;
            jalankan(
                    () -> ctx.pengambilan.ambil(id, nama, bayar, m),
                    p -> {
                        info("Cucian diserahkan kepada " + p.getNamaPengambil() + ". Nota selesai.");
                        segarkanNota();
                    }
            );
        }));
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        if (n == null || n.transaksi == null) {
            txtPengambil.setText("");
            txtBayar.setText("");
            btnAmbil.setEnabled(false);
            lblHint.setText("Pilih nota yang akan diambil.");
            return;
        }

        BigDecimal sisa = n.transaksi.sisa();
        StatusCucian status = n.transaksi.getStatus();
        txtPengambil.setText(n.transaksi.getNamaPelanggan());
        txtBayar.setText(sisa.signum() <= 0 ? "" : sisa.toPlainString());
        btnAmbil.setEnabled(status == StatusCucian.SIAP);
        lblHint.setText("Status: " + status + "  |  Sisa tagihan: " + Rupiah.format(sisa)
                + "  |  Syarat: status SIAP dan lunas");
    }
}