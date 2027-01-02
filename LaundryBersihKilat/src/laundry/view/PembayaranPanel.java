/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.Metode;
import laundry.model.dto.NotaLengkap;
import laundry.util.Rupiah;
import laundry.util.Validator;
import laundry.view.component.NotaAksiPanel;
import laundry.view.component.UiKit;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
import java.math.BigDecimal;
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;

/**
 *
 * @author macbook
 */

/** Proses 3: pembayaran (di muka atau bertahap). */
public class PembayaranPanel extends NotaAksiPanel {
    private static final int TINGGI_KONTROL = 34;

    private final JTextField txtJumlah = new JTextField(12);
    private final JComboBox<Metode> cmbMetode = new JComboBox<>(Metode.values());
    private final JLabel lblSisa = new JLabel("Sisa tagihan: -");
    private final JButton btnBayar = buatTombolBayar();

    public PembayaranPanel(AppContext ctx) {
        super(ctx);

        UiKit.gayaInput(txtJumlah);
        gayaComboBersih(cmbMetode);

        txtJumlah.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        cmbMetode.setPreferredSize(new Dimension(0, TINGGI_KONTROL));

        btnBayar.setMinimumSize(new Dimension(0, 40));
        btnBayar.setPreferredSize(new Dimension(0, 40));
        btnBayar.setMaximumSize(new Dimension(Integer.MAX_VALUE, 40));

        lblSisa.setFont(UiKit.FONT_BOLD.deriveFont(Font.BOLD, 13f));
        lblSisa.setForeground(UiKit.TEXT_MUTED);

        JPanel formWadah = new JPanel(new GridBagLayout());
        formWadah.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridy = 0;
        g.anchor = GridBagConstraints.WEST;

        g.gridx = 0; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 10, 14);
        formWadah.add(labelTegas("Jumlah bayar (Rp) *"), g);
        g.gridx = 1; g.weightx = 1.0; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(0, 0, 10, 0);
        formWadah.add(txtJumlah, g);

        g.gridy = 1;
        g.gridx = 0; g.weightx = 0.0; g.fill = GridBagConstraints.NONE;       g.insets = new Insets(0, 0, 0, 14);
        formWadah.add(labelTegas("Metode *"), g);
        g.gridx = 1; g.weightx = 1.0; g.fill = GridBagConstraints.HORIZONTAL; g.insets = new Insets(0, 0, 0, 0);
        formWadah.add(cmbMetode, g);

        JPanel wadahTombol = new JPanel(new BorderLayout());
        wadahTombol.setOpaque(false);
        wadahTombol.setBorder(BorderFactory.createEmptyBorder(2, 0, 0, 0));
        wadahTombol.add(btnBayar, BorderLayout.CENTER);

        JPanel aksi = new JPanel(new BorderLayout(0, 10));
        aksi.setOpaque(true);
        aksi.setBackground(UiKit.SURFACE);
        aksi.setBorder(BorderFactory.createEmptyBorder(4, 6, 4, 6));
        aksi.add(lblSisa, BorderLayout.NORTH);
        aksi.add(formWadah, BorderLayout.CENTER);
        aksi.add(wadahTombol, BorderLayout.SOUTH);
        susun(aksi);

        setKontrolAktif(false);

        btnBayar.addActionListener(e -> aksi(() -> {
            if (!adaNota()) return;
            BigDecimal jumlah = Validator.uang("Jumlah bayar", txtJumlah.getText());
            Metode m = (Metode) cmbMetode.getSelectedItem();
            int id = terpilih.idTransaksi;
            jalankan(
                    () -> ctx.pembayaran.catat(id, jumlah, m),
                    p -> {
                        tampilInfo("Pembayaran " + Rupiah.format(p.getJumlah()) + " tercatat (" + p.getTahap() + ").");
                        segarkanNota();
                    }
            );
        }));
    }

    private void setKontrolAktif(boolean aktif) {
        txtJumlah.setEnabled(aktif);
        cmbMetode.setEnabled(aktif);
        btnBayar.setEnabled(aktif);
        btnBayar.repaint();
    }

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        if (n == null || n.transaksi == null) {
            lblSisa.setForeground(UiKit.TEXT_MUTED);
            lblSisa.setText("Sisa tagihan: -");
            txtJumlah.setText("");
            setKontrolAktif(false);
            return;
        }

        BigDecimal sisa = n.transaksi.sisa();
        boolean lunas = sisa.signum() <= 0;
        lblSisa.setForeground(lunas ? UiKit.ACCENT_SUCCESS : UiKit.ACCENT_WARN);
        lblSisa.setText("Sisa tagihan: " + Rupiah.format(sisa) + (lunas ? "  (LUNAS)" : "  (BELUM LUNAS)"));
        txtJumlah.setText(lunas ? "" : sisa.toPlainString());
        setKontrolAktif(!lunas);
    }

    private JLabel labelTegas(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(UiKit.TEXT);
        lbl.setFont(UiKit.FONT_BOLD);
        return lbl;
    }

    private JButton buatTombolBayar() {
        JButton btn = new JButton("Catat Pembayaran") {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                boolean enabled = isEnabled();
                Color bg = !enabled
                        ? new Color(135, 206, 245)
                        : (getModel().isPressed() ? UiKit.ACCENT_DARK : UiKit.ACCENT);

                int arc = UiKit.RADIUS_KONTROL * 2;
                g2.setColor(bg);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), arc, arc);

                g2.setFont(UiKit.FONT_BOLD);
                g2.setColor(Color.WHITE);
                FontMetrics fm = g2.getFontMetrics();
                int tx = (getWidth() - fm.stringWidth(getText())) / 2;
                int ty = (getHeight() + fm.getAscent() - fm.getDescent()) / 2;
                g2.drawString(getText(), tx, ty);
                g2.dispose();
            }
        };
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        return kunci(btn);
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