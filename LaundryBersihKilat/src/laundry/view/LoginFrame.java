package laundry.view;

import java.awt.AlphaComposite;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Component;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.awt.Shape;
import java.awt.font.FontRenderContext;
import java.awt.font.GlyphVector;
import java.awt.font.TextAttribute;
import java.awt.geom.AffineTransform;
import java.awt.geom.GeneralPath;
import java.awt.geom.Rectangle2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.InputStream;
import java.util.HashMap;
import java.util.Map;
import java.util.function.Consumer;
import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import laundry.model.Pengguna;
import laundry.service.AuthService;
import laundry.view.component.UiKit;

public class LoginFrame extends JFrame {

    private static final Color PILL_BG = new Color(0xE6, 0xF2, 0xFA);
    private static final Color PILL_FOCUS_BG = new Color(0xD8, 0xEC, 0xF9);
    private static final Color PILL_BORDER = new Color(0xC6, 0xE1, 0xF2);
    private static final Color PILL_FOCUS_BORDER = new Color(0x1D, 0xA1, 0xF2);

    private final AuthService authService;
    private final Consumer<Pengguna> onLoginSuccess;

    private final PillTextField txtUsername = new PillTextField();
    private final PillPasswordField txtPassword = new PillPasswordField();
    private final JButton btnMasuk = buatTombolMasuk("Masuk");

    public LoginFrame(AuthService authService, Consumer<Pengguna> onLoginSuccess) {
        super("Bersih Kilat - Login");
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        BufferedImage rawLogo = muatLogo();
        if (rawLogo != null) {
            setIconImage(rawLogo);
        }

        PanelLatarLogin root = new PanelLatarLogin(rawLogo);
        root.setLayout(null);
        JPanel formPanel = buatPanelForm();
        root.add(formPanel);

        root.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = root.getWidth();
                int h = root.getHeight();
                float waveEdge = estimasiTepiGelombang(w, h);

                int putihStart = (int) (waveEdge + 24);
                int putihWidth = Math.max(260, w - putihStart - 24);

                int formW = Math.max(260, Math.min(370, putihWidth - 32));
                int formH = 310;

                int formX = putihStart + (putihWidth - formW) / 2;
                int formY = Math.max(24, (h - formH) / 2);

                formPanel.setBounds(formX, formY, formW, formH);
                formPanel.revalidate();
            }
        });

        setContentPane(root);
        setMinimumSize(new Dimension(880, 560));
        setPreferredSize(new Dimension(1220, 720));
        pack();
        setLocationRelativeTo(null);

        getRootPane().setDefaultButton(btnMasuk);
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());
        txtPassword.addActionListener(e -> masuk());
        btnMasuk.addActionListener(e -> masuk());
    }

    private static float estimasiTepiGelombang(int w, int h) {
        float baseX = w * 0.57f;
        return baseX + 18f;
    }

    private JPanel buatPanelForm() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setOpaque(false);

        GridBagConstraints g = new GridBagConstraints();
        g.gridx = 0;
        g.weightx = 1.0;
        g.fill = GridBagConstraints.HORIZONTAL;
        g.anchor = GridBagConstraints.WEST;

        JLabel lblUser = new JLabel("Username");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblUser.setForeground(UiKit.TEXT);
        g.gridy = 0;
        g.insets = new Insets(0, 0, 10, 0);
        form.add(lblUser, g);

        txtUsername.setPreferredSize(new Dimension(0, 50));
        g.gridy = 1;
        g.insets = new Insets(0, 0, 22, 0);
        form.add(txtUsername, g);

        JLabel lblPass = new JLabel("Password");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 15));
        lblPass.setForeground(UiKit.TEXT);
        g.gridy = 2;
        g.insets = new Insets(0, 0, 10, 0);
        form.add(lblPass, g);

        txtPassword.setPreferredSize(new Dimension(0, 50));
        g.gridy = 3;
        g.insets = new Insets(0, 0, 32, 0);
        form.add(txtPassword, g);

        btnMasuk.setPreferredSize(new Dimension(0, 52));
        g.gridy = 4;
        g.insets = new Insets(0, 0, 0, 0);
        form.add(btnMasuk, g);

        return form;
    }

    private static void gambarPillBackground(Graphics g, JComponent c, boolean focused) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = c.getWidth();
        int h = c.getHeight();
        float arc = h;

        g2.setColor(focused ? PILL_FOCUS_BG : PILL_BG);
        g2.fill(new RoundRectangle2D.Float(0, 0, w, h, arc, arc));

        g2.setColor(focused ? PILL_FOCUS_BORDER : PILL_BORDER);
        g2.setStroke(new BasicStroke(focused ? 1.6f : 1.1f));
        g2.draw(new RoundRectangle2D.Float(0.8f, 0.8f, w - 1.6f, h - 1.6f, arc, arc));

        g2.dispose();
    }

    private static final class PillTextField extends JTextField {

        PillTextField() {
            setOpaque(false);
            setFont(new Font("SansSerif", Font.PLAIN, 14));
            setForeground(UiKit.TEXT);
            setCaretColor(UiKit.TEXT);
            setBackground(PILL_BG);
            setBorder(new EmptyBorder(0, 20, 0, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            gambarPillBackground(g, this, hasFocus());
            super.paintComponent(g);
        }
    }

    private static final class PillPasswordField extends JPasswordField {

        PillPasswordField() {
            setOpaque(false);
            setFont(new Font("SansSerif", Font.PLAIN, 14));
            setForeground(UiKit.TEXT);
            setCaretColor(UiKit.TEXT);
            setBackground(PILL_BG);
            setBorder(new EmptyBorder(0, 20, 0, 20));
        }

        @Override
        protected void paintComponent(Graphics g) {
            gambarPillBackground(g, this, hasFocus());
            super.paintComponent(g);
        }
    }

    private static final class PanelLatarLogin extends JPanel {

        private final BufferedImage rawLogo;

        PanelLatarLogin(BufferedImage rawLogo) {
            this.rawLogo = rawLogo;
            setOpaque(true);
            setBackground(Color.WHITE);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            float baseX = w * 0.57f;

            GeneralPath waveBack = new GeneralPath();
            waveBack.moveTo(0, 0);
            waveBack.lineTo(baseX + 46, 0);
            waveBack.curveTo(baseX - 42, h * 0.25f, baseX + 104, h * 0.62f, baseX + 28, h);
            waveBack.lineTo(0, h);
            waveBack.closePath();
            g2.setColor(new Color(0xE1, 0xF3, 0xFC));
            g2.fill(waveBack);

            GeneralPath waveMain = new GeneralPath();
            waveMain.moveTo(0, 0);
            waveMain.lineTo(baseX, 0);
            waveMain.curveTo(baseX - 84, h * 0.26f, baseX + 58, h * 0.64f, baseX - 16, h);
            waveMain.lineTo(0, h);
            waveMain.closePath();
            g2.setColor(new Color(0x9F, 0xD7, 0xF2));
            g2.fill(waveMain);

            Shape oldClip = g2.getClip();
            g2.setClip(waveMain);

            int cx = (int) (baseX * 0.48f);
            int cy = (int) (h * 0.28f);

            int acuan = Math.min((int) (baseX * 0.72f), (int) (h * 0.50f));
            int logoDiam = Math.max(195, Math.min(305, (int) (acuan * 0.68f)));
            int haloDalam = (int) (logoDiam * 1.24f);
            int haloLuar = (int) (logoDiam * 1.46f);

            g2.setColor(new Color(255, 255, 255, 42));
            g2.fillOval(cx - haloLuar / 2, cy - haloLuar / 2, haloLuar, haloLuar);

            g2.setColor(new Color(255, 255, 255, 68));
            g2.fillOval(cx - haloDalam / 2, cy - haloDalam / 2, haloDalam, haloDalam);

            int bingkaiDiam = logoDiam + 16;
            g2.setColor(Color.WHITE);
            g2.fillOval(cx - bingkaiDiam / 2, cy - bingkaiDiam / 2, bingkaiDiam, bingkaiDiam);

            if (rawLogo != null) {
                Image scaled = rawLogo.getScaledInstance(logoDiam, logoDiam, Image.SCALE_SMOOTH);
                g2.drawImage(scaled, cx - logoDiam / 2, cy - logoDiam / 2, null);
            } else {
                g2.setColor(new Color(0x1D, 0xA1, 0xF2));
                g2.fillOval(cx - logoDiam / 2, cy - logoDiam / 2, logoDiam, logoDiam);
            }

            // Gelembung dekorasi sisi kiri
            g2.setColor(new Color(255, 255, 255, 195));
            g2.setStroke(new BasicStroke(3.4f));
            g2.drawOval(34, 34, 54, 54);
            g2.setStroke(new BasicStroke(2.4f));
            g2.drawOval(94, 18, 24, 24);

            g2.setStroke(new BasicStroke(2.8f));
            g2.drawOval(Math.max(40, (int) (baseX - 115)), 68, 32, 32);

            g2.setStroke(new BasicStroke(3.0f));
            g2.drawOval(42, h - 92, 36, 36);

            g2.setStroke(new BasicStroke(3.4f));
            g2.drawOval(cx - 20, h - 68, 54, 54);

            // Judul 2 baris: LAUNDRY / BERSIH KILAT (lebih lega, tracking huruf, ukuran pas) + kilat utuh
            String baris1 = "LAUNDRY";
            String baris2 = "BERSIH KILAT";

            int bawahLogo = cy + bingkaiDiam / 2;
            int batasBawah = h - 58;
            int ruangTersedia = Math.max(150, batasBawah - bawahLogo);
            int maxLebarTeks = Math.max(280, (int) (baseX * 0.86f));

            int ukuranFont = Math.max(42, Math.min(74, (int) (ruangTersedia * 0.28f)));
            AffineTransform shear = AffineTransform.getShearInstance(-0.22, 0.0);
            FontRenderContext frc = g2.getFontRenderContext();

            Font fontJudul = buatFontJudul(ukuranFont, shear);
            GlyphVector gv1 = fontJudul.createGlyphVector(frc, baris1);
            GlyphVector gv2 = fontJudul.createGlyphVector(frc, baris2);
            Rectangle2D b1 = gv1.getVisualBounds();
            Rectangle2D b2 = gv2.getVisualBounds();

            double lebarTerbesar = Math.max(b1.getWidth(), b2.getWidth());
            if (lebarTerbesar > maxLebarTeks) {
                float rasio = (float) (maxLebarTeks / lebarTerbesar);
                ukuranFont = Math.max(32, Math.round(ukuranFont * rasio));
                fontJudul = buatFontJudul(ukuranFont, shear);
                gv1 = fontJudul.createGlyphVector(frc, baris1);
                gv2 = fontJudul.createGlyphVector(frc, baris2);
                b1 = gv1.getVisualBounds();
                b2 = gv2.getVisualBounds();
            }

            float scale = ukuranFont / 58f;
            float jarakBaris = (float) (b1.getHeight() + 38f * scale);
            float tinggiBolt = 36f * scale;
            float tinggiBlok = jarakBaris + (float) b2.getHeight() + 26f * scale + tinggiBolt;
            float topBlok = bawahLogo + (ruangTersedia - tinggiBlok) * 0.45f;

            float x1 = cx - (float) (b1.getX() + b1.getWidth() / 2.0);
            float y1 = topBlok - (float) b1.getY();

            float x2 = cx - (float) (b2.getX() + b2.getWidth() / 2.0);
            float y2 = y1 + jarakBaris;

            Shape shape1 = gv1.getOutline(x1, y1);
            Shape shape2 = gv2.getOutline(x2, y2);

            gambarTeksBerbayang(g2, shape1, scale);
            gambarTeksBerbayang(g2, shape2, scale);

            // Kilat beneran di bawah BERSIH KILAT (tidak patah/terpotong)
            Rectangle2D bounds2 = shape2.getBounds2D();
            int boltWidth = Math.max(230, (int) (bounds2.getWidth() * 1.05f));
            float boltY = (float) bounds2.getMaxY() + (28f * scale);
            gambarKilatUtuh(g2, cx, boltY, boltWidth, scale);

            g2.setClip(oldClip);

            // Gelembung dekorasi sisi kanan
            Color ring = new Color(0xC9, 0xE8, 0xF8);
            g2.setColor(ring);
            g2.setStroke(new BasicStroke(3.2f));
            g2.drawOval(w - 86, 26, 54, 54);
            g2.setStroke(new BasicStroke(2.4f));
            g2.drawOval(w - 116, 12, 24, 24);

            g2.setStroke(new BasicStroke(3.0f));
            g2.drawOval(w - 72, h - 96, 48, 48);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(w - 110, h - 52, 22, 22);

            g2.dispose();
        }

        private static Font buatFontJudul(int ukuranFont, AffineTransform shear) {
            Map<TextAttribute, Object> attrs = new HashMap<>();
            attrs.put(TextAttribute.FAMILY, "SansSerif");
            attrs.put(TextAttribute.WEIGHT, TextAttribute.WEIGHT_BOLD);
            attrs.put(TextAttribute.SIZE, (float) ukuranFont);
            attrs.put(TextAttribute.TRACKING, 0.045f);
            attrs.put(TextAttribute.TRANSFORM, shear);
            return Font.getFont(attrs);
        }

        private static void gambarTeksBerbayang(Graphics2D g2, Shape shape, float scale) {
            BasicStroke tebal = new BasicStroke(3.0f * scale, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND);

            Shape sFar = AffineTransform.getTranslateInstance(6.0f * scale, 9.5f * scale).createTransformedShape(shape);
            g2.setColor(new Color(0x11, 0x6A, 0xA3, 175));
            g2.fill(sFar);
            g2.setStroke(tebal);
            g2.draw(sFar);

            Shape sNear = AffineTransform.getTranslateInstance(2.8f * scale, 4.8f * scale).createTransformedShape(shape);
            g2.setColor(new Color(0x24, 0x99, 0xDF, 200));
            g2.fill(sNear);
            g2.setStroke(tebal);
            g2.draw(sNear);

            g2.setColor(Color.WHITE);
            g2.fill(shape);
            g2.setStroke(tebal);
            g2.draw(shape);
        }

        private static GeneralPath buatBentukKilat(int cx, float y, int width, float scale) {
            float half = width * 0.5f;
            float left = cx - half;
            float right = cx + half;

            // Sayap meruncing kiri -> zig-zag petir menyatu di tengah -> sayap meruncing kanan
            GeneralPath p = new GeneralPath();
            p.moveTo(left, y + 3.0f * scale);
            p.lineTo(cx - 28f * scale, y + 0.5f * scale);
            p.lineTo(cx + 20f * scale, y - 13.0f * scale);
            p.lineTo(cx + 5f * scale, y - 1.5f * scale);
            p.lineTo(cx + 26f * scale, y - 1.0f * scale);
            p.lineTo(right, y + 2.5f * scale);
            p.lineTo(cx + 22f * scale, y + 5.5f * scale);
            p.lineTo(cx - 2f * scale, y + 5.2f * scale);
            p.lineTo(cx - 20f * scale, y + 17.5f * scale);
            p.lineTo(cx - 9f * scale, y + 5.5f * scale);
            p.lineTo(cx - 34f * scale, y + 5.0f * scale);
            p.closePath();
            return p;
        }

        private static void gambarKilatUtuh(Graphics2D g2, int cx, float y, int width, float scale) {
            GeneralPath shadow = buatBentukKilat(cx + (int) (3.5f * scale), y + 6.5f * scale, width, scale);
            g2.setColor(new Color(0x11, 0x6A, 0xA3, 170));
            g2.fill(shadow);

            GeneralPath bolt = buatBentukKilat(cx, y, width, scale);
            g2.setColor(Color.WHITE);
            g2.fill(bolt);
        }
    }

    private static JButton buatTombolMasuk(String teks) {
        JButton btn = new JButton(teks);
        btn.setOpaque(false);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setFont(new Font("SansSerif", Font.BOLD, 16));
        btn.setForeground(Color.WHITE);
        btn.setHorizontalAlignment(SwingConstants.CENTER);
        btn.setUI(new BasicButtonUI() {
            @Override
            public void paint(Graphics g, JComponent c) {
                JButton b = (JButton) c;
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                Color base = !b.isEnabled()
                        ? new Color(0x8B, 0xC9, 0xEE)
                        : (b.getModel().isPressed()
                                ? new Color(0x16, 0x82, 0xC7)
                                : (b.getModel().isRollover()
                                        ? new Color(0x28, 0xA9, 0xF5)
                                        : new Color(0x1D, 0xA1, 0xF2)));

                g2.setColor(base);
                g2.fill(new RoundRectangle2D.Float(0, 0, b.getWidth(), b.getHeight(), b.getHeight(), b.getHeight()));

                if (b.getModel().isPressed()) {
                    g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, 0.08f));
                }

                g2.dispose();
                super.paint(g, c);
            }
        });
        return btn;
    }

    private void masuk() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());

        btnMasuk.setEnabled(false);
        txtUsername.setEnabled(false);
        txtPassword.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return authService.login(u, p);
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
                txtUsername.setEnabled(true);
                txtPassword.setEnabled(true);
                setCursor(Cursor.getDefaultCursor());
                try {
                    Pengguna user = get();
                    if (user == null) {
                        JOptionPane.showMessageDialog(
                                LoginFrame.this,
                                "Username atau kata sandi salah.",
                                "Login Gagal",
                                JOptionPane.WARNING_MESSAGE
                        );
                        txtPassword.setText("");
                        txtPassword.requestFocusInWindow();
                        return;
                    }
                    dispose();
                    if (onLoginSuccess != null) {
                        onLoginSuccess.accept(user);
                    }
                } catch (Exception ex) {
                    JOptionPane.showMessageDialog(
                            LoginFrame.this,
                            "Gagal login: " + ex.getMessage(),
                            "Error",
                            JOptionPane.ERROR_MESSAGE
                    );
                    txtPassword.setText("");
                    txtPassword.requestFocusInWindow();
                }
            }
        }.execute();
    }

    private BufferedImage muatLogo() {
        String[] kandidat = {
            "/resources/images/Logo.png",
            "/laundry/assets/Logo.png",
            "/Logo.png"
        };
        for (String path : kandidat) {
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
}