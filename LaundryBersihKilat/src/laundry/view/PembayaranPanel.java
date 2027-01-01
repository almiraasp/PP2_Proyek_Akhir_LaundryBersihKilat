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
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

/** Proses 3: pembayaran (di muka atau bertahap). */
public class PembayaranPanel extends NotaAksiPanel {
    private final JTextField txtJumlah = new JTextField(12);
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JLabel lblSisa = new JLabel("Sisa tagihan: -");
    private final JButton btnBayar = kunci(new JButton("Catat Pembayaran"));

    public PembayaranPanel(AppContext ctx) {
        super(ctx);
        btnBayar.setEnabled(false);

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.add(lblSisa, BorderLayout.NORTH);
        aksi.add(UiKit.form(
                new String[]{"Jumlah bayar (Rp) *", "Metode *"},
                new JComponent[]{txtJumlah, cmbMetode}
        ), BorderLayout.CENTER);
        aksi.add(UiKit.baris(btnBayar), BorderLayout.SOUTH);
        susun(aksi);

        btnBayar.addActionListener(e -> aksi(() -> {
            if (!adaNota() || terpilih == null) return;
            BigDecimal jumlah = Validator.uang("Jumlah bayar", txtJumlah.getText());
            if (jumlah == null || jumlah.compareTo(BigDecimal.ZERO) <= 0) {
                info("Jumlah bayar harus lebih dari 0.");
                return;
            }
            Metode m = (Metode) cmbMetode.getSelectedItem();
            if (m == null) return;

            int konfirm = JOptionPane.showConfirmDialog(
                    this,
                    "Catat pembayaran " + Rupiah.format(jumlah) + " (" + m + ") untuk nota #" + terpilih.idTransaksi + "?",
                    "Konfirmasi Pembayaran",
                    JOptionPane.YES_NO_OPTION
            );
            if (konfirm != JOptionPane.YES_OPTION) return;

            int id = terpilih.idTransaksi;
            jalankan(
                    () -> ctx.pembayaran.catat(id, jumlah, m),
                    p -> {
                        info("Pembayaran " + Rupiah.format(p.getJumlah()) + " tercatat (" + p.getTahap() + ").");
                        segarkanNota();
                    }
            );
        }));
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        if (n == null || n.transaksi == null) {
            lblSisa.setText("Sisa tagihan: -");
            txtJumlah.setText("");
            btnBayar.setEnabled(false);
            return;
        }

        BigDecimal sisa = n.transaksi.sisa();
        boolean lunas = sisa.signum() <= 0;
        lblSisa.setText("Sisa tagihan: " + Rupiah.format(sisa) + (lunas ? "  (LUNAS)" : ""));
        txtJumlah.setText(lunas ? "" : sisa.toPlainString());
        btnBayar.setEnabled(!lunas);
    }
}