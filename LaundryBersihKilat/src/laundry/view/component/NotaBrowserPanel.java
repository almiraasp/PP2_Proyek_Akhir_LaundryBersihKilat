/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import laundry.model.StatusCucian;
import laundry.model.dto.TransaksiRingkas;
import laundry.service.TransaksiService;
import laundry.util.Rupiah;
import laundry.util.Tanggal;
import laundry.util.Validator;
import java.awt.BorderLayout;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JTable;

import javax.swing.JTextField;

/**
 *
 * @author macbook
 */

/** Pencarian/filter nota dari database (F5): kata kunci, status, rentang tanggal masuk. */
public class NotaBrowserPanel extends BasePanel {

    private final TransaksiService service;
    private final Consumer<TransaksiRingkas> onPilih;
    private final JTextField txtKeyword = new JTextField(14);
    private final JComboBox<String> cmbStatus = new JComboBox<>();
    private final JTextField txtDari = new JTextField(8);
    private final JTextField txtSampai = new JTextField(8);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            "No. Nota", "Pelanggan", "Telepon", "Masuk", "Status", "Total", "Dibayar", "Sisa");
    private final JTable tabel = UiKit.tabel(model);
    private List<TransaksiRingkas> data = new ArrayList<>();
    private Integer pilihSetelahMuat;
    private boolean mengisi;

    public NotaBrowserPanel(TransaksiService service, Consumer<TransaksiRingkas> onPilih) {
        this.service = service;
        this.onPilih = onPilih;
        cmbStatus.addItem("SEMUA");
        for (StatusCucian s : StatusCucian.values()) {
            cmbStatus.addItem(s.name());
        }
        JButton btnCari = kunci(new JButton("Cari"));
        JButton btnReset = kunci(new JButton("Reset"));
        btnCari.addActionListener(e -> muat(null));
        btnReset.addActionListener(e -> {
            txtKeyword.setText("");
            txtDari.setText("");
            txtSampai.setText("");
            cmbStatus.setSelectedIndex(0);
            muat(null);
        });
        txtKeyword.addActionListener(e -> muat(null));
        add(UiKit.baris(new JLabel("Nota/Nama/Telepon:"), txtKeyword, new JLabel("Status:"), cmbStatus,
                new JLabel("Masuk dari:"), txtDari, new JLabel("s.d.:"), txtSampai, btnCari, btnReset), BorderLayout.NORTH);
        add(UiKit.gulir(tabel), BorderLayout.CENTER);
        UiKit.rataKanan(tabel, 5, 6, 7);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            int r = tabel.getSelectedRow();
            if (!e.getValueIsAdjusting() && !mengisi && r >= 0 && r < data.size()) {
                onPilih.accept(data.get(r));
            }
        });
    }

    @Override
    public void segarkanData() {
        muat(null);
    }

    public TransaksiRingkas terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    /**
     * Muat ulang dari DB; bila idPilih tidak null, baris itu dipilih kembali.
     */
    public void muat(Integer idPilih) {
        aksi(() -> {
            String k = txtKeyword.getText();
            String st = (String) cmbStatus.getSelectedItem();
            StatusCucian status = "SEMUA".equals(st) ? null : StatusCucian.valueOf(st);
            LocalDate dari = Validator.tanggalOpsional("Tanggal awal", txtDari.getText());
            LocalDate sampai = Validator.tanggalOpsional("Tanggal akhir", txtSampai.getText());
            pilihSetelahMuat = idPilih;
            jalankan(() -> service.cari(k, status, dari, sampai), this::isi);
        });
    }

    private void isi(List<TransaksiRingkas> hasil) {
        mengisi = true;
        try {
            data = hasil;
            model.setRowCount(0);
            for (TransaksiRingkas t : hasil) {
                model.addRow(new Object[]{t.noNota, t.namaPelanggan, t.telepon, Tanggal.format(t.tglMasuk),
                    t.status, Rupiah.format(t.total), Rupiah.format(t.totalDibayar), Rupiah.format(t.sisa())});
            }
        } finally {
            mengisi = false;
        }
        if (pilihSetelahMuat != null) {
            for (int i = 0; i < data.size(); i++) {
                if (data.get(i).idTransaksi == pilihSetelahMuat) {
                    tabel.setRowSelectionInterval(i, i);
                    break;
                }
            }
            pilihSetelahMuat = null;
        }
    }
}
