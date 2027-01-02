/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.AppContext;
import laundry.model.StatusCucian;
import laundry.model.dto.NotaLengkap;
import laundry.view.component.NotaAksiPanel;
import laundry.view.component.UiKit;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.Rectangle;
import java.awt.RenderingHints;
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

/** Proses 2: pengerjaan (ubah status satu langkah ke depan). */
public class PengerjaanPanel extends NotaAksiPanel {
    private static final int TINGGI_KONTROL = 34;

    private final JComboBox<StatusCucian> cmbTujuan = new JComboBox<>(StatusCucian.values());
    private final JTextField txtCatatan = new JTextField(22);
    private final JLabel lblHint = new JLabel("Pilih nota untuk mengubah status.");
    private final JButton btnSimpan = buatTombolSimpan();

    public PengerjaanPanel(AppContext ctx) {
        super(ctx);

        UiKit.gayaInput(txtCatatan);
        gayaComboBersih(cmbTujuan);

        cmbTujuan.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        txtCatatan.setPreferredSize(new Dimension(0, TINGGI_KONTROL));
        btnSimpan.setPreferredSize(new Dimension(0, 38));

        lblHint.setForeground(UiKit.TEXT_MUTED);
        lblHint.setFont(UiKit.FONT_BOLD);

        JPanel formWadah = new JPanel(new GridBagLayout());
        formWadah.setOpaque(false);
        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        g.gridy = 0; g.insets = new Insets(0, 0, 4, 0);
        formWadah.add(labelTegas("Status tujuan"), g);

        g.gridy = 1; g.insets = new Insets(0, 0, 10, 0);
        formWadah.add(cmbTujuan, g);

        g.gridy = 2; g.insets = new Insets(0, 0, 4, 0);
        formWadah.add(labelTegas("Catatan"), g);

        g.gridy = 3; g.insets = new Insets(0, 0, 0, 0);
        formWadah.add(txtCatatan, g);

        JPanel aksi = new JPanel(new BorderLayout(0, 10));
        aksi.setOpaque(false);
        aksi.setBorder(BorderFactory.createEmptyBorder(2, 2, 2, 2));
        aksi.add(lblHint, BorderLayout.NORTH);
        aksi.add(formWadah, BorderLayout.CENTER);
        aksi.add(btnSimpan, BorderLayout.SOUTH);
        susun(aksi);

        setAktif(false);

        btnSimpan.addActionListener(e -> aksi(() -> {
            if (!adaNota()) return;
            StatusCucian tujuan = (StatusCucian) cmbTujuan.getSelectedItem();
            if (tujuan == null) {
                tampilError("Pilih status tujuan terlebih dahulu");
                return;
            }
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

    private JButton buatTombolSimpan() {
        JButton btn = new JButton("Simpan Status") {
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

    @Override
    protected void onNotaDimuat(NotaLengkap n) {
        if (n == null || n.transaksi == null) {
            lblHint.setForeground(UiKit.TEXT_MUTED);
            lblHint.setText("Pilih nota untuk mengubah status.");
            setAktif(false);
            return;
        }

        StatusCucian s = n.transaksi.getStatus();
        StatusCucian next = s.berikutnya();
        if (next != null) {
            cmbTujuan.setSelectedItem(next);
        } else {
            cmbTujuan.setSelectedItem(s);
        }

        boolean bisaUbah = next != null && next != StatusCucian.DIAMBIL;
        setAktif(bisaUbah);

        if (next == null) {
            lblHint.setForeground(UiKit.ACCENT_SUCCESS);
            lblHint.setText("Status saat ini: " + s + " (selesai)");
        } else if (next == StatusCucian.DIAMBIL) {
            lblHint.setForeground(UiKit.TEXT_MUTED);
            lblHint.setText("Status saat ini: " + s + "  |  berikutnya: " + next + " (gunakan menu Pengambilan)");
        } else {
            lblHint.setForeground(UiKit.TEXT);
            lblHint.setText("Status saat ini: " + s + "  |  berikutnya: " + next);
        }
    }

    private void setAktif(boolean aktif) {
        cmbTujuan.setEnabled(aktif);
        txtCatatan.setEnabled(aktif);
        btnSimpan.setEnabled(aktif);
        btnSimpan.repaint();
    }

    private JLabel labelTegas(String teks) {
        JLabel lbl = new JLabel(teks);
        lbl.setForeground(UiKit.TEXT);
        lbl.setFont(UiKit.FONT_BOLD);
        return lbl;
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