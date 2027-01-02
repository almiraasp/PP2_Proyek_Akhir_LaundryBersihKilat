/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.Pelanggan;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.Insets;
import java.util.ArrayList;
import java.util.List;
import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PelangganPanel extends BasePanel {
    private static final int TINGGI_KONTROL = 34;
    private static final int TINGGI_TOMBOL = 38;

    private final AppContext ctx;
    private final JTextField txtCari = new JTextField(16);
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtTelepon = new JTextField(24);
    private final JTextField txtAlamat = new JTextField(24);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("ID", "Nama", "Telepon", "Alamat");
    private final JTable tabel = UiKit.tabel(model);
    private List<Pelanggan> data = new ArrayList<>();
    private boolean mengisi;

    public PelangganPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 10));
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        UiKit.gayaInput(txtCari);
        UiKit.gayaInput(txtNama);
        UiKit.gayaInput(txtTelepon);
        UiKit.gayaInput(txtAlamat);

        txtCari.setPreferredSize(new Dimension(260, TINGGI_KONTROL));
        txtCari.setMinimumSize(new Dimension(180, TINGGI_KONTROL));
        txtNama.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtTelepon.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtAlamat.setPreferredSize(new Dimension(0, TINGGI_KONTROL));

        JButton btnCari = kunci(UiKit.tombol("Cari"));
        JButton btnTambah = kunci(UiKit.tombolUtama("Tambah"));
        JButton btnUbah = kunci(UiKit.tombol("Ubah"));
        JButton btnHapus = kunci(UiKit.tombolSekunder("Hapus"));
        JButton btnBersih = kunci(UiKit.tombolSekunder("Bersihkan Form"));

        setUkuranTombol(btnCari, 96, TINGGI_KONTROL);
        setUkuranTombol(btnTambah, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnUbah, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnHapus, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnBersih, 0, TINGGI_TOMBOL);

        // Bar pencarian tanpa judul kartu
        JPanel barCari = new JPanel(new GridBagLayout());
        barCari.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 10); barCari.add(labelTegas("Cari nama/telepon:"), gc);
        gc.gridx = 1; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 12); barCari.add(txtCari, gc);
        gc.gridx = 2; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 0);  barCari.add(btnCari, gc);
        gc.gridx = 3; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;                                      barCari.add(new JPanel() {{ setOpaque(false); }}, gc);

        add(UiKit.kartu(barCari), BorderLayout.NORTH);

        // Kiri: tabel daftar pelanggan
        JPanel kartuTabel = UiKit.kartu("Daftar Pelanggan", UiKit.gulir(tabel));

        // Kanan: form stacked + tombol grid 2x2
        JPanel formStack = new JPanel(new GridBagLayout());
        formStack.setOpaque(false);
        GridBagConstraints gf = new GridBagConstraints();
        gf.gridx = 0;
        gf.weightx = 1.0;
        gf.fill = GridBagConstraints.HORIZONTAL;
        gf.anchor = GridBagConstraints.WEST;

        gf.gridy = 0; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Nama *"), gf);
        gf.gridy = 1; gf.insets = new Insets(0, 0, 12, 0); formStack.add(txtNama, gf);
        gf.gridy = 2; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Telepon *"), gf);
        gf.gridy = 3; gf.insets = new Insets(0, 0, 12, 0); formStack.add(txtTelepon, gf);
        gf.gridy = 4; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Alamat"), gf);
        gf.gridy = 5; gf.insets = new Insets(0, 0, 0, 0);  formStack.add(txtAlamat, gf);

        JPanel gridTombol = new JPanel(new GridLayout(2, 2, 10, 10));
        gridTombol.setOpaque(false);
        gridTombol.add(btnTambah);
        gridTombol.add(btnUbah);
        gridTombol.add(btnHapus);
        gridTombol.add(btnBersih);

        JPanel kananIsi = new JPanel(new BorderLayout(0, 16));
        kananIsi.setOpaque(false);
        kananIsi.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        kananIsi.add(formStack, BorderLayout.NORTH);
        kananIsi.add(gridTombol, BorderLayout.SOUTH);

        JPanel kartuForm = UiKit.kartu(kananIsi);
        kartuForm.setMinimumSize(new Dimension(320, 0));
        kartuForm.setPreferredSize(new Dimension(380, 0));

        JSplitPane split = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, kartuTabel, kartuForm);
        split.setOpaque(false);
        split.setBorder(null);
        split.setResizeWeight(0.72);
        split.setDividerSize(10);
        split.setContinuousLayout(true);

        add(split, BorderLayout.CENTER);

        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        btnBersih.addActionListener(e -> kosongkan());
        btnTambah.addActionListener(e -> aksi(() -> {
            Pelanggan p = dariForm(0);
            jalankan(() -> ctx.pelanggan.tambah(p), id -> {
                tampilInfo("Pelanggan berhasil disimpan");
                kosongkan();
                muat();
            });
        }));
        btnUbah.addActionListener(e -> aksi(() -> {
            Pelanggan sel = terpilih();
            if (sel == null) {
                tampilError("Pilih pelanggan pada tabel terlebih dahulu");
                return;
            }
            Pelanggan p = dariForm(sel.getId());
            jalankan(() -> {
                ctx.pelanggan.ubah(p);
                return null;
            }, v -> {
                tampilInfo("Data pelanggan diperbarui");
                muat();
            });
        }));
        btnHapus.addActionListener(e -> aksi(() -> {
            Pelanggan sel = terpilih();
            if (sel == null) {
                tampilError("Pilih pelanggan pada tabel terlebih dahulu");
                return;
            }
            if (!konfirmasi("Hapus pelanggan " + sel.getNama() + "?")) return;
            jalankan(() -> {
                ctx.pelanggan.hapus(sel.getId());
                return null;
            }, v -> {
                kosongkan();
                muat();
            });
        }));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Pelanggan p = terpilih();
            if (!e.getValueIsAdjusting() && !mengisi && p != null) {
                txtNama.setText(p.getNama());
                txtTelepon.setText(p.getTelepon());
                txtAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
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

    private Pelanggan dariForm(int id) {
        Pelanggan p = new Pelanggan();
        p.setId(id);
        p.setNama(txtNama.getText().trim());
        p.setTelepon(txtTelepon.getText().trim());
        p.setAlamat(txtAlamat.getText().trim());
        return p;
    }

    private Pelanggan terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    private void kosongkan() {
        txtNama.setText("");
        txtTelepon.setText("");
        txtAlamat.setText("");
        tabel.clearSelection();
    }

    private void muat() {
        aksi(() -> {
            String k = txtCari.getText().trim();
            jalankan(() -> ctx.pelanggan.cari(k), hasil -> {
                mengisi = true;
                try {
                    data = hasil != null ? hasil : new ArrayList<>();
                    model.setRowCount(0);
                    for (Pelanggan p : data) {
                        model.addRow(new Object[]{p.getId(), p.getNama(), p.getTelepon(), p.getAlamat()});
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