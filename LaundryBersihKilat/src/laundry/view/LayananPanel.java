/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.JenisLayanan;
import laundry.model.Kecepatan;
import laundry.model.Layanan;
import laundry.model.LayananKiloan;
import laundry.model.LayananSatuan;
import laundry.util.Rupiah;
import laundry.util.Validator;
import laundry.util.exception.ValidationException;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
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
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Master layanan (ADMIN). */
public class LayananPanel extends BasePanel {
    private static final int TINGGI_KONTROL = 34;
    private static final int TINGGI_TOMBOL = 38;

    private final AppContext ctx;
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "KILOAN", "SATUAN"});
    private final JTextField txtKode = new JTextField(10);
    private final JTextField txtNama = new JTextField(24);
    private final JComboBox<JenisLayanan> cmbJenis = new JComboBox<>(JenisLayanan.values());
    private final JComboBox<Kecepatan> cmbKecepatan = new JComboBox<>(Kecepatan.values());
    private final JTextField txtTarif = new JTextField(10);
    private final JTextField txtFaktor = new JTextField("1.00", 6);
    private final JTextField txtMinimum = new JTextField("1.00", 6);
    private final JTextField txtEstimasi = new JTextField("3", 4);
    private final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            "Kode", "Nama", "Jenis", "Kecepatan", "Tarif", "Faktor", "Minimum kg", "Estimasi", "Aktif");
    private final JTable tabel = UiKit.tabel(model);
    private List<Layanan> data = new ArrayList<>();
    private boolean mengisi;

    public LayananPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 10));
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        UiKit.gayaInput(txtCari);
        UiKit.gayaInput(txtKode);
        UiKit.gayaInput(txtNama);
        UiKit.gayaInput(txtTarif);
        UiKit.gayaInput(txtFaktor);
        UiKit.gayaInput(txtMinimum);
        UiKit.gayaInput(txtEstimasi);

        gayaComboBersih(cmbFilter);
        gayaComboBersih(cmbJenis);
        gayaComboBersih(cmbKecepatan);

        txtCari.setPreferredSize(new Dimension(240, TINGGI_KONTROL));
        txtCari.setMinimumSize(new Dimension(160, TINGGI_KONTROL));
        cmbFilter.setPreferredSize(new Dimension(150, TINGGI_KONTROL));
        cmbFilter.setMinimumSize(new Dimension(130, TINGGI_KONTROL));

        txtKode.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtNama.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        cmbJenis.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        cmbKecepatan.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtTarif.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtFaktor.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtMinimum.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtEstimasi.setPreferredSize(new Dimension(0, TINGGI_KONTROL));

        JButton btnCari = kunci(UiKit.tombol("Cari"));
        JButton btnTambah = kunci(UiKit.tombolUtama("Tambah"));
        JButton btnUbah = kunci(UiKit.tombol("Ubah"));
        JButton btnAktif = kunci(UiKit.tombolSekunder("Aktif/Nonaktifkan"));
        JButton btnBersih = kunci(UiKit.tombolSekunder("Bersihkan Form"));

        setUkuranTombol(btnCari, 96, TINGGI_KONTROL);
        setUkuranTombol(btnTambah, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnUbah, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnAktif, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnBersih, 0, TINGGI_TOMBOL);

        chkAktif.setOpaque(false);
        chkAktif.setForeground(UiKit.TEXT);
        chkAktif.setFont(UiKit.FONT_BOLD);

        // Bar pencarian tanpa judul kartu
        JPanel barCari = new JPanel(new GridBagLayout());
        barCari.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 10); barCari.add(labelTegas("Cari kode/nama:"), gc);
        gc.gridx = 1; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 18); barCari.add(txtCari, gc);
        gc.gridx = 2; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 8);  barCari.add(labelTegas("Jenis:"), gc);
        gc.gridx = 3; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 14); barCari.add(cmbFilter, gc);
        gc.gridx = 4; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 0);  barCari.add(btnCari, gc);
        gc.gridx = 5; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;                                      barCari.add(new JPanel() {{ setOpaque(false); }}, gc);

        add(UiKit.kartu(barCari), BorderLayout.NORTH);

        // Kiri: tabel daftar layanan
        UiKit.rataKanan(tabel, 4, 5, 6);
        JPanel kartuTabel = UiKit.kartu("Daftar Layanan", UiKit.gulir(tabel));

        // Kanan: form 2 kolom + tombol grid 2x2
        JPanel formGrid = new JPanel(new GridBagLayout());
        formGrid.setOpaque(false);
        GridBagConstraints gf = new GridBagConstraints();
        gf.anchor = GridBagConstraints.WEST;

        // Baris 0-1: Kode * | Nama *
        gf.gridy = 0;
        gf.gridx = 0; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 4, 8);  formGrid.add(labelTegas("Kode *"), gf);
        gf.gridx = 1; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 8, 4, 0);  formGrid.add(labelTegas("Nama *"), gf);

        gf.gridy = 1;
        gf.gridx = 0; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 12, 8); formGrid.add(txtKode, gf);
        gf.gridx = 1; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 8, 12, 0); formGrid.add(txtNama, gf);

        // Baris 2-3: Jenis * | Kecepatan *
        gf.gridy = 2;
        gf.gridx = 0; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 4, 8);  formGrid.add(labelTegas("Jenis *"), gf);
        gf.gridx = 1; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 8, 4, 0);  formGrid.add(labelTegas("Kecepatan *"), gf);

        gf.gridy = 3;
        gf.gridx = 0; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 12, 8); formGrid.add(cmbJenis, gf);
        gf.gridx = 1; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 8, 12, 0); formGrid.add(cmbKecepatan, gf);

        // Baris 4-5: Tarif penuh
        gf.gridy = 4;
        gf.gridx = 0; gf.gridwidth = 2; gf.weightx = 1.0; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 4, 0);  formGrid.add(labelTegas("Tarif (per kg / per item) *"), gf);

        gf.gridy = 5;
        gf.gridx = 0; gf.gridwidth = 2; gf.weightx = 1.0; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 12, 0); formGrid.add(txtTarif, gf);
        gf.gridwidth = 1;

        // Baris 6-7: Faktor kecepatan * | Minimum kg (kiloan)
        gf.gridy = 6;
        gf.gridx = 0; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 4, 8);  formGrid.add(labelTegas("Faktor kecepatan *"), gf);
        gf.gridx = 1; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 8, 4, 0);  formGrid.add(labelTegas("Minimum kg (kiloan)"), gf);

        gf.gridy = 7;
        gf.gridx = 0; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 12, 8); formGrid.add(txtFaktor, gf);
        gf.gridx = 1; gf.weightx = 0.5; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 8, 12, 0); formGrid.add(txtMinimum, gf);

        // Baris 8-9: Estimasi hari * penuh
        gf.gridy = 8;
        gf.gridx = 0; gf.gridwidth = 2; gf.weightx = 1.0; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 4, 0);  formGrid.add(labelTegas("Estimasi hari *"), gf);

        gf.gridy = 9;
        gf.gridx = 0; gf.gridwidth = 2; gf.weightx = 1.0; gf.fill = GridBagConstraints.HORIZONTAL; gf.insets = new Insets(0, 0, 12, 0); formGrid.add(txtEstimasi, gf);
        gf.gridwidth = 1;

        // Baris 10: Checkbox Aktif
        gf.gridy = 10;
        gf.gridx = 0; gf.gridwidth = 2; gf.weightx = 1.0; gf.fill = GridBagConstraints.NONE; gf.insets = new Insets(0, 0, 0, 0); formGrid.add(chkAktif, gf);
        gf.gridwidth = 1;

        JPanel gridTombol = new JPanel(new GridLayout(2, 2, 10, 10));
        gridTombol.setOpaque(false);
        gridTombol.add(btnTambah);
        gridTombol.add(btnUbah);
        gridTombol.add(btnAktif);
        gridTombol.add(btnBersih);

        JPanel kananIsi = new JPanel(new BorderLayout(0, 16));
        kananIsi.setOpaque(false);
        kananIsi.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        kananIsi.add(formGrid, BorderLayout.NORTH);
        kananIsi.add(gridTombol, BorderLayout.SOUTH);

        JPanel kartuForm = UiKit.kartu(kananIsi);
        kartuForm.setMinimumSize(new Dimension(340, 0));
        kartuForm.setPreferredSize(new Dimension(410, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kartuTabel, kartuForm);
        split.setOpaque(false);
        split.setBorder(null);
        split.setResizeWeight(0.68);
        split.setDividerSize(10);
        split.setContinuousLayout(true);

        add(split, BorderLayout.CENTER);

        cmbKecepatan.addActionListener(e -> {
            if (!mengisi) {
                txtFaktor.setText(cmbKecepatan.getSelectedItem() == Kecepatan.EXPRESS ? "1.50" : "1.00");
            }
        });
        cmbJenis.addActionListener(e -> txtMinimum.setEnabled(cmbJenis.getSelectedItem() == JenisLayanan.KILOAN));
        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        btnBersih.addActionListener(e -> kosongkan());
        btnTambah.addActionListener(e -> aksi(() -> {
            Layanan l = dariForm(0);
            jalankan(() -> ctx.layanan.tambah(l), id -> {
                tampilInfo("Layanan berhasil disimpan");
                kosongkan();
                muat();
            });
        }));
        btnUbah.addActionListener(e -> aksi(() -> {
            Layanan sel = terpilih();
            if (sel == null) {
                tampilError("Pilih layanan pada tabel terlebih dahulu");
                return;
            }
            Layanan l = dariForm(sel.getId());
            jalankan(() -> {
                ctx.layanan.ubah(l);
                return null;
            }, v -> {
                tampilInfo("Layanan diperbarui");
                muat();
            });
        }));
        btnAktif.addActionListener(e -> aksi(() -> {
            Layanan sel = terpilih();
            if (sel == null) {
                tampilError("Pilih layanan pada tabel terlebih dahulu");
                return;
            }
            boolean baru = !sel.isAktif();
            jalankan(() -> {
                ctx.layanan.setAktif(sel.getId(), baru);
                return null;
            }, v -> muat());
        }));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Layanan l = terpilih();
            if (!e.getValueIsAdjusting() && !mengisi && l != null) {
                isiForm(l);
            }
        });
    }

    private JLabel labelTegas(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(UiKit.TEXT);
        lbl.setFont(UiKit.FONT_BOLD);
        return lbl;
    }

    private void setUkuranTombol(JButton btn, int lebarMinimal, int tinggi) {
        int w = lebarMinimal > 0 ? Math.max(btn.getPreferredSize().width + 18, lebarMinimal) : 0;
        btn.setMinimumSize(new Dimension(w, tinggi));
        btn.setPreferredSize(new Dimension(w, tinggi));
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, tinggi));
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

    private Layanan dariForm(int id) {
        JenisLayanan jenis = (JenisLayanan) cmbJenis.getSelectedItem();
        Kecepatan kec = (Kecepatan) cmbKecepatan.getSelectedItem();
        BigDecimal tarif = Validator.tarif(txtTarif.getText().trim());
        BigDecimal faktor = Validator.angka("Faktor kecepatan", txtFaktor.getText().trim());
        Layanan l = jenis == JenisLayanan.KILOAN
                ? new LayananKiloan(txtKode.getText().trim(), txtNama.getText().trim(), tarif, kec, faktor,
                        Validator.angka("Minimum kg", txtMinimum.getText().trim()))
                : new LayananSatuan(txtKode.getText().trim(), txtNama.getText().trim(), tarif, kec, faktor);
        BigDecimal est = Validator.angka("Estimasi hari", txtEstimasi.getText().trim());
        if (est.stripTrailingZeros().scale() > 0) {
            throw new ValidationException("Estimasi hari harus bilangan bulat");
        }
        l.setEstimasiHari(est.intValue());
        l.setAktif(chkAktif.isSelected());
        l.setId(id);
        return l;
    }

    private void isiForm(Layanan l) {
        mengisi = true;
        try {
            txtKode.setText(l.getKode());
            txtNama.setText(l.getNama());
            cmbJenis.setSelectedItem(l.getJenis());
            cmbKecepatan.setSelectedItem(l.getKecepatan());
            txtTarif.setText(l.getTarif().stripTrailingZeros().toPlainString());
            txtFaktor.setText(l.getFaktorKecepatan().toPlainString());
            txtMinimum.setText(l instanceof LayananKiloan ? ((LayananKiloan) l).getMinimumKg().toPlainString() : "1.00");
            txtEstimasi.setText(String.valueOf(l.getEstimasiHari()));
            chkAktif.setSelected(l.isAktif());
            txtMinimum.setEnabled(l.getJenis() == JenisLayanan.KILOAN);
        } finally {
            mengisi = false;
        }
    }

    private Layanan terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    private void kosongkan() {
        mengisi = true;
        try {
            txtKode.setText("");
            txtNama.setText("");
            txtTarif.setText("");
            txtFaktor.setText("1.00");
            txtMinimum.setText("1.00");
            txtEstimasi.setText("3");
            chkAktif.setSelected(true);
            cmbJenis.setSelectedIndex(0);
            cmbKecepatan.setSelectedIndex(0);
            txtMinimum.setEnabled(cmbJenis.getSelectedItem() == JenisLayanan.KILOAN);
            tabel.clearSelection();
        } finally {
            mengisi = false;
        }
    }

    private void muat() {
        aksi(() -> {
            String k = txtCari.getText().trim();
            String f = (String) cmbFilter.getSelectedItem();
            JenisLayanan jenis = "SEMUA".equals(f) ? null : JenisLayanan.valueOf(f);
            jalankan(() -> ctx.layanan.cari(k, jenis), hasil -> {
                mengisi = true;
                try {
                    data = hasil != null ? hasil : new ArrayList<>();
                    model.setRowCount(0);
                    for (Layanan l : data) {
                        model.addRow(new Object[]{
                            l.getKode(),
                            l.getNama(),
                            l.getJenis(),
                            l.getKecepatan(),
                            Rupiah.format(l.getTarif()),
                            l.getFaktorKecepatan().toPlainString(),
                            l instanceof LayananKiloan ? ((LayananKiloan) l).getMinimumKg().toPlainString() : "-",
                            l.getEstimasiHari(),
                            l.isAktif() ? "Ya" : "Tidak"
                        });
                    }
                } finally {
                    mengisi = false;
                }
            });
        });
    }

    @Override
    public void segarkanData() {
        muat();
    }
}