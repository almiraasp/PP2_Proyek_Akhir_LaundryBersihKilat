package laundry.view;

import laundry.model.Pengguna;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.FocusAdapter;
import java.awt.event.FocusEvent;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.geom.GeneralPath;
import java.awt.geom.RoundRectangle2D;
import java.net.URL;
import java.util.function.Consumer;

public class LoginFrame extends JFrame {
    // Palet putih & biru muda (selaras logo Bersih Kilat)
    private static final Color SKY_LIGHT = new Color(186, 230, 253);   // #BAE6FD
    private static final Color SKY_MID = new Color(56, 189, 248);      // #38BDF8
    private static final Color BLUE_ACTION = new Color(2, 132, 199);   // #0284C7
    private static final Color BLUE_HOVER = new Color(3, 105, 161);    // #0369A1
    private static final Color WHITE = Color.WHITE;
    private static final Color TEXT_DARK = new Color(15, 23, 42);
    private static final Color TEXT_MUTED = new Color(100, 116, 139);
    private static final Color LINE_IDLE = new Color(186, 230, 253);
    private static final Color ERROR_RED = new Color(220, 38, 38);

    private final JTextField txtUsername = new JTextField();
    private final JPasswordField txtPassword = new JPasswordField();
    private final JButton btnTogglePass = new JButton("Lihat");
    private final PillButton btnLogin = new PillButton("MASUK", BLUE_ACTION, BLUE_HOVER, WHITE);
    private final PillButton btnReset = new PillButton("BERSIHKAN", new Color(240, 249, 255), new Color(224, 242, 254), BLUE_ACTION);
    private final JLabel lblStatus = new JLabel(" ");

    private final AuthService authService;
    private final Consumer<Pengguna> onLoginSuccess;
    private boolean showPassword = false;

    public LoginFrame(AuthService authService, Consumer<Pengguna> onLoginSuccess) {
        super("Login - Laundry Bersih Kilat");
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;
        initUi();
    }

    private void initUi() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(900, 520);
        setMinimumSize(new Dimension(800, 480));
        setLocationRelativeTo(null);

        JPanel canvas = new JPanel(null) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Dasar putih bersih
                g2.setColor(WHITE);
                g2.fillRect(0, 0, w, h);

                // Area biru muda melengkung di sisi kanan (mirip referensi wave)
                GeneralPath wave = new GeneralPath();
                wave.moveTo(w * 0.56f, 0);
                wave.curveTo(w * 0.43f, h * 0.22f, w * 0.69f, h * 0.46f, w * 0.50f, h * 0.72f);
                wave.curveTo(w * 0.42f, h * 0.85f, w * 0.48f, h * 0.95f, w * 0.53f, h);
                wave.lineTo(w, h);
                wave.lineTo(w, 0);
                wave.closePath();

                GradientPaint gp = new GradientPaint(w * 0.5f, 0, SKY_LIGHT, w, h, SKY_MID);
                g2.setPaint(gp);
                g2.fill(wave);

                // Aksen bubble lembut di area biru muda
                g2.setColor(new Color(255, 255, 255, 95));
                g2.fillOval((int) (w * 0.74f), (int) (h * 0.14f), 96, 96);
                g2.setColor(new Color(255, 255, 255, 65));
                g2.fillOval((int) (w * 0.62f), (int) (h * 0.58f), 140, 140);
                g2.setColor(new Color(2, 132, 199, 32));
                g2.fillOval((int) (w * 0.84f), (int) (h * 0.74f), 74, 74);

                g2.dispose();
            }
        };

        // Header logo di kiri atas
        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        brandBox.setBounds(44, 28, 360, 68);

        ImageIcon icon = loadLogo(64, 64);
        JLabel lblLogo = new JLabel();
        if (icon != null) {
            lblLogo.setIcon(icon);
        } else {
            lblLogo.setText("BK");
            lblLogo.setFont(new Font("SansSerif", Font.BOLD, 20));
            lblLogo.setForeground(BLUE_ACTION);
        }

        JPanel brandText = new JPanel();
        brandText.setOpaque(false);
        brandText.setLayout(new BoxLayout(brandText, BoxLayout.Y_AXIS));
        JLabel lblName = new JLabel("BERSIH KILAT");
        lblName.setFont(new Font("SansSerif", Font.BOLD, 18));
        lblName.setForeground(BLUE_ACTION);
        JLabel lblSub = new JLabel("Laundry Management System");
        lblSub.setFont(new Font("SansSerif", Font.PLAIN, 11));
        lblSub.setForeground(TEXT_MUTED);
        brandText.add(lblName);
        brandText.add(lblSub);

        brandBox.add(lblLogo);
        brandBox.add(brandText);
        canvas.add(brandBox);

        // Form login di sisi kiri
        JPanel form = new JPanel();
        form.setOpaque(false);
        form.setLayout(new BoxLayout(form, BoxLayout.Y_AXIS));
        form.setBounds(48, 122, 375, 315);

        JLabel title = new JLabel("Masuk Akun");
        title.setFont(new Font("SansSerif", Font.BOLD, 24));
        title.setForeground(TEXT_DARK);
        title.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblUser = new JLabel("USERNAME");
        lblUser.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblUser.setForeground(TEXT_MUTED);
        lblUser.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleUnderlineField(txtUsername);
        txtUsername.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        txtUsername.setAlignmentX(Component.LEFT_ALIGNMENT);

        JLabel lblPass = new JLabel("KATA SANDI");
        lblPass.setFont(new Font("SansSerif", Font.BOLD, 11));
        lblPass.setForeground(TEXT_MUTED);
        lblPass.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel passRow = new JPanel(new BorderLayout(8, 0));
        passRow.setOpaque(false);
        passRow.setMaximumSize(new Dimension(Integer.MAX_VALUE, 36));
        passRow.setAlignmentX(Component.LEFT_ALIGNMENT);

        styleUnderlineField(txtPassword);
        btnTogglePass.setFont(new Font("SansSerif", Font.BOLD, 11));
        btnTogglePass.setForeground(BLUE_ACTION);
        btnTogglePass.setContentAreaFilled(false);
        btnTogglePass.setBorderPainted(false);
        btnTogglePass.setFocusPainted(false);
        btnTogglePass.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnTogglePass.addActionListener(e -> togglePassword());

        passRow.add(txtPassword, BorderLayout.CENTER);
        passRow.add(btnTogglePass, BorderLayout.EAST);

        lblStatus.setFont(new Font("SansSerif", Font.PLAIN, 12));
        lblStatus.setForeground(ERROR_RED);
        lblStatus.setAlignmentX(Component.LEFT_ALIGNMENT);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnRow.setOpaque(false);
        btnRow.setAlignmentX(Component.LEFT_ALIGNMENT);
        btnLogin.setPreferredSize(new Dimension(135, 40));
        btnReset.setPreferredSize(new Dimension(125, 40));
        btnLogin.addActionListener(e -> handleLogin());
        btnReset.addActionListener(e -> {
            txtUsername.setText("");
            txtPassword.setText("");
            lblStatus.setText(" ");
            txtUsername.requestFocusInWindow();
        });
        btnRow.add(btnLogin);
        btnRow.add(btnReset);

        form.add(title);
        form.add(Box.createVerticalStrut(22));
        form.add(lblUser);
        form.add(txtUsername);
        form.add(Box.createVerticalStrut(18));
        form.add(lblPass);
        form.add(passRow);
        form.add(Box.createVerticalStrut(10));
        form.add(lblStatus);
        form.add(Box.createVerticalStrut(16));
        form.add(btnRow);
        canvas.add(form);

        // Info singkat di sisi kanan (area biru muda)
        JPanel info = new JPanel();
        info.setOpaque(false);
        info.setLayout(new BoxLayout(info, BoxLayout.Y_AXIS));
        info.setBounds(560, 175, 290, 180);

        JLabel infoTitle = new JLabel("Cepat • Bersih • Terdata");
        infoTitle.setFont(new Font("SansSerif", Font.BOLD, 20));
        infoTitle.setForeground(TEXT_DARK);

        JLabel infoDesc = new JLabel("<html>Pantau cucian masuk, antrean setrika,<br>pembayaran, hingga pengambilan dalam<br>satu layar kerja.</html>");
        infoDesc.setFont(new Font("SansSerif", Font.PLAIN, 13));
        infoDesc.setForeground(new Color(30, 58, 95));
        infoDesc.setBorder(new EmptyBorder(10, 0, 0, 0));

        info.add(infoTitle);
        info.add(infoDesc);
        canvas.add(info);

        // Reposisi ringan saat window di-resize
        canvas.addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                int w = canvas.getWidth();
                int h = canvas.getHeight();
                info.setBounds((int) (w * 0.62f), (int) (h * 0.34f), Math.max(200, (int) (w * 0.32f)), 180);
                form.setBounds(48, Math.max(105, (int) (h * 0.23f)), Math.min(390, (int) (w * 0.43f)), 325);
            }
        });

        setContentPane(canvas);
        getRootPane().setDefaultButton(btnLogin);
    }

    private void styleUnderlineField(JTextField field) {
        field.setFont(new Font("SansSerif", Font.PLAIN, 14));
        field.setForeground(TEXT_DARK);
        field.setOpaque(false);
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 2, 0, LINE_IDLE),
                new EmptyBorder(6, 2, 6, 2)
        ));
        field.addFocusListener(new FocusAdapter() {
            @Override
            public void focusGained(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, BLUE_ACTION),
                        new EmptyBorder(6, 2, 6, 2)
                ));
            }

            @Override
            public void focusLost(FocusEvent e) {
                field.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, LINE_IDLE),
                        new EmptyBorder(6, 2, 6, 2)
                ));
            }
        });
    }

    private void togglePassword() {
        showPassword = !showPassword;
        txtPassword.setEchoChar(showPassword ? (char) 0 : '•');
        btnTogglePass.setText(showPassword ? "Tutup" : "Lihat");
    }

    private ImageIcon loadLogo(int maxW, int maxH) {
        URL url = getClass().getResource("/laundry/assets/logo.png");
        if (url == null) return null;
        ImageIcon raw = new ImageIcon(url);
        if (raw.getIconWidth() <= 0 || raw.getIconHeight() <= 0) return null;
        double scale = Math.min((double) maxW / raw.getIconWidth(), (double) maxH / raw.getIconHeight());
        Image scaled = raw.getImage().getScaledInstance(
                (int) Math.round(raw.getIconWidth() * scale),
                (int) Math.round(raw.getIconHeight() * scale),
                Image.SCALE_SMOOTH
        );
        return new ImageIcon(scaled);
    }

    private void handleLogin() {
        String user = txtUsername.getText().trim();
        String pass = new String(txtPassword.getPassword());
        if (user.isEmpty() || pass.isEmpty()) {
            lblStatus.setForeground(ERROR_RED);
            lblStatus.setText("Username dan kata sandi wajib diisi.");
            return;
        }
        btnLogin.setEnabled(false);
        lblStatus.setForeground(BLUE_ACTION);
        lblStatus.setText("Memverifikasi akun...");

        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return authService.authenticate(user, pass);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    Pengguna pengguna = get();
                    if (pengguna == null) {
                        lblStatus.setForeground(ERROR_RED);
                        lblStatus.setText("Username atau kata sandi salah.");
                        return;
                    }
                    dispose();
                    onLoginSuccess.accept(pengguna);
                } catch (Exception ex) {
                    lblStatus.setForeground(ERROR_RED);
                    lblStatus.setText("Gagal login: " + ex.getMessage());
                }
            }
        }.execute();
    }

    private static class PillButton extends JButton {
        private final Color normalColor;
        private final Color hoverColor;
        private Color currentColor;

        PillButton(String text, Color normalColor, Color hoverColor, Color fg) {
            super(text);
            this.normalColor = normalColor;
            this.hoverColor = hoverColor;
            this.currentColor = normalColor;
            setForeground(fg);
            setFont(new Font("SansSerif", Font.BOLD, 12));
            setContentAreaFilled(false);
            setBorderPainted(false);
            setFocusPainted(false);
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mouseEntered(MouseEvent e) {
                    if (isEnabled()) { currentColor = hoverColor; repaint(); }
                }

                @Override
                public void mouseExited(MouseEvent e) {
                    currentColor = normalColor; repaint();
                }
            });
        }

        @Override
        protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(isEnabled() ? currentColor : new Color(203, 213, 225));
            g2.fill(new RoundRectangle2D.Float(0, 0, getWidth(), getHeight(), getHeight(), getHeight()));
            g2.dispose();
            super.paintComponent(g);
        }
    }
}