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
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Proses 1: penerimaan cucian dan pembuatan nota. */
public class PenerimaanPanel extends BasePanel {
    private static final int TINGGI_KONTROL = 34;

    private final AppContext ctx;
    private final JTextField txtCariPelanggan = new JTextField();
    private final JComboBox<Pelanggan> cmbPelanggan = new JComboBox<>();
    private final JComboBox<Layanan> cmbLayanan = new JComboBox<>();
    private final JLabel lblSatuan = new JLabel("kg");
    private final JTextField txtQty = new JTextField();
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("Layanan", "Kuantitas", "Satuan", "Subtotal");
    private final JTable tabel = UiKit.tabel(model);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");
    private final JTextField txtBayarMuka = new JTextField("0");
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JTextArea txtCatatan = new JTextArea(3, 20);
    private final List<ItemRequest> items = new ArrayList<>();

    public PenerimaanPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 12));
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        JButton btnCariPel = UiKit.tombol("Cari");
        JButton btnTambahItem = UiKit.tombol("Tambah ke Nota");
        JButton btnHapusItem = UiKit.tombolSekunder("Hapus Item");
        JButton btnSimpan = UiKit.tombol("Simpan Transaksi");
        JButton btnReset = UiKit.tombolSekunder("Reset");

        UiKit.gayaInput(txtCariPelanggan);
        UiKit.gayaInput(txtQty);
        UiKit.gayaInput(txtBayarMuka);
        gayaComboBersih(cmbPelanggan);
        gayaComboBersih(cmbLayanan);
        gayaComboBersih(cmbMetode);

        setLebarMinimalTeks(btnCariPel, 14, 74);
        setLebarMinimalTeks(btnTambahItem, 24, 134);
        setLebarMinimalTeks(btnHapusItem, 24, 114);

        txtCariPelanggan.setMinimumSize(new Dimension(130, TINGGI_KONTROL));
        txtCariPelanggan.setPreferredSize(new Dimension(190, TINGGI_KONTROL));

        cmbPelanggan.setMinimumSize(new Dimension(220, TINGGI_KONTROL));
        cmbPelanggan.setPreferredSize(new Dimension(320, TINGGI_KONTROL));

        cmbLayanan.setMinimumSize(new Dimension(180, TINGGI_KONTROL));
        cmbLayanan.setPreferredSize(new Dimension(260, TINGGI_KONTROL));

        txtQty.setMinimumSize(new Dimension(92, TINGGI_KONTROL));
        txtQty.setPreferredSize(new Dimension(120, TINGGI_KONTROL));

        txtBayarMuka.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        cmbMetode.setPreferredSize(new Dimension(0, TINGGI_KONTROL));

        // Blok kiri atas: [txtCariPelanggan] [btnCariPel] (patokan lebar Layanan *)
        JPanel blokCari = new JPanel(new GridBagLayout());
        blokCari.setOpaque(false);
        GridBagConstraints bc = new GridBagConstraints();
        bc.gridy = 0;
        bc.fill = GridBagConstraints.HORIZONTAL;
        bc.gridx = 0; bc.weightx = 1.0; bc.insets = new Insets(0, 0, 0, 8); blokCari.add(txtCariPelanggan, bc);
        bc.gridx = 1; bc.weightx = 0.0; bc.fill = GridBagConstraints.NONE; bc.insets = new Insets(0, 0, 0, 0); blokCari.add(btnCariPel, bc);

        // Samakan lebar label kanan agar tepi kiri cmbPelanggan dan txtQty lurus vertikal
        JLabel lblPelanggan = labelTegas("Pelanggan *");
        JLabel lblJumlah = labelTegas("Jumlah *");
        int lebarLabelKanan = Math.max(lblPelanggan.getPreferredSize().width, lblJumlah.getPreferredSize().width);
        Dimension dLabelKanan = new Dimension(lebarLabelKanan, TINGGI_KONTROL);
        lblPelanggan.setPreferredSize(dLabelKanan);
        lblJumlah.setPreferredSize(dLabelKanan);

        // Blok aksi jumlah: txtQty melebar sampai nempel ke kg, tanpa celah kosong di tengah
        JPanel blokQtyAksi = new JPanel(new GridBagLayout());
        blokQtyAksi.setOpaque(false);
        GridBagConstraints qa = new GridBagConstraints();
        qa.gridy = 0;
        qa.anchor = GridBagConstraints.WEST;

        qa.gridx = 0; qa.weightx = 1.0; qa.fill = GridBagConstraints.HORIZONTAL; qa.insets = new Insets(0, 0, 0, 8);
        blokQtyAksi.add(txtQty, qa);

        lblSatuan.setForeground(UiKit.TEXT_MUTED);
        lblSatuan.setFont(UiKit.FONT_BOLD);
        qa.gridx = 1; qa.weightx = 0.0; qa.fill = GridBagConstraints.NONE; qa.insets = new Insets(0, 0, 0, 12);
        blokQtyAksi.add(lblSatuan, qa);

        qa.gridx = 2; qa.weightx = 0.0; qa.fill = GridBagConstraints.NONE; qa.insets = new Insets(0, 0, 0, 8);
        blokQtyAksi.add(btnTambahItem, qa);

        qa.gridx = 3; qa.weightx = 0.0; qa.fill = GridBagConstraints.NONE; qa.insets = new Insets(0, 0, 0, 0);
        blokQtyAksi.add(btnHapusItem, qa);

        // Blok kanan (2 baris): ujung kanan cmbPelanggan & Hapus Item sama-sama rata kanan
        JPanel kananAtas = new JPanel(new GridBagLayout());
        kananAtas.setOpaque(false);
        GridBagConstraints ka = new GridBagConstraints();
        ka.anchor = GridBagConstraints.WEST;

        ka.gridy = 0;
        ka.gridx = 0; ka.weightx = 0.0; ka.fill = GridBagConstraints.NONE;       ka.insets = new Insets(0, 0, 10, 8);
        kananAtas.add(lblPelanggan, ka);
        ka.gridx = 1; ka.weightx = 1.0; ka.fill = GridBagConstraints.HORIZONTAL; ka.insets = new Insets(0, 0, 10, 0);
        kananAtas.add(cmbPelanggan, ka);

        ka.gridy = 1;
        ka.gridx = 0; ka.weightx = 0.0; ka.fill = GridBagConstraints.NONE;       ka.insets = new Insets(0, 0, 0, 8);
        kananAtas.add(lblJumlah, ka);
        ka.gridx = 1; ka.weightx = 1.0; ka.fill = GridBagConstraints.HORIZONTAL; ka.insets = new Insets(0, 0, 0, 0);
        kananAtas.add(blokQtyAksi, ka);

        JPanel atas = new JPanel(new GridBagLayout());
        atas.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.anchor = GridBagConstraints.WEST;

        // Kolom 0-1: Cari pelanggan / Layanan * (lebar sama sampai tepi kanan tombol Cari)
        g.gridy = 0;
        g.gridx = 0; g.weightx = 0.0;  g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 10, 8);  atas.add(labelTegas("Cari pelanggan:"), g);
        g.gridx = 1; g.weightx = 0.45; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(0, 0, 10, 24); atas.add(blokCari, g);

        g.gridy = 1;
        g.gridx = 0; g.weightx = 0.0;  g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 8);   atas.add(labelTegas("Layanan *"), g);
        g.gridx = 1; g.weightx = 0.45; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(0, 0, 0, 24);  atas.add(cmbLayanan, g);

        // Kolom 2: kananAtas (Pelanggan * sejajar Hapus Item)
        g.gridy = 0;
        g.gridx = 2;
        g.gridheight = 2;
        g.weightx = 0.55;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.insets = new Insets(0, 0, 0, 0);
        atas.add(kananAtas, g);

        add(UiKit.kartu(atas), BorderLayout.NORTH);

        tabel.setRowHeight(30);
        UiKit.rataKanan(tabel, 1, 3);

        JPanel tengah = new JPanel(new BorderLayout(14, 0));
        tengah.setOpaque(false);
        tengah.add(UiKit.kartu(UiKit.gulir(tabel)), BorderLayout.CENTER);
        tengah.add(buatPanelKanan(btnSimpan, btnReset), BorderLayout.EAST);
        add(tengah, BorderLayout.CENTER);

        segarkanTabel();

        cmbLayanan.addActionListener(e -> {
            Layanan l = (Layanan) cmbLayanan.getSelectedItem();
            lblSatuan.setText(l == null ? "" : l.satuanLabel());
        });
        btnCariPel.addActionListener(e -> muatPelanggan());
        txtCariPelanggan.addActionListener(e -> muatPelanggan());
        btnTambahItem.addActionListener(e -> aksi(this::tambahItem));
        btnHapusItem.addActionListener(e -> {
            int r = tabel.getSelectedRow();
            if (r >= 0 && r < items.size()) {
                items.remove(r);
                segarkanTabel();
            }
        });
        btnSimpan.addActionListener(e -> aksi(this::simpan));
        btnReset.addActionListener(e -> reset());
    }

    private void setLebarMinimalTeks(JButton btn, int extraPadding, int minWidth) {
        int lebar = Math.max(btn.getPreferredSize().width + extraPadding, minWidth);
        Dimension d = new Dimension(lebar, TINGGI_KONTROL);
        btn.setPreferredSize(d);
        btn.setMinimumSize(d);
    }

    private <T> void gayaComboBersih(JComboBox<T> combo) {
        UiKit.gayaCombo(combo, TINGGI_KONTROL);
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                list.setSelectionBackground(UiKit.NAV_ACTIVE);
                list.setSelectionForeground(UiKit.TEXT);
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, false);
                lbl.setFont(UiKit.FONT_BODY);
                lbl.setForeground(UiKit.TEXT);
                lbl.setBackground(isSelected ? UiKit.NAV_ACTIVE : Color.WHITE);
                lbl.setOpaque(true);
                lbl.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
                return lbl;
            }
        });
        combo.setUI(new BasicComboBoxUI() {
            @Override
            protected JButton createArrowButton() {
                JButton btn = new JButton() {
                    @Override
                    public void paintComponent(Graphics g) {
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                        int w = getWidth();
                        int h = getHeight();
                        g2.setColor(UiKit.ACCENT_DARK);
                        g2.setStroke(new BasicStroke(1.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                        int cx = w / 2;
                        int cy = h / 2;
                        g2.drawLine(cx - 4, cy - 2, cx, cy + 2);
                        g2.drawLine(cx, cy + 2, cx + 4, cy - 2);
                        g2.dispose();
                    }
                };
                btn.setOpaque(false);
                btn.setContentAreaFilled(false);
                btn.setBorderPainted(false);
                btn.setFocusPainted(false);
                btn.setPreferredSize(new Dimension(26, TINGGI_KONTROL));
                return btn;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(Color.WHITE);
                int arc = UiKit.RADIUS_KONTROL * 2;
                g2.fillRoundRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2, arc, arc);
                g2.dispose();
            }

            @Override
            public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                Object value = comboBox.getSelectedItem();
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setFont(UiKit.FONT_BODY);
                lbl.setForeground(UiKit.TEXT);
                lbl.setOpaque(false);
                Rectangle r = new Rectangle(bounds.x + 10, bounds.y, Math.max(0, bounds.width - 34), bounds.height);
                currentValuePane.paintComponent(g, lbl, comboBox, r.x, r.y, r.width, r.height, false);
            }

            @Override
            protected ComboPopup createPopup() {
                BasicComboPopup popup = new BasicComboPopup(comboBox) {
                    @Override
                    protected JScrollPane createScroller() {
                        JScrollPane sp = super.createScroller();
                        sp.setBorder(new UiKit.RoundedBorder(UiKit.BORDER, UiKit.RADIUS_KONTROL));
                        list.setSelectionBackground(UiKit.NAV_ACTIVE);
                        list.setSelectionForeground(UiKit.TEXT);
                        return sp;
                    }
                };
                popup.setBorder(new UiKit.RoundedBorder(UiKit.BORDER, UiKit.RADIUS_KONTROL));
                return popup;
            }
        });
    }

    private JPanel buatPanelKanan(JButton btnSimpan, JButton btnReset) {
        JPanel boxTotal = new JPanel(new FlowLayout(FlowLayout.LEFT, 14, 12));
        boxTotal.setOpaque(true);
        boxTotal.setBackground(UiKit.TABLE_HEADER_BG);
        boxTotal.setBorder(new UiKit.RoundedBorder(UiKit.BORDER, UiKit.RADIUS_KONTROL));
        lblTotal.setFont(UiKit.FONT_BOLD.deriveFont(Font.BOLD, 20f));
        lblTotal.setForeground(UiKit.TEXT);
        boxTotal.add(lblTotal);

        JPanel atasForm = new JPanel(new GridLayout(4, 1, 0, 4));
        atasForm.setOpaque(false);
        atasForm.add(labelTegas("Bayar muka (Rp)"));
        atasForm.add(txtBayarMuka);
        atasForm.add(labelTegas("Metode"));
        atasForm.add(cmbMetode);

        txtCatatan.setLineWrap(true);
        txtCatatan.setWrapStyleWord(true);
        txtCatatan.setFont(UiKit.FONT_BODY);
        txtCatatan.setBackground(Color.WHITE);
        txtCatatan.setForeground(UiKit.TEXT);
        txtCatatan.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        JScrollPane spCatatan = new JScrollPane(txtCatatan);
        spCatatan.setBorder(new UiKit.RoundedBorder(UiKit.BORDER, UiKit.RADIUS_KONTROL));

        JPanel blokCatatan = new JPanel(new BorderLayout(0, 6));
        blokCatatan.setOpaque(false);
        JLabel lblCatatan = labelTegas("Catatan");
        lblCatatan.setBorder(BorderFactory.createEmptyBorder(4, 0, 0, 0));
        blokCatatan.add(lblCatatan, BorderLayout.NORTH);
        blokCatatan.add(spCatatan, BorderLayout.CENTER);

        btnSimpan.setPreferredSize(new Dimension(0, 40));
        btnReset.setPreferredSize(new Dimension(0, 40));
        JPanel aksiBawah = new JPanel(new GridLayout(2, 1, 0, 8));
        aksiBawah.setOpaque(false);
        aksiBawah.add(btnSimpan);
        aksiBawah.add(btnReset);

        JPanel tengahKanan = new JPanel(new BorderLayout(0, 10));
        tengahKanan.setOpaque(false);
        tengahKanan.add(atasForm, BorderLayout.NORTH);
        tengahKanan.add(blokCatatan, BorderLayout.CENTER);

        JPanel kanan = new JPanel(new BorderLayout(0, 14));
        kanan.setOpaque(false);
        kanan.add(boxTotal, BorderLayout.NORTH);
        kanan.add(tengahKanan, BorderLayout.CENTER);
        kanan.add(aksiBawah, BorderLayout.SOUTH);

        JPanel kartuKanan = UiKit.kartu(kanan);
        kartuKanan.setPreferredSize(new Dimension(330, 0));
        kartuKanan.setMinimumSize(new Dimension(280, 0));
        kartuKanan.setBackground(Color.WHITE);
        return kartuKanan;
    }

    private JLabel labelTegas(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(UiKit.TEXT);
        lbl.setFont(UiKit.FONT_BOLD);
        return lbl;
    }

    private void tambahItem() {
        Layanan l = (Layanan) cmbLayanan.getSelectedItem();
        if (l == null) {
            tampilError("Pilih layanan terlebih dahulu");
            return;
        }
        String q = txtQty.getText().trim();
        for (ItemRequest it : items) {
            if (it.idLayanan == l.getId()) {
                tampilError("Layanan sudah ada pada nota ini");
                return;
            }
        }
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
            model.addRow(new Object[]{
                it.namaLayanan,
                it.kuantitas.stripTrailingZeros().toPlainString(),
                it.satuan,
                Rupiah.format(it.subtotalPratinjau)
            });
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
        req.setCatatan(txtCatatan.getText().trim());
        jalankan(() -> ctx.transaksi.terima(req), (Transaksi t) -> {
            tampilInfo("Nota " + t.getNoNota() + " tersimpan.\nPelanggan : " + t.getNamaPelanggan()
                    + "\nTotal     : " + Rupiah.format(t.getTotal())
                    + "\nDibayar   : " + Rupiah.format(t.getTotalDibayar())
                    + "\nEstimasi  : " + Tanggal.format(t.getTglEstimasi()));
            reset();
        });
    }

    private void reset() {
        items.clear();
        segarkanTabel();
        txtQty.setText("");
        txtBayarMuka.setText("0");
        txtCatatan.setText("");
    }

    private void muatPelanggan() {
        aksi(() -> {
            String k = txtCariPelanggan.getText().trim();
            jalankan(() -> ctx.pelanggan.cari(k), hasil -> {
                List<Pelanggan> daftar = hasil != null ? hasil : new ArrayList<>();
                cmbPelanggan.setModel(new DefaultComboBoxModel<>(daftar.toArray(new Pelanggan[0])));
            });
        });
    }

    @Override
    public void segarkanData() {
        muatPelanggan();
        jalankan(() -> ctx.layanan.daftarAktif(), hasil -> {
            List<Layanan> daftar = hasil != null ? hasil : new ArrayList<>();
            cmbLayanan.setModel(new DefaultComboBoxModel<>(daftar.toArray(new Layanan[0])));
            Layanan l = (Layanan) cmbLayanan.getSelectedItem();
            lblSatuan.setText(l == null ? "" : l.satuanLabel());
            segarkanTabel();
        });
    }
}