/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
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
import javax.swing.BorderFactory;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.JViewport;
import javax.swing.SwingConstants;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicComboBoxUI;
import javax.swing.plaf.basic.BasicComboPopup;
import javax.swing.plaf.basic.ComboPopup;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;

/**
 *
 * @author macbook
 */

/** Kumpulan komponen dan gaya visual sederhana untuk Swing. */
public final class UiKit {
    public static final int RADIUS_KARTU = 8;
    public static final int RADIUS_KONTROL = 6;

    public static final Color PAGE_BG = new Color(0xF1, 0xF8, 0xFC);
    public static final Color BG = PAGE_BG;
    public static final Color SURFACE = Color.WHITE;
    public static final Color BORDER = new Color(0xCF, 0xE7, 0xF5);
    public static final Color GRID = BORDER;
    public static final Color HEADER_BLUE = new Color(0x9A, 0xDC, 0xF5);
    public static final Color TEXT = new Color(0x0F, 0x29, 0x3A);
    public static final Color TEXT_MUTED = new Color(0x52, 0x73, 0x87);
    public static final Color ACCENT = new Color(0x22, 0xB8, 0xF0);
    public static final Color ACCENT_DARK = new Color(0x0E, 0x99, 0xCE);
    public static final Color PRIMARY_DARK = ACCENT_DARK;
    public static final Color NAV_ACTIVE = new Color(0xD8, 0xF1, 0xFC);
    public static final Color TABLE_HEADER_BG = new Color(0xE1, 0xF3, 0xFC);
    public static final Color TABLE_STRIPE = new Color(0xF7, 0xFC, 0xFF);
    public static final Color ACCENT_SUCCESS = new Color(0x16, 0xA3, 0x4A);
    public static final Color ACCENT_WARN = new Color(0xD9, 0x77, 0x06);
    public static final Color ACCENT_DANGER = new Color(0xDC, 0x26, 0x26);

    private static final Font BASE_FONT = UIManager.getFont("Label.font") != null
            ? UIManager.getFont("Label.font")
            : new Font("SansSerif", Font.PLAIN, 12);

    public static final Font FONT_SMALL = BASE_FONT.deriveFont(Font.PLAIN, 11.5f);
    public static final Font FONT_BODY = BASE_FONT.deriveFont(Font.PLAIN, 12.5f);
    public static final Font FONT_BOLD = BASE_FONT.deriveFont(Font.BOLD, 12.5f);

    private UiKit() {
    }

    public static JPanel navbarRata(JButton[] tabs, int aktifIndex) {
        JPanel bar = new JPanel(new GridLayout(1, Math.max(1, tabs.length), 0, 0));
        bar.setOpaque(true);
        bar.setBackground(SURFACE);
        bar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER),
                BorderFactory.createEmptyBorder(0, 14, 0, 14)));

        for (int i = 0; i < tabs.length; i++) {
            JButton tab = tabs[i];
            if (tab == null) continue;
            gayaTabNavbar(tab, i == aktifIndex);
            bar.add(tab);
        }
        return bar;
    }

    public static void gayaTabNavbar(JButton tab, boolean aktif) {
        tab.setOpaque(false);
        tab.setContentAreaFilled(false);
        tab.setBorderPainted(false);
        tab.setFocusPainted(false);
        tab.setRolloverEnabled(true);
        tab.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        tab.setHorizontalAlignment(SwingConstants.CENTER);
        tab.setFont(aktif ? FONT_BOLD : FONT_BODY);
        tab.setForeground(aktif ? TEXT : TEXT_MUTED);
        tab.setPreferredSize(new Dimension(0, 44));
        tab.putClientProperty("aktif", aktif);

        if (!(tab.getUI() instanceof NavbarTabUI)) {
            tab.setUI(new NavbarTabUI());
        }
        tab.repaint();
    }

    private static final class NavbarTabUI extends BasicButtonUI {
        @Override
        public void paint(Graphics g, JComponent c) {
            JButton b = (JButton) c;
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

            int w = b.getWidth();
            int h = b.getHeight();
            boolean selected = Boolean.TRUE.equals(b.getClientProperty("aktif"));

            if (selected) {
                g2.setColor(new Color(0xE8, 0xF6, 0xFC));
                g2.fillRect(0, 0, w, h);
                g2.setColor(ACCENT);
                g2.fillRect(0, h - 3, w, 3);
            } else if (b.getModel().isRollover() || b.getModel().isPressed()) {
                g2.setColor(new Color(0xF3, 0xFA, 0xFE));
                g2.fillRect(0, 0, w, h);
            }

            g2.dispose();
            super.paint(g, c);
        }
    }

    public static JPanel kartu(JComponent isi) {
        JPanel p = new JPanel(new BorderLayout());
        p.setOpaque(true);
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, RADIUS_KARTU),
                BorderFactory.createEmptyBorder(10, 14, 10, 14)));
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    public static JPanel kartu(String judul, JComponent isi) {
        JPanel p = new JPanel(new BorderLayout(0, 8));
        p.setOpaque(true);
        p.setBackground(SURFACE);
        p.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, RADIUS_KARTU),
                BorderFactory.createEmptyBorder(10, 14, 12, 14)));

        JLabel lbl = new JLabel(judul);
        lbl.setForeground(TEXT);
        lbl.setFont(lbl.getFont().deriveFont(Font.BOLD, 13f));
        p.add(lbl, BorderLayout.NORTH);
        p.add(isi, BorderLayout.CENTER);
        return p;
    }

    public static JTable tabel(TableModel model) {
        JTable t = new JTable(model);
        gayaTabel(t);
        return t;
    }

    public static void rataKanan(JTable t, int... kolom) {
        for (int col : kolom) {
            if (col >= 0 && col < t.getColumnModel().getColumnCount()) {
                DefaultTableCellRenderer kanan = new StripedCellRenderer(SwingConstants.RIGHT);
                t.getColumnModel().getColumn(col).setCellRenderer(kanan);
            }
        }
    }

    public static JButton tombol(String teks) {
        return buatTombol(teks, ACCENT, ACCENT_DARK, Color.WHITE, ACCENT_DARK, RADIUS_KONTROL);
    }

    public static JButton tombolUtama(String teks) {
        JButton b = buatTombol(teks, ACCENT, ACCENT_DARK, Color.WHITE, ACCENT_DARK, RADIUS_KONTROL);
        b.setFont(b.getFont().deriveFont(Font.BOLD, 13f));
        return b;
    }

    public static JButton tombolSekunder(String teks) {
        return buatTombol(teks, SURFACE, new Color(0xEB, 0xF7, 0xFD), TEXT, new Color(0x7C, 0xC9, 0xEA), RADIUS_KONTROL);
    }

    public static JButton tombolBahaya(String teks) {
        return buatTombol(teks, new Color(0xFE, 0xE2, 0xE2), new Color(0xFC, 0xC5, 0xC5), ACCENT_DANGER, new Color(0xF3, 0x9A, 0x9A), RADIUS_KONTROL);
    }

    private static JButton buatTombol(String teks, Color bg, Color hoverBg, Color fg, Color borderColor, int radius) {
        JButton b = new JButton(teks);
        b.setOpaque(false);
        b.setContentAreaFilled(false);
        b.setFocusPainted(false);
        b.setBorderPainted(false);
        b.setForeground(fg);
        b.setFont(FONT_BOLD);
        b.setMargin(new Insets(7, 16, 7, 16));
        Dimension pref = b.getPreferredSize();
        b.setPreferredSize(new Dimension(Math.max(pref.width + 12, 96), Math.max(pref.height, 34)));
        b.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton btn = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = btn.getWidth();
                int h = btn.getHeight();
                int arc = Math.min(radius * 2, h);

                Color fill = !btn.isEnabled()
                        ? new Color(0xE6, 0xF0, 0xF5)
                        : (btn.getModel().isPressed() || btn.getModel().isRollover() ? hoverBg : bg);

                g2.setColor(fill);
                g2.fillRoundRect(0, 0, w - 1, h - 1, arc, arc);

                g2.setColor(btn.isEnabled() ? borderColor : BORDER);
                g2.setStroke(new BasicStroke(1.2f));
                g2.drawRoundRect(0, 0, w - 1, h - 1, arc, arc);

                g2.dispose();
                super.paint(g, c);
            }
        });
        return b;
    }

    public static void gayaInput(JTextField field) {
        field.setFont(FONT_BODY);
        field.setForeground(TEXT);
        field.setBackground(SURFACE);
        field.setCaretColor(TEXT);
        field.setOpaque(true);
        field.setBorder(BorderFactory.createCompoundBorder(
                new RoundedBorder(BORDER, RADIUS_KONTROL),
                BorderFactory.createEmptyBorder(4, 10, 4, 10)));
    }

    public static <T> void gayaCombo(JComboBox<T> combo, int tinggi) {
        combo.setFont(FONT_BODY);
        combo.setForeground(TEXT);
        combo.setBackground(SURFACE);
        combo.setOpaque(false);
        combo.setBorder(new RoundedBorder(BORDER, RADIUS_KONTROL));
        combo.setRenderer(new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value,
                    int index, boolean isSelected, boolean cellHasFocus) {
                list.setSelectionBackground(NAV_ACTIVE);
                list.setSelectionForeground(TEXT);
                JLabel lbl = (JLabel) super.getListCellRendererComponent(list, value, index, isSelected, false);
                lbl.setFont(FONT_BODY);
                lbl.setForeground(TEXT);
                lbl.setBackground(isSelected ? NAV_ACTIVE : SURFACE);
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
                        g2.setColor(ACCENT_DARK);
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
                btn.setPreferredSize(new Dimension(26, Math.max(tinggi, 28)));
                return btn;
            }

            @Override
            public void paintCurrentValueBackground(Graphics g, Rectangle bounds, boolean hasFocus) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(SURFACE);
                int arc = RADIUS_KONTROL * 2;
                g2.fillRoundRect(bounds.x + 1, bounds.y + 1, bounds.width - 2, bounds.height - 2, arc, arc);
                g2.dispose();
            }

            @Override
            public void paintCurrentValue(Graphics g, Rectangle bounds, boolean hasFocus) {
                Object value = comboBox.getSelectedItem();
                JLabel lbl = new JLabel(value == null ? "" : value.toString());
                lbl.setFont(FONT_BODY);
                lbl.setForeground(TEXT);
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
                        sp.setBorder(new RoundedBorder(BORDER, RADIUS_KONTROL));
                        list.setSelectionBackground(NAV_ACTIVE);
                        list.setSelectionForeground(TEXT);
                        return sp;
                    }
                };
                popup.setBorder(new RoundedBorder(BORDER, RADIUS_KONTROL));
                return popup;
            }
        });
    }

    public static JPanel baris(JComponent... items) {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 4));
        p.setOpaque(false);
        for (JComponent c : items) {
            if (c != null) p.add(c);
        }
        return p;
    }

    public static JPanel form(String[] labels, JComponent[] fields) {
        JPanel p = new JPanel(new GridBagLayout());
        p.setOpaque(false);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.anchor = GridBagConstraints.WEST;
        int n = Math.min(labels.length, fields.length);
        for (int i = 0; i < n; i++) {
            gbc.gridx = 0;
            gbc.gridy = i;
            gbc.fill = GridBagConstraints.NONE;
            gbc.weightx = 0;
            JLabel lbl = new JLabel(labels[i]);
            lbl.setForeground(TEXT);
            lbl.setFont(FONT_BOLD);
            p.add(lbl, gbc);

            gbc.gridx = 1;
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.weightx = 1;
            p.add(fields[i], gbc);
        }
        return p;
    }

    public static void gayaTabel(JTable t) {
        t.setRowHeight(30);
        t.setShowGrid(true);
        t.setShowHorizontalLines(true);
        t.setShowVerticalLines(true);
        t.setGridColor(GRID);
        t.setIntercellSpacing(new Dimension(1, 1));
        t.setForeground(TEXT);
        t.setBackground(SURFACE);
        t.setSelectionBackground(NAV_ACTIVE);
        t.setSelectionForeground(TEXT);
        t.setFont(FONT_BODY);
        t.setDefaultRenderer(Object.class, new StripedCellRenderer(SwingConstants.LEFT));

        JTableHeader h = t.getTableHeader();
        if (h != null) {
            h.setReorderingAllowed(false);
            h.setOpaque(true);
            h.setBackground(TABLE_HEADER_BG);
            h.setForeground(TEXT);
            h.setFont(FONT_BOLD);
            h.setPreferredSize(new Dimension(h.getPreferredSize().width, 34));
            h.setDefaultRenderer(new DefaultTableCellRenderer() {
                @Override
                public Component getTableCellRendererComponent(JTable table, Object value,
                        boolean isSelected, boolean hasFocus, int row, int column) {
                    JLabel lbl = (JLabel) super.getTableCellRendererComponent(
                            table, value, false, false, row, column);
                    lbl.setOpaque(true);
                    lbl.setBackground(TABLE_HEADER_BG);
                    lbl.setForeground(TEXT);
                    lbl.setFont(FONT_BOLD);
                    lbl.setHorizontalAlignment(SwingConstants.CENTER);
                    lbl.setBorder(BorderFactory.createCompoundBorder(
                            BorderFactory.createMatteBorder(0, 0, 1, 0, GRID),
                            BorderFactory.createEmptyBorder(0, 12, 0, 12)));
                    return lbl;
                }
            });
        }
    }

    public static JScrollPane gulir(Component c) {
        JScrollPane sp = new JScrollPane(c);
        sp.setOpaque(true);
        sp.getViewport().setBackground(SURFACE);
        sp.setBorder(new RoundedBorder(BORDER, RADIUS_KONTROL));
        return sp;
    }

    public static JScrollPane gulirTabel(JTable t) {
        JViewport vp = new JViewport() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                int rowH = Math.max(1, t.getRowHeight());
                int visibleRows = t.getRowCount();
                int w = getWidth();
                int h = getHeight();

                int y = visibleRows * rowH;
                int r = visibleRows;
                while (y < h) {
                    int drawH = Math.min(rowH, h - y);
                    g2.setColor(r % 2 == 1 ? TABLE_STRIPE : SURFACE);
                    g2.fillRect(0, y, w, drawH);

                    g2.setColor(GRID);
                    g2.drawLine(0, y + drawH - 1, w, y + drawH - 1);
                    y += rowH;
                    r++;
                }

                int x = 0;
                int colCount = t.getColumnCount();
                for (int col = 0; col < colCount; col++) {
                    int colW = t.getColumnModel().getColumn(col).getWidth();
                    if (col == 0) {
                        g2.setColor(GRID);
                        g2.drawLine(0, 0, 0, h);
                    }
                    x += colW;
                    int lineX = (col == colCount - 1) ? Math.min(x - 1, w - 1) : x - 1;
                    g2.setColor(GRID);
                    g2.drawLine(lineX, 0, lineX, h);
                }
                g2.dispose();
            }
        };
        vp.setView(t);
        vp.setBackground(SURFACE);

        JScrollPane sp = new JScrollPane();
        sp.setViewport(vp);
        sp.setOpaque(true);
        sp.setBorder(new RoundedBorder(BORDER, RADIUS_KONTROL));
        return sp;
    }

    private static final class StripedCellRenderer extends DefaultTableCellRenderer {
        private final int align;

        private StripedCellRenderer(int align) {
            this.align = align;
            setHorizontalAlignment(align);
        }

        @Override
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
            setHorizontalAlignment(align);
            if (!isSelected) {
                c.setBackground(row % 2 == 1 ? TABLE_STRIPE : SURFACE);
                c.setForeground(TEXT);
            }
            int kiri = column == 0 ? 1 : 0;
            setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createMatteBorder(0, kiri, 1, 1, GRID),
                    BorderFactory.createEmptyBorder(0, 8, 0, 8)));
            return c;
        }
    }

    public static final class RoundedBorder implements Border {
        private final Color color;
        private final int radius;

        public RoundedBorder(Color color, int radius) {
            this.color = color;
            this.radius = radius;
        }

        @Override
        public void paintBorder(Component c, Graphics g, int x, int y, int width, int height) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1f));
            int arc = Math.min(radius * 2, Math.min(width, height));
            g2.drawRoundRect(x, y, width - 1, height - 1, arc, arc);
            g2.dispose();
        }

        @Override
        public Insets getBorderInsets(Component c) {
            int pad = Math.max(2, Math.min(radius / 2, 6));
            return new Insets(pad, pad, pad, pad);
        }

        @Override
        public boolean isBorderOpaque() {
            return false;
        }
    }
}