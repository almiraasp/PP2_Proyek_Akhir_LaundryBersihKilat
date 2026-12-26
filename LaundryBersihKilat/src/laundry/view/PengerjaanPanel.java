/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

/**
 *
 * @author macbook
 */

import laundry.AppContext;
import laundry.model.StatusCucian;
import laundry.model.dto.NotaLengkap;
import laundry.view.component.NotaAksiPanel;
import laundry.view.component.UiKit;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/** Proses 2: pengerjaan (ubah status satu langkah ke depan). */
public class PengerjaanPanel extends NotaAksiPanel {
    private final JComboBox<StatusCucian> cmbTujuan = new JComboBox<>(StatusCucian.values());
    private final JTextField txtCatatan = new JTextField(22);
    private final JLabel lblHint = new JLabel("Pilih nota untuk mengubah status.");

    public PengerjaanPanel(AppContext ctx) {
        super(ctx);
        JButton btnSimpan = kunci(new JButton("Simpan Status"));
        JPanel aksi = new JPanel(new BorderLayout());
        aksi.add(lblHint, BorderLayout.NORTH);
        aksi.add(UiKit.form(new String[]{"Status tujuan", "Catatan"}, new JComponent[]{cmbTujuan, txtCatatan}), BorderLayout.CENTER);
        aksi.add(UiKit.baris(btnSimpan), BorderLayout.SOUTH);
        susun(aksi);

        btnSimpan.addActionListener(e -> aksi(() -> {
            if (!adaNota()) return;
            StatusCucian tujuan = (StatusCucian) cmbTujuan.getSelectedItem();
            String cat = txtCatatan.getText();
            int id = terpilih.idTransaksi;
            jalankan(() -> { ctx.transaksi.ubahStatus(id, tujuan, cat); return null; },
                    v -> { txtCatatan.setText(""); segarkanNota(); });
        }));
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        StatusCucian s = n.transaksi.getStatus();
        StatusCucian next = s.berikutnya();
        if (next != null) cmbTujuan.setSelectedItem(next);
        lblHint.setText("Status saat ini: " + s + (next == null ? " (selesai)" : "  |  berikutnya: " + next
                + (next == StatusCucian.DIAMBIL ? " (gunakan menu Pengambilan)" : "")));
    }
}
