package laundry.view;

import laundry.AppContext;
import laundry.model.StatusCucian;
import laundry.model.dto.NotaLengkap;
import laundry.view.component.NotaAksiPanel;
import laundry.view.component.UiKit;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import java.awt.BorderLayout;

/** Proses 2: pengerjaan (ubah status satu langkah ke depan). */
public class PengerjaanPanel extends NotaAksiPanel {
    private final DefaultComboBoxModel<StatusCucian> modelTujuan = new DefaultComboBoxModel<>();
    private final JComboBox<StatusCucian> cmbTujuan = new JComboBox<>(modelTujuan);
    private final JTextField txtCatatan = new JTextField(22);
    private final JLabel lblHint = new JLabel("Pilih nota untuk mengubah status.");
    private final JButton btnSimpan = kunci(new JButton("Simpan Status"));

    public PengerjaanPanel(AppContext ctx) {
        super(ctx);
        btnSimpan.setEnabled(false);

        JPanel aksi = new JPanel(new BorderLayout());
        aksi.add(lblHint, BorderLayout.NORTH);
        aksi.add(UiKit.form(
                new String[]{"Status tujuan", "Catatan"},
                new JComponent[]{cmbTujuan, txtCatatan}
        ), BorderLayout.CENTER);
        aksi.add(UiKit.baris(btnSimpan), BorderLayout.SOUTH);
        susun(aksi);

        btnSimpan.addActionListener(e -> aksi(() -> {
            if (!adaNota() || terpilih == null) return;
            StatusCucian tujuan = (StatusCucian) cmbTujuan.getSelectedItem();
            if (tujuan == null) return;

            int konfirm = JOptionPane.showConfirmDialog(
                    this,
                    "Ubah status nota #" + terpilih.idTransaksi + " menjadi " + tujuan + "?",
                    "Konfirmasi Status",
                    JOptionPane.YES_NO_OPTION
            );
            if (konfirm != JOptionPane.YES_OPTION) return;

            String cat = txtCatatan.getText().trim();
            int id = terpilih.idTransaksi;
            jalankan(
                    () -> {
                        ctx.transaksi.ubahStatus(id, tujuan, cat);
                        return null;
                    },
                    v -> {
                        txtCatatan.setText("");
                        segarkanNota();
                    }
            );
        }));
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        modelTujuan.removeAllElements();
        if (n == null || n.transaksi == null) {
            btnSimpan.setEnabled(false);
            lblHint.setText("Pilih nota untuk mengubah status.");
            return;
        }

        StatusCucian s = n.transaksi.getStatus();
        StatusCucian next = s.berikutnya();

        if (next == null) {
            btnSimpan.setEnabled(false);
            lblHint.setText("Status saat ini: " + s + " (selesai)");
            return;
        }

        if (next == StatusCucian.DIAMBIL) {
            btnSimpan.setEnabled(false);
            lblHint.setText("Status saat ini: " + s + " | berikutnya: " + next + " (gunakan menu Pengambilan)");
            return;
        }

        modelTujuan.addElement(next);
        cmbTujuan.setSelectedItem(next);
        btnSimpan.setEnabled(true);
        lblHint.setText("Status saat ini: " + s + " | berikutnya: " + next);
    }
}