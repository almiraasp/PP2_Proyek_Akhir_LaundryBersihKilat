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


/** Proses 3: pembayaran (di muka atau bertahap). */
public class PembayaranPanel extends NotaAksiPanel {
    private final JTextField txtJumlah = new JTextField(12);
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JLabel lblSisa = new JLabel("Sisa tagihan: -");

    public PembayaranPanel(AppContext ctx) {
        super(ctx);
        JButton btnBayar = kunci(new JButton("Catat Pembayaran"));
        JPanel aksi = new JPanel(new BorderLayout());
        aksi.add(lblSisa, BorderLayout.NORTH);
        aksi.add(UiKit.form(new String[]{"Jumlah bayar (Rp) *", "Metode *"}, new JComponent[]{txtJumlah, cmbMetode}), BorderLayout.CENTER);
        aksi.add(UiKit.baris(btnBayar), BorderLayout.SOUTH);
        susun(aksi);

        btnBayar.addActionListener(e -> aksi(() -> {
            if (!adaNota()) return;
            BigDecimal jumlah = Validator.uang("Jumlah bayar", txtJumlah.getText());
            Metode m = (Metode) cmbMetode.getSelectedItem();
            int id = terpilih.idTransaksi;
            jalankan(() -> ctx.pembayaran.catat(id, jumlah, m), p -> {
                info("Pembayaran " + Rupiah.format(p.getJumlah()) + " tercatat (" + p.getTahap() + ").");
                segarkanNota();
            });
        }));
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        BigDecimal sisa = n.transaksi.sisa();
        lblSisa.setText("Sisa tagihan: " + Rupiah.format(sisa) + (sisa.signum() == 0 ? "  (LUNAS)" : ""));
        txtJumlah.setText(sisa.signum() == 0 ? "" : sisa.toPlainString());
    }
}
