package laundry.view;

import java.awt.BorderLayout;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.util.function.Consumer;
import javax.swing.JButton;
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
import laundry.model.Pengguna;
import laundry.model.Peran;

public class LoginFrame extends JFrame {
    private final AuthService authService;
    private final Consumer<Pengguna> onLoginSuccess;

    private final JTextField txtUsername = new JTextField(18);
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JButton btnMasuk = new JButton("Masuk");

    public LoginFrame() {
        this(defaultAuthService(), pengguna -> {
            MainFrame menu = new MainFrame(pengguna, () -> new LoginFrame().setVisible(true));
            menu.setVisible(true);
        });
    }

    public LoginFrame(AuthService authService, Consumer<Pengguna> onLoginSuccess) {
        super("Bersih Kilat - Login");
        this.authService = authService;
        this.onLoginSuccess = onLoginSuccess;

        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        JLabel judul = new JLabel("LAUNDRY BERSIH KILAT", SwingConstants.CENTER);
        judul.setFont(judul.getFont().deriveFont(Font.BOLD, 18f));

        JPanel form = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0; gbc.gridy = 0;
        form.add(new JLabel("Username"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        form.add(txtUsername, gbc);

        gbc.gridx = 0; gbc.gridy = 1; gbc.fill = GridBagConstraints.NONE; gbc.weightx = 0;
        form.add(new JLabel("Kata sandi"), gbc);
        gbc.gridx = 1; gbc.fill = GridBagConstraints.HORIZONTAL; gbc.weightx = 1.0;
        form.add(txtPassword, gbc);

        JPanel bawah = new JPanel();
        bawah.add(btnMasuk);

        JPanel isi = new JPanel(new BorderLayout(8, 8));
        isi.setBorder(new EmptyBorder(16, 20, 16, 20));
        isi.add(judul, BorderLayout.NORTH);
        isi.add(form, BorderLayout.CENTER);
        isi.add(bawah, BorderLayout.SOUTH);

        setContentPane(isi);
        getRootPane().setDefaultButton(btnMasuk);
        btnMasuk.addActionListener(e -> masuk());

        pack();
        setResizable(false);
        setLocationRelativeTo(null);
    }

    private static AuthService defaultAuthService() {
        return (username, password) -> {
            if ("admin".equals(username) && "admin123".equals(password)) {
                Pengguna p = new Pengguna();
                p.setId(1);
                p.setUsername("admin");
                p.setNamaLengkap("Administrator");
                p.setPeran(Peran.ADMIN);
                return p;
            }
            if ("petugas".equals(username) && "petugas123".equals(password)) {
                Pengguna p = new Pengguna();
                p.setId(2);
                p.setUsername("petugas");
                p.setNamaLengkap("Petugas Kasir");
                p.setPeran(Peran.PETUGAS);
                return p;
            }
            return null;
        };
    }

    private void masuk() {
        String u = txtUsername.getText().trim();
        String p = new String(txtPassword.getPassword());

        btnMasuk.setEnabled(false);
        setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));

        new SwingWorker<Pengguna, Void>() {
            @Override
            protected Pengguna doInBackground() throws Exception {
                return authService.authenticate(u, p);
            }

            @Override
            protected void done() {
                btnMasuk.setEnabled(true);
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
                }
            }
        }.execute();
    }
}