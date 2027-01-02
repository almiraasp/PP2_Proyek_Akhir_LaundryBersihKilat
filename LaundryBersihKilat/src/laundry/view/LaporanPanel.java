/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.Peran;
import laundry.model.StatusCucian;
import laundry.report.LaporanPendapatanReport;
import laundry.report.LaporanStatusReport;
import laundry.report.PrintPreviewDialog;
import laundry.report.ReportData;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.BorderFactory;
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

/** Laporan berparameter (F6): pendapatan per rentang tanggal (ADMIN) dan daftar cucian per status. */
public class LaporanPanel extends BasePanel {
    private static final int TINGGI_KONTROL = 34;
    private static final int TINGGI_TOMBOL = 36;
    private static final String PENDAPATAN = "Pendapatan per rentang tanggal";
    private static final String PER_STATUS = "Daftar cucian per status";

    private final AppContext ctx;
    private final JComboBox<String> cmbJenis = new JComboBox<>();
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JComboBox<String> cmbStatus = new JComboBox<>();
    private final JTable tabel = UiKit.tabel(new ReadOnlyTableModel("(belum ada data)"));
    private final JTextArea txtRingkasan = new JTextArea(5, 40);
    private final JButton btnPreview = UiKit.tombolSekunder("Pratinjau Cetak");
    private final JButton btnCetak = UiKit.tombol("Cetak");
    private ReportData terakhir;

    public LaporanPanel(AppContext ctx) {
        this.ctx = ctx;
        setLayout(new BorderLayout(0, 10));
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        if (Session.get() != null && Session.get().getPeran() == Peran.ADMIN) {
            cmbJenis.addItem(PENDAPATAN);
        }
        cmbJenis.addItem(PER_STATUS);
        cmbStatus.addItem("SEMUA");
        for (StatusCucian s : StatusCucian.values()) {
            cmbStatus.addItem(s.name());
        }

        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        txtDari.setText(LocalDate.now().minusDays(30).format(f));
        txtSampai.setText(LocalDate.now().format(f));

        UiKit.gayaInput(txtDari);
        UiKit.gayaInput(txtSampai);
        gayaComboBersih(cmbJenis);
        gayaComboBersih(cmbStatus);

        cmbJenis.setPreferredSize(new Dimension(245, TINGGI_KONTROL));
        cmbJenis.setMinimumSize(new Dimension(210, TINGGI_KONTROL));
        txtDari.setPreferredSize(new Dimension(112, TINGGI_KONTROL));
        txtDari.setMinimumSize(new Dimension(100, TINGGI_KONTROL));
        txtSampai.setPreferredSize(new Dimension(112, TINGGI_KONTROL));
        txtSampai.setMinimumSize(new Dimension(100, TINGGI_KONTROL));
        cmbStatus.setPreferredSize(new Dimension(130, TINGGI_KONTROL));
        cmbStatus.setMinimumSize(new Dimension(115, TINGGI_KONTROL));

        JButton btnTampil = kunci(UiKit.tombolUtama("Tampilkan"));
        btnPreview.setEnabled(false);
        btnCetak.setEnabled(false);
        kunci(btnPreview);
        kunci(btnCetak);

        setUkuranTombol(btnTampil, 106, TINGGI_TOMBOL);
        setUkuranTombol(btnPreview, 132, TINGGI_TOMBOL);
        setUkuranTombol(btnCetak, 92, TINGGI_TOMBOL);

        // Bar parameter tanpa judul kartu
        JPanel barFilter = new JPanel(new GridBagLayout());
        barFilter.setOpaque(false);
        GridBagConstraints gc = new GridBagConstraints();
        gc.gridy = 0;
        gc.anchor = GridBagConstraints.WEST;

        gc.gridx = 0; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 6);  barFilter.add(labelTegas("Laporan:"), gc);
        gc.gridx = 1; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 14); barFilter.add(cmbJenis, gc);
        gc.gridx = 2; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 6);  barFilter.add(labelTegas("Dari:"), gc);
        gc.gridx = 3; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 14); barFilter.add(txtDari, gc);
        gc.gridx = 4; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 6);  barFilter.add(labelTegas("Sampai:"), gc);
        gc.gridx = 5; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 14); barFilter.add(txtSampai, gc);
        gc.gridx = 6; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 6);  barFilter.add(labelTegas("Status:"), gc);
        gc.gridx = 7; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 16); barFilter.add(cmbStatus, gc);
        gc.gridx = 8; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 8);  barFilter.add(btnTampil, gc);
        gc.gridx = 9; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;       gc.insets = new Insets(0, 0, 0, 8);  barFilter.add(btnPreview, gc);
        gc.gridx = 10; gc.weightx = 0.0; gc.fill = GridBagConstraints.NONE;      gc.insets = new Insets(0, 0, 0, 0);  barFilter.add(btnCetak, gc);
        gc.gridx = 11; gc.weightx = 1.0; gc.fill = GridBagConstraints.HORIZONTAL;                                     barFilter.add(new JPanel() {{ setOpaque(false); }}, gc);

        add(UiKit.kartu(barFilter), BorderLayout.NORTH);

        add(UiKit.kartu("Data Laporan", UiKit.gulir(tabel)), BorderLayout.CENTER);

        txtRingkasan.setEditable(false);
        txtRingkasan.setForeground(UiKit.TEXT);
        txtRingkasan.setBackground(UiKit.SURFACE);
        txtRingkasan.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        txtRingkasan.setBorder(BorderFactory.createEmptyBorder(6, 8, 6, 8));
        JScrollPane spRingkasan = UiKit.gulir(txtRingkasan);
        spRingkasan.setMinimumSize(new Dimension(0, 115));
        spRingkasan.setPreferredSize(new Dimension(0, 125));
        add(UiKit.kartu("Ringkasan Laporan", spRingkasan), BorderLayout.SOUTH);

        cmbJenis.addActionListener(e -> aturParameter());
        aturParameter();
        btnTampil.addActionListener(e -> aksi(this::tampilkan));
        btnPreview.addActionListener(e -> {
            if (terakhir != null) {
                PrintPreviewDialog.tampilkan(this, terakhir);
            }
        });
        btnCetak.addActionListener(e -> {
            if (terakhir != null) {
                PrintPreviewDialog.cetak(this, terakhir);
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
        int w = lebarMinimal > 0 ? Math.max(btn.getPreferredSize().width + 14, lebarMinimal) : btn.getPreferredSize().width;
        btn.setMinimumSize(new Dimension(w, tinggi));
        btn.setPreferredSize(new Dimension(w, tinggi));
        btn.setMaximumSize(new Dimension(w, tinggi));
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
                        g2.setColor(comboBox.isEnabled() ? UiKit.ACCENT_DARK : UiKit.TEXT_MUTED);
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
                g2.setColor(comboBox.isEnabled() ? Color.WHITE : new Color(0xF3, 0xF7, 0xFA));
                int arc = UiKit.RADIUS_KONTROL * 2;
                g2.fillRoundRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2, arc, arc);
                g2.dispose();
            }

            @Override
            public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                Object value = comboBox.getSelectedItem();
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setFont(UiKit.FONT_BODY);
                lbl.setForeground(comboBox.isEnabled() ? UiKit.TEXT : UiKit.TEXT_MUTED);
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

    private void aturParameter() {
        boolean pendapatan = PENDAPATAN.equals(cmbJenis.getSelectedItem());
        txtDari.setEnabled(pendapatan);
        txtSampai.setEnabled(pendapatan);
        cmbStatus.setEnabled(!pendapatan);
        cmbStatus.repaint();
    }

    private void tampilkan() {
        if (PENDAPATAN.equals(cmbJenis.getSelectedItem())) {
            LocalDate dari = Validator.tanggal("Tanggal awal", txtDari.getText().trim());
            LocalDate sampai = Validator.tanggal("Tanggal akhir", txtSampai.getText().trim());
            Validator.rentang(dari, sampai);
            jalankan(
                    () -> LaporanPendapatanReport.susun(ctx.laporan.laporanPendapatan(dari, sampai)),
                    this::isi
            );
        } else {
            String st = (String) cmbStatus.getSelectedItem();
            StatusCucian status = "SEMUA".equals(st) ? null : StatusCucian.valueOf(st);
            jalankan(
                    () -> LaporanStatusReport.susun(ctx.laporan.laporanPerStatus(status)),
                    this::isi
            );
        }
    }

    private void isi(ReportData r) {
        terakhir = r;
        if (r == null) {
            tabel.setModel(new ReadOnlyTableModel("(tidak ada data)"));
            UiKit.gayaTabel(tabel);
            txtRingkasan.setText("");
            btnPreview.setEnabled(false);
            btnCetak.setEnabled(false);
            return;
        }

        ReadOnlyTableModel m = new ReadOnlyTableModel(r.getHeader());
        if (r.getBaris() != null) {
            for (String[] baris : r.getBaris()) {
                m.addRow(baris);
            }
        }
        tabel.setModel(m);
        UiKit.gayaTabel(tabel);

        StringBuilder sb = new StringBuilder(r.getJudul()).append('\n');
        if (r.getParameter() != null) {
            for (String p : r.getParameter()) {
                sb.append(p).append('\n');
            }
        }
        if (r.getRingkasan() != null) {
            for (String s : r.getRingkasan()) {
                sb.append(s).append('\n');
            }
        }
        txtRingkasan.setText(sb.toString());
        btnPreview.setEnabled(true);
        btnCetak.setEnabled(true);
    }
}