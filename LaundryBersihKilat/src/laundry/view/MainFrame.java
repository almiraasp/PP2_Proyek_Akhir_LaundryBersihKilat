package laundry.view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Icon;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JPopupMenu;
import javax.swing.SwingConstants;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import laundry.AppContext;
import laundry.model.Pengguna;
import laundry.view.component.BasePanel;
import laundry.view.component.UiKit;

public class MainFrame extends JFrame {

    private final List<JButton> tombolTab = new ArrayList<>();
    private final List<Component> halamanTab = new ArrayList<>();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel konten = new JPanel(cardLayout);
    private int indexAktif = 0;

    public MainFrame(AppContext ctx, Pengguna user, Runnable onLogout) {
        super("Bersih Kilat - Laundry Kiloan");

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        BufferedImage rawLogo = muatBufferedImageLogo();
        if (rawLogo != null) {
            setIconImage(rawLogo);
        }

        String nama = ekstrakString(user, "getNamaLengkap", "getNama", "getUsername");
        if (nama.isEmpty() && user != null) {
            nama = "User #" + ekstrakString(user, "getId");
        }
        if (nama.isEmpty() || nama.startsWith("laundry.model.Pengguna@")) {
            nama = "Pengguna";
        }

        String peran = ekstrakString(user, "getPeran", "getRole", "getLevel");

        String namaUpper = nama.trim().toUpperCase(Locale.ROOT);
        String peranUpper = peran.trim().toUpperCase(Locale.ROOT);
        if (namaUpper.contains("PETUGAS") || "KASIR".equals(peranUpper)) {
            nama = "PETUGAS";
        } else {
            nama = namaUpper;
        }

        List<String> judul = new ArrayList<>();
        judul.add("Penerimaan");
        halamanTab.add(new PenerimaanPanel(ctx));

        judul.add("Pengerjaan");
        halamanTab.add(new PengerjaanPanel(ctx));

        judul.add("Pembayaran");
        halamanTab.add(new PembayaranPanel(ctx));

        judul.add("Pengambilan");
        halamanTab.add(new PengambilanPanel(ctx));

        judul.add("Pelanggan");
        halamanTab.add(new PelangganPanel(ctx));

        if ("ADMIN".equalsIgnoreCase(peran)) {
            judul.add("Layanan");
            halamanTab.add(new LayananPanel(ctx));

            judul.add("Pengguna");
            halamanTab.add(new PenggunaPanel(ctx));
        }

        judul.add("Laporan");
        halamanTab.add(new LaporanPanel(ctx));

        konten.setOpaque(true);
        konten.setBackground(UiKit.PAGE_BG);

        JPanel navBar = new JPanel(new GridLayout(1, judul.size(), 0, 0));
        navBar.setOpaque(true);
        navBar.setBackground(UiKit.SURFACE);
        navBar.setBorder(BorderFactory.createMatteBorder(0, 0, 1, 0, UiKit.BORDER));

        for (int i = 0; i < judul.size(); i++) {
            final int idx = i;
            String key = "tab_" + i;
            konten.add(halamanTab.get(i), key);

            JButton btn = buatTab(judul.get(i));
            btn.addActionListener(e -> pilihTab(idx));
            tombolTab.add(btn);
            navBar.add(btn);
        }

        Icon logoIcon = buatIconLogo(rawLogo, 28);
        JLabel headerLabel = new JLabel(nama, logoIcon, SwingConstants.LEFT);
        headerLabel.setForeground(UiKit.TEXT);
        headerLabel.setFont(new Font("SansSerif", Font.BOLD, 13));
        headerLabel.setIconTextGap(10);
        headerLabel.setBorder(new EmptyBorder(0, 14, 0, 12));

        JPopupMenu menuAkun = new JPopupMenu();
        menuAkun.setBackground(UiKit.SURFACE);
        menuAkun.setBorder(BorderFactory.createLineBorder(UiKit.BORDER, 1));

        JMenuItem itemKeluarAkun = new JMenuItem("Keluar Akun");
        itemKeluarAkun.setFont(UiKit.FONT_BODY);
        itemKeluarAkun.setForeground(UiKit.TEXT);
        itemKeluarAkun.setBackground(UiKit.SURFACE);
        itemKeluarAkun.setBorder(new EmptyBorder(8, 14, 8, 18));
        itemKeluarAkun.addActionListener(e -> {
            dispose();
            if (onLogout != null) {
                onLogout.run();
            }
        });

        JMenuItem itemTutupAplikasi = new JMenuItem("Tutup Aplikasi");
        itemTutupAplikasi.setFont(UiKit.FONT_BODY);
        itemTutupAplikasi.setForeground(UiKit.ACCENT_DANGER);
        itemTutupAplikasi.setBackground(UiKit.SURFACE);
        itemTutupAplikasi.setBorder(new EmptyBorder(8, 14, 8, 18));
        itemTutupAplikasi.addActionListener(e -> System.exit(0));

        menuAkun.add(itemKeluarAkun);
        menuAkun.addSeparator();
        menuAkun.add(itemTutupAplikasi);

        JButton btnAkun = buatTombolDropdownAkun("Logout");
        btnAkun.addActionListener(e -> {
            int x = btnAkun.getWidth() - menuAkun.getPreferredSize().width;
            menuAkun.show(btnAkun, Math.min(0, x), btnAkun.getHeight() + 4);
        });

        JPanel aksiKanan = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 0));
        aksiKanan.setOpaque(false);
        aksiKanan.setBorder(new EmptyBorder(6, 0, 6, 12));
        aksiKanan.add(btnAkun);

        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(UiKit.HEADER_BLUE);
        header.setPreferredSize(new Dimension(0, 46));
        header.add(headerLabel, BorderLayout.CENTER);
        header.add(aksiKanan, BorderLayout.EAST);

        JPanel areaAtas = new JPanel(new BorderLayout());
        areaAtas.setOpaque(true);
        areaAtas.setBackground(UiKit.SURFACE);
        areaAtas.add(header, BorderLayout.NORTH);
        areaAtas.add(navBar, BorderLayout.CENTER);

        setLayout(new BorderLayout());
        add(areaAtas, BorderLayout.NORTH);
        add(konten, BorderLayout.CENTER);

        pilihTab(0);

        setPreferredSize(new Dimension(1100, 720));
        pack();
        setLocationRelativeTo(null);
    }

    private BufferedImage muatBufferedImageLogo() {
        String[] kandidatPath = {
            "/resources/images/Logo.png",
            "/laundry/assets/Logo.png",
            "/Logo.png"
        };

        for (String path : kandidatPath) {
            try (InputStream in = getClass().getResourceAsStream(path)) {
                if (in != null) {
                    BufferedImage img = ImageIO.read(in);
                    if (img != null) {
                        return img;
                    }
                }
            } catch (Exception ignored) {
            }
        }
        return null;
    }

    private Icon buatIconLogo(BufferedImage img, int ukuran) {
        if (img != null) {
            Image scaled = img.getScaledInstance(ukuran, ukuran, Image.SCALE_SMOOTH);
            return new ImageIcon(scaled);
        }

        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(UiKit.ACCENT);
                g2.fillOval(x, y, ukuran, ukuran);
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return ukuran;
            }

            @Override
            public int getIconHeight() {
                return ukuran;
            }
        };
    }

    private JButton buatTombolDropdownAkun(String teks) {
        JButton btn = new JButton(teks, new LogoutIcon(15, UiKit.TEXT));
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(UiKit.FONT_BOLD);
        btn.setForeground(UiKit.TEXT);
        btn.setHorizontalTextPosition(SwingConstants.LEFT);
        btn.setIconTextGap(6);
        btn.setMargin(new Insets(4, 10, 4, 10));
        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = b.getWidth();
                int h = b.getHeight();
                if (b.getModel().isPressed()) {
                    g2.setColor(new Color(0x0F, 0x29, 0x3A));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.14f));
                    g2.fillRoundRect(0, 0, w, h, 6, 6);
                } else if (b.getModel().isRollover()) {
                    g2.setColor(new Color(0x0F, 0x29, 0x3A));
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                    g2.fillRoundRect(0, 0, w, h, 6, 6);
                }

                g2.dispose();
                super.paint(g, c);
            }
        });
        return btn;
    }

    private static final class LogoutIcon implements Icon {
        private final int size;
        private final Color color;

        private LogoutIcon(int size, Color color) {
            this.size = size;
            this.color = color;
        }

        @Override
        public void paintIcon(Component c, Graphics g, int x, int y) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(color);
            g2.setStroke(new BasicStroke(1.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));

            int pad = 2;
            int doorW = (int) (size * 0.55f);
            int top = y + pad;
            int h = size - pad * 2;

            g2.drawLine(x + doorW, top, x + pad, top);
            g2.drawLine(x + pad, top, x + pad, top + h);
            g2.drawLine(x + pad, top + h, x + doorW, top + h);

            int midY = top + h / 2;
            int arrowStart = x + doorW / 2;
            int arrowEnd = x + size - pad;
            g2.drawLine(arrowStart, midY, arrowEnd, midY);
            g2.drawLine(arrowEnd - 3, midY - 3, arrowEnd, midY);
            g2.drawLine(arrowEnd - 3, midY + 3, arrowEnd, midY);

            g2.dispose();
        }

        @Override
        public int getIconWidth() {
            return size;
        }

        @Override
        public int getIconHeight() {
            return size;
        }
    }

    private JButton buatTab(String teks) {
        JButton btn = new JButton(teks);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setPreferredSize(new Dimension(0, 44));
        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = b.getWidth();
                int h = b.getHeight();
                boolean aktif = Boolean.TRUE.equals(b.getClientProperty("aktif"));

                if (aktif) {
                    g2.setColor(new Color(0xE8, 0xF6, 0xFC));
                    g2.fillRect(0, 0, w, h);
                    g2.setColor(UiKit.ACCENT);
                    g2.fillRect(0, h - 3, w, 3);
                } else if (b.getModel().isRollover() || b.getModel().isPressed()) {
                    g2.setColor(new Color(0xF3, 0xFA, 0xFE));
                    g2.fillRect(0, 0, w, h);
                }

                g2.dispose();
                super.paint(g, c);
            }
        });
        return btn;
    }

    private void pilihTab(int idx) {
        if (idx < 0 || idx >= halamanTab.size()) {
            return;
        }
        indexAktif = idx;
        for (int i = 0; i < tombolTab.size(); i++) {
            JButton btn = tombolTab.get(i);
            boolean aktif = (i == idx);
            btn.putClientProperty("aktif", aktif);
            btn.setFont(aktif ? UiKit.FONT_BOLD : UiKit.FONT_BODY);
            btn.setForeground(aktif ? UiKit.TEXT : UiKit.TEXT_MUTED);
            btn.repaint();
        }
        cardLayout.show(konten, "tab_" + idx);
        Component panel = halamanTab.get(idx);
        if (panel instanceof BasePanel) {
            ((BasePanel) panel).segarkanData();
        }
    }

    private static String ekstrakString(Object target, String... methodNames) {
        if (target == null) {
            return "";
        }

        for (String name : methodNames) {
            try {
                Method m = target.getClass().getMethod(name);
                Object val = m.invoke(target);
                if (val != null) {
                    return String.valueOf(val);
                }
            } catch (ReflectiveOperationException ignored) {
            }
        }

        return "";
    }
}