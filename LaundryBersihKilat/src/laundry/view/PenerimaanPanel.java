/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */

package laundry.view;

import laundry.AppContext;
import laundry.model.Layanan;
import laundry.model.Metode;
import laundry.model.Pelanggan;
import laundry.model.Transaksi;
import laundry.model.dto.TerimaRequest;
import laundry.model.dto.TerimaRequest.ItemRequest;
import laundry.util.Rupiah;
import laundry.util.Tanggal;
import laundry.util.Validator;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/**
 *
 * @author macbook
 */

/** Proses 1: penerimaan cucian dan pembuatan nota. */
public class PenerimaanPanel extends BasePanel {
    private final AppContext ctx;
    private final JTextField txtCariPelanggan = new JTextField(12);
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Layanan> cmbLayanan = new JComboBox<>();
    private final JLabel lblSatuan = new JLabel("kg");
    private final JTextField txtQty = new JTextField(6);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("Layanan", "Kuantitas", "Satuan", "Subtotal");
    private final JTable tabel = UiKit.tabel(model);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");
    private final JTextField txtBayarMuka = new JTextField("0", 10);
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JTextField txtCatatan = new JTextField(24);
    private final List<ItemRequest> items = new ArrayList<>();

    public PenerimaanPanel(AppContext ctx) {
        this.ctx = ctx;
        JButton btnCariPel = kunci(new JButton("Cari"));
        JButton btnTambahItem = kunci(new JButton("Tambah ke Nota"));
        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnSimpan = kunci(new JButton("Simpan Transaksi"));
        JButton btnReset = new JButton("Reset");

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(UiKit.baris(new JLabel("Cari pelanggan:"), txtCariPelanggan, btnCariPel, new JLabel("Pelanggan *"), cmbPelanggan), BorderLayout.NORTH);
        atas.add(UiKit.baris(new JLabel("Layanan *"), cmbLayanan, new JLabel("Jumlah *"), txtQty, lblSatuan, btnTambahItem, btnHapusItem), BorderLayout.SOUTH);
        add(atas, BorderLayout.NORTH);
        add(UiKit.gulir(tabel), BorderLayout.CENTER);
        UiKit.rataKanan(tabel, 1, 3);

        JPanel bawah = new JPanel(new BorderLayout());
        lblTotal.setFont(lblTotal.getFont().deriveFont(java.awt.Font.BOLD, 16f));
        bawah.add(lblTotal, BorderLayout.NORTH);
        bawah.add(UiKit.form(new String[]{"Bayar muka (Rp)", "Metode", "Catatan"}, new JComponent[]{txtBayarMuka, cmbMetode, txtCatatan}), BorderLayout.CENTER);
        bawah.add(UiKit.baris(btnSimpan, btnReset), BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        cmbLayanan.addActionListener(e -> {
            Layanan l = (Layanan) cmbLayanan.getSelectedItem();
            lblSatuan.setText(l == null ? "" : l.satuanLabel());
        });
        btnCariPel.addActionListener(e -> muatPelanggan());
        txtCariPelanggan.addActionListener(e -> muatPelanggan());
        btnTambahItem.addActionListener(e -> aksi(this::tambahItem));
        btnHapusItem.addActionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r >= 0) { items.remove(r); segarkanTabel(); }
        });
        btnSimpan.addActionListener(e -> aksi(this::simpan));
        btnReset.addActionListener(e -> reset());
    }

    private void tambahItem() {
        Layanan l = (Layanan) cmbLayanan.getSelectedItem();
        if (l == null) { tampilError("Pilih layanan terlebih dahulu"); return; }
        String q = txtQty.getText();
        for (ItemRequest it : items)
            if (it.idLayanan == l.getId()) { tampilError("Layanan sudah ada pada nota ini"); return; }
        jalankan(() -> ctx.layanan.buatItem(l.getId(), q), item -> {
            items.add(item);
            txtQty.setText("");
            segarkanTabel();
        });
    }

    private void segarkanTabel() {
        model.setRowCount(0);
        BigDecimal total = BigDecimal.ZERO;
        for (ItemRequest it : items) {
            model.addRow(new Object[]{it.namaLayanan, it.kuantitas.stripTrailingZeros().toPlainString(), it.satuan, Rupiah.format(it.subtotalPratinjau)});
            total = total.add(it.subtotalPratinjau);
        }
        lblTotal.setText("Total: " + Rupiah.format(total));
    }

    private void simpan() {
        Pelanggan p = (Pelanggan) cmbPelanggan.getSelectedItem();
        TerimaRequest req = new TerimaRequest();
        req.setIdPelanggan(p == null ? 0 : p.getId());
        req.getItems().addAll(items);
        String bayar = txtBayarMuka.getText().trim();
        req.setBayarMuka(bayar.isEmpty() ? BigDecimal.ZERO : Validator.uang("Pembayaran muka", bayar));
        req.setMetode((Metode) cmbMetode.getSelectedItem());
        req.setCatatan(txtCatatan.getText());
        jalankan(() -> ctx.transaksi.terima(req), (Transaksi t) -> {
            info("Nota " + t.getNoNota() + " tersimpan.\nPelanggan : " + t.getNamaPelanggan()
                    + "\nTotal     : " + Rupiah.format(t.getTotal())
                    + "\nDibayar   : " + Rupiah.format(t.getTotalDibayar())
                    + "\nEstimasi  : " + Tanggal.format(t.getTglEstimasi()));
            reset();
        });
    }

    private void reset() {
        items.clear();
        segarkanTabel();
        txtQty.setText(""); txtBayarMuka.setText("0"); txtCatatan.setText("");
    }

    private void muatPelanggan() {
        aksi(() -> {
            String k = txtCariPelanggan.getText();
            jalankan(() -> ctx.pelanggan.cari(k), hasil -> cmbPelanggan.setModel(new DefaultComboBoxModel<>(hasil.toArray(new Pelanggan[0]))));
        });
    }

    @Override
    public void segarkanData() {
        muatPelanggan();
        jalankan(() -> ctx.layanan.daftarAktif(), hasil -> {
            cmbLayanan.setModel(new DefaultComboBoxModel<>(hasil.toArray(new Layanan[0])));
            Layanan l = (Layanan) cmbLayanan.getSelectedItem();
            lblSatuan.setText(l == null ? "" : l.satuanLabel());
        });
    }
}
