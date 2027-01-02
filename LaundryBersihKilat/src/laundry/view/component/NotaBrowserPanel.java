/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import laundry.model.StatusCucian;
import laundry.model.dto.NotaLengkap;
import laundry.model.dto.TransaksiRingkas;
import laundry.service.TransaksiService;
import laundry.util.Rupiah;
import laundry.util.Tanggal;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.lang.reflect.Method;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 *
 * @author macbook
 */

/** Panel browser nota (pencarian + filter + tabel) yang dipakai ulang di Pengerjaan, Pembayaran, dan Pengambilan. */
public class NotaBrowserPanel extends BasePanel {
    private static final int TINGGI_KONTROL = 34;
    private static final String STATUS_SEMUA = "SEMUA";
    private static final String HINT_TANGGAL = "dd-MM-yyyy";

    private static final DateTimeFormatter FMT_STRICT_DD_MM_YYYY = DateTimeFormatter
            .ofPattern("dd-MM-uuuu")
            .withResolverStyle(ResolverStyle.STRICT);

    private static final String[] KOLOM = {
        "No. Nota", "Pelanggan", "Telepon", "Status", "Masuk", "Total", "Bayar", "Sisa"
    };

    private final TransaksiService service;
    private final Consumer<TransaksiRingkas> onPilih;
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(KOLOM);
    private final JTable tabel = UiKit.tabel(model);
    private final JTextField txtCari = new JTextField(16);
    private final JComboBox<Object> cmbStatus = new JComboBox<>();
    private final JTextField txtDari = new JTextField(10);
    private final JTextField txtSampai = new JTextField(10);
    private final List<TransaksiRingkas> daftar = new ArrayList<>();
    private TransaksiRingkas terpilih;

    public NotaBrowserPanel(TransaksiService service, Consumer<TransaksiRingkas> onPilih) {
        this.service = service;
        this.onPilih = onPilih;

        setLayout(new BorderLayout(0, 10));

        cmbStatus.addItem(STATUS_SEMUA);
        for (StatusCucian s : StatusCucian.values()) {
            cmbStatus.addItem(s);
        }

        UiKit.gayaInput(txtCari);
        UiKit.gayaInput(txtDari);
        UiKit.gayaInput(txtSampai);
        gayaComboBersih(cmbStatus);

        pasangHintTanggal(txtDari, "Contoh: 10-12-2026 (opsional)");
        pasangHintTanggal(txtSampai, "Contoh: 14-12-2026 (opsional)");

        txtCari.setMinimumSize(new Dimension(150, TINGGI_KONTROL));
        txtCari.setPreferredSize(new Dimension(210, TINGGI_KONTROL));
        cmbStatus.setMinimumSize(new Dimension(115, TINGGI_KONTROL));
        cmbStatus.setPreferredSize(new Dimension(130, TINGGI_KONTROL));
        txtDari.setMinimumSize(new Dimension(100, TINGGI_KONTROL));
        txtDari.setPreferredSize(new Dimension(114, TINGGI_KONTROL));
        txtSampai.setMinimumSize(new Dimension(100, TINGGI_KONTROL));
        txtSampai.setPreferredSize(new Dimension(114, TINGGI_KONTROL));

        JButton btnCari = kunci(UiKit.tombol("Cari"));
        JButton btnReset = kunci(UiKit.tombolSekunder("Reset"));
        setLebarMinimalTeks(btnCari, 18, 76);
        setLebarMinimalTeks(btnReset, 18, 76);

        JLabel lblDari = labelTegas("Masuk dari:");
        lblDari.setToolTipText("Filter tanggal awal kolom Masuk (dd-MM-yyyy), opsional");

        JLabel lblSampai = labelTegas("sampai:");
        lblSampai.setToolTipText("Filter tanggal akhir kolom Masuk (dd-MM-yyyy), opsional");

        JPanel barCari = new JPanel(new GridBagLayout());
        barCari.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.anchor = GridBagConstraints.WEST;

        int col = 0;
        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 6);  barCari.add(labelTegas("Nota/Nama/Telepon:"), g);
        g.gridx = col++; g.weightx = 0.4; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(0, 0, 0, 12); barCari.add(txtCari, g);

        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 6);  barCari.add(labelTegas("Status:"), g);
        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 12); barCari.add(cmbStatus, g);

        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 6);  barCari.add(lblDari, g);
        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 10); barCari.add(txtDari, g);

        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 6);  barCari.add(lblSampai, g);
        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 12); barCari.add(txtSampai, g);

        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 8);  barCari.add(btnCari, g);
        g.gridx = col++; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 0);  barCari.add(btnReset, g);

        add(UiKit.kartu(barCari), BorderLayout.NORTH);

        tabel.setRowHeight(30);
        UiKit.rataKanan(tabel, 5, 6, 7);
        tabel.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                pilihBaris(tabel.getSelectedRow());
            }
        });

        add(UiKit.kartu("Daftar Nota", UiKit.gulir(tabel)), BorderLayout.CENTER);

        btnCari.addActionListener(e -> muat(null));
        txtCari.addActionListener(e -> muat(null));
        txtDari.addActionListener(e -> muat(null));
        txtSampai.addActionListener(e -> muat(null));
        cmbStatus.addActionListener(e -> muat(null));
        btnReset.addActionListener(e -> {
            txtCari.setText("");
            cmbStatus.setSelectedItem(STATUS_SEMUA);
            resetFieldTanggal(txtDari);
            resetFieldTanggal(txtSampai);
            muat(null);
        });
    }

    private void pasangHintTanggal(JTextField field, String contohTooltip) {
        field.setToolTipText("Format " + HINT_TANGGAL + " — " + contohTooltip);
        resetFieldTanggal(field);

        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                if (Boolean.TRUE.equals(field.getClientProperty("isHint"))) {
                    field.setText("");
                    field.putClientProperty("isHint", Boolean.FALSE);
                    field.setForeground(UiKit.TEXT);
                }
            }

            @Override
            public void focusLost(FocusEvent e) {
                if (field.getText().trim().isEmpty()) {
                    resetFieldTanggal(field);
                }
            }
        });
    }

    private void resetFieldTanggal(JTextField field) {
        field.setText(HINT_TANGGAL);
        field.putClientProperty("isHint", Boolean.TRUE);
        field.setForeground(UiKit.TEXT_MUTED);
    }

    private String ambilTeksTanggal(JTextField field) {
        if (Boolean.TRUE.equals(field.getClientProperty("isHint"))) {
            return "";
        }
        return field.getText().trim();
    }

    private JLabel labelTegas(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(UiKit.TEXT);
        lbl.setFont(UiKit.FONT_BOLD);
        return lbl;
    }

    private void setLebarMinimalTeks(JButton btn, int extraPadding, int minWidth) {
        int lebar = Math.max(btn.getPreferredSize().width + extraPadding, minWidth);
        Dimension d = new Dimension(lebar, TINGGI_KONTROL);
        btn.setPreferredSize(d);
        btn.setMinimumSize(d);
    }

    public void muat() {
        muat(terpilih == null ? null : terpilih.idTransaksi);
    }

    public void muat(Integer idPilihan) {
        String q = txtCari.getText().trim();
        String keyword = q.isEmpty() ? null : q;

        Object selStatus = cmbStatus.getSelectedItem();
        StatusCucian statusFilter = (selStatus instanceof StatusCucian) ? (StatusCucian) selStatus : null;

        LocalDate dari;
        LocalDate sampai;
        try {
            dari = parseTanggalWajibValid(ambilTeksTanggal(txtDari), "Masuk dari", txtDari);
            sampai = parseTanggalWajibValid(ambilTeksTanggal(txtSampai), "sampai", txtSampai);
        } catch (IllegalArgumentException ex) {
            return;
        }

        if (dari != null && sampai != null && dari.isAfter(sampai)) {
            JOptionPane.showMessageDialog(
                    this,
                    "Tanggal \"Masuk dari\" tidak boleh lebih besar dari \"sampai\".",
                    "Rentang Tanggal Tidak Valid",
                    JOptionPane.WARNING_MESSAGE
            );
            txtDari.requestFocusInWindow();
            return;
        }

        jalankan(
                () -> cariFleksibel(keyword, statusFilter, dari, sampai),
                hasil -> {
                    daftar.clear();
                    if (hasil != null) {
                        daftar.addAll(hasil);
                    }
                    model.setRowCount(0);
                    int idxPilih = daftar.isEmpty() ? -1 : 0;
                    for (int i = 0; i < daftar.size(); i++) {
                        TransaksiRingkas r = daftar.get(i);
                        if (idPilihan != null && idPilihan == r.idTransaksi) {
                            idxPilih = i;
                        }
                        model.addRow(new Object[]{
                            r.noNota,
                            r.namaPelanggan,
                            r.telepon,
                            r.status,
                            Tanggal.format(r.tglMasuk),
                            Rupiah.format(r.total),
                            Rupiah.format(r.totalDibayar),
                            Rupiah.format(r.sisa())
                        });
                    }
                    if (idxPilih >= 0) {
                        tabel.setRowSelectionInterval(idxPilih, idxPilih);
                        pilihBaris(idxPilih);
                    } else {
                        terpilih = null;
                        if (onPilih != null) onPilih.accept(null);
                    }
                }
        );
    }

    @SuppressWarnings("unchecked")
    private List<TransaksiRingkas> cariFleksibel(String keyword, StatusCucian status, LocalDate dari, LocalDate sampai) {
        for (Method m : service.getClass().getMethods()) {
            if (!m.getName().equals("cari") || m.getParameterCount() != 4) continue;
            Class<?>[] pt = m.getParameterTypes();
            Object p2 = (pt[2] == LocalDate.class) ? dari : (dari == null ? null : dari.toString());
            Object p3 = (pt[3] == LocalDate.class) ? sampai : (sampai == null ? null : sampai.toString());
            try {
                return (List<TransaksiRingkas>) m.invoke(service, keyword, status, p2, p3);
            } catch (Exception ignored) {
            }
        }
        return service.cari(keyword, null, null, null);
    }

    private LocalDate parseTanggalWajibValid(String teks, String label, JTextField target) {
        if (teks.isEmpty()) {
            return null;
        }
        try {
            return LocalDate.parse(teks, FMT_STRICT_DD_MM_YYYY);
        } catch (DateTimeParseException ex) {
            JOptionPane.showMessageDialog(
                    this,
                    "Format tanggal \"" + label + "\" tidak valid.\nGunakan format dd-MM-yyyy (contoh: 10-12-2026).",
                    "Format Tanggal Salah",
                    JOptionPane.WARNING_MESSAGE
            );
            target.requestFocusInWindow();
            throw new IllegalArgumentException("Tanggal tidak valid");
        }
    }

    private void pilihBaris(int row) {
        if (row < 0 || row >= daftar.size()) {
            terpilih = null;
            if (onPilih != null) onPilih.accept(null);
            return;
        }
        terpilih = daftar.get(row);
        if (onPilih != null) onPilih.accept(terpilih);
    }

    public TransaksiRingkas notaTerpilih() {
        return terpilih;
    }

    public NotaLengkap notaLengkapTerpilih() {
        if (terpilih == null) return null;
        return service.lengkap(terpilih.idTransaksi);
    }

    @Override
    public void segarkanData() {
        muat(terpilih == null ? null : terpilih.idTransaksi);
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
}