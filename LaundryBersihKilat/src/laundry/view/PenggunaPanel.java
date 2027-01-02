/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.Pengguna;
import laundry.model.Peran;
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
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/** Manajemen pengguna (ADMIN). */
public class PenggunaPanel extends BasePanel {
    private static final int TINGGI_KONTROL = 34;
    private static final int TINGGI_TOMBOL = 38;

    private final AppContext ctx;
    private final JTextField txtCari = new JTextField(16);
    private final JTextField txtUsername = new JTextField(18);
    private final JTextField txtNama = new JTextField(24);
    private final JComboBox<Peran> cmbPeran = new JComboBox<>(Peran.values());
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("Username", "Nama Lengkap", "Peran", "Aktif");
    private final JTable tabel = UiKit.tabel(model);
    private List<Pengguna> data = new ArrayList<>();
    private boolean mengisi;

    public PenggunaPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 10));
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        UiKit.gayaInput(txtCari);
        UiKit.gayaInput(txtUsername);
        UiKit.gayaInput(txtNama);
        UiKit.gayaInput(txtPassword);
        gayaComboBersih(cmbPeran);

        txtCari.setPreferredSize(new Dimension(260, TINGGI_KONTROL));
        txtCari.setMinimumSize(new Dimension(180, TINGGI_KONTROL));
        txtUsername.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtNama.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        cmbPeran.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtPassword.setPreferredSize(new Dimension(0, TINGGI_KONTROL));

        JButton btnCari = kunci(UiKit.tombol("Cari"));
        JButton btnTambah = kunci(UiKit.tombolUtama("Tambah"));
        JButton btnUbah = kunci(UiKit.tombol("Ubah"));
        JButton btnBersih = kunci(UiKit.tombolSekunder("Bersihkan Form"));

        setUkuranTombol(btnCari, 96, TINGGI_KONTROL);
        setUkuranTombol(btnTambah, 0, TINGGI_TOMBOL);
        setUkuranTombol(btnUbah, 0, TINGGI_TOMBOL);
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

        gc.gridx = 0; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 10); barCari.add(labelTegas("Cari username/nama:"), gc);
        gc.gridx = 1; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 12); barCari.add(txtCari, gc);
        gc.gridx = 2; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 0);  barCari.add(btnCari, gc);
        gc.gridx = 3; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;                                      barCari.add(new JPanel() {{ setOpaque(false); }}, gc);

        add(UiKit.kartu(barCari), BorderLayout.NORTH);

        // Kiri: tabel daftar pengguna
        JPanel kartuTabel = UiKit.kartu("Daftar Pengguna", UiKit.gulir(tabel));

        // Kanan: form stacked + tombol (baris 1: 2 kolom, baris 2: full-width)
        JPanel formStack = new JPanel(new GridBagLayout());
        formStack.setOpaque(false);
        GridBagConstraints gf = new GridBagConstraints();
        gf.gridx = 0;
        gf.weightx = 1.0;
        gf.fill = GridBagConstraints.HORIZONTAL;
        gf.anchor = GridBagConstraints.WEST;

        gf.gridy = 0; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Username *"), gf);
        gf.gridy = 1; gf.insets = new Insets(0, 0, 12, 0); formStack.add(txtUsername, gf);
        gf.gridy = 2; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Nama lengkap *"), gf);
        gf.gridy = 3; gf.insets = new Insets(0, 0, 12, 0); formStack.add(txtNama, gf);
        gf.gridy = 4; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Peran *"), gf);
        gf.gridy = 5; gf.insets = new Insets(0, 0, 12, 0); formStack.add(cmbPeran, gf);
        gf.gridy = 6; gf.insets = new Insets(0, 0, 4, 0);  formStack.add(labelTegas("Kata sandi (kosongkan bila tidak diubah)"), gf);
        gf.gridy = 7; gf.insets = new Insets(0, 0, 12, 0); formStack.add(txtPassword, gf);

        gf.fill = GridBagConstraints.NONE;
        gf.gridy = 8; gf.insets = new Insets(0, 0, 0, 0);  formStack.add(chkAktif, gf);

        JPanel barisAtas = new JPanel(new GridLayout(1, 2, 10, 0));
        barisAtas.setOpaque(false);
        barisAtas.add(btnTambah);
        barisAtas.add(btnUbah);

        JPanel wadahTombol = new JPanel(new BorderLayout(0, 10));
        wadahTombol.setOpaque(false);
        wadahTombol.add(barisAtas, BorderLayout.NORTH);
        wadahTombol.add(btnBersih, BorderLayout.SOUTH);

        JPanel kananIsi = new JPanel(new BorderLayout(0, 16));
        kananIsi.setOpaque(false);
        kananIsi.setBorder(BorderFactory.createEmptyBorder(4, 2, 4, 2));
        kananIsi.add(formStack, BorderLayout.NORTH);
        kananIsi.add(wadahTombol, BorderLayout.SOUTH);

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
            Pengguna p = dariForm(0);
            String pw = new String(txtPassword.getPassword());
            jalankan(() -> ctx.pengguna.tambah(p, pw), id -> {
                tampilInfo("Pengguna berhasil disimpan");
                kosongkan();
                muat();
            });
        }));
        btnUbah.addActionListener(e -> aksi(() -> {
            Pengguna sel = terpilih();
            if (sel == null) {
                tampilError("Pilih pengguna pada tabel terlebih dahulu");
                return;
            }
            Pengguna p = dariForm(sel.getId());
            String pw = new String(txtPassword.getPassword());
            jalankan(() -> {
                ctx.pengguna.ubah(p);
                if (!pw.isEmpty()) {
                    ctx.pengguna.gantiPassword(p.getId(), pw);
                }
                return null;
            }, v -> {
                tampilInfo("Pengguna diperbarui");
                txtPassword.setText("");
                muat();
            });
        }));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Pengguna p = terpilih();
            if (!e.getValueIsAdjusting() && !mengisi && p != null) {
                txtUsername.setText(p.getUsername());
                txtNama.setText(p.getNamaLengkap());
                cmbPeran.setSelectedItem(p.getPeran());
                chkAktif.setSelected(p.isAktif());
                txtPassword.setText("");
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

    private Pengguna dariForm(int id) {
        Pengguna p = new Pengguna();
        p.setId(id);
        p.setUsername(txtUsername.getText().trim());
        p.setNamaLengkap(txtNama.getText().trim());
        p.setPeran((Peran) cmbPeran.getSelectedItem());
        p.setAktif(chkAktif.isSelected());
        return p;
    }

    private Pengguna terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    private void kosongkan() {
        txtUsername.setText("");
        txtNama.setText("");
        txtPassword.setText("");
        cmbPeran.setSelectedIndex(0);
        chkAktif.setSelected(true);
        tabel.clearSelection();
    }

    private void muat() {
        aksi(() -> {
            String k = txtCari.getText().trim();
            jalankan(() -> ctx.pengguna.cari(k), hasil -> {
                mengisi = true;
                try {
                    data = hasil != null ? hasil : new ArrayList<>();
                    model.setRowCount(0);
                    for (Pengguna p : data) {
                        model.addRow(new Object[]{
                            p.getUsername(),
                            p.getNamaLengkap(),
                            p.getPeran(),
                            p.isAktif() ? "Ya" : "Tidak"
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