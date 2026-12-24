package laundry.view;

import laundry.model.Pengguna;

import javax.swing.*;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

public class MainMenuFrame extends JFrame {
    private static final String ROUTE_DASHBOARD = "dashboard";
    private static final String ROUTE_PELANGGAN = "pelanggan";
    private static final String ROUTE_TRANSAKSI = "transaksi";
    private static final String ROUTE_PENGERJAAN = "pengerjaan";
    private static final String ROUTE_PEMBAYARAN = "pembayaran";
    private static final String ROUTE_PENGAMBILAN = "pengambilan";
    private static final String ROUTE_LAPORAN = "laporan";

    private final Pengguna currentUser;
    private final Runnable onLogout;
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    public MainMenuFrame(Pengguna currentUser, Runnable onLogout) {
        super("Bersih Kilat - Menu Utama");
        this.currentUser = currentUser;
        this.onLogout = onLogout;
        initUi();
        applyRoleAccess();
        navigateTo(ROUTE_DASHBOARD);
    }

    private void initUi() {
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1024, 640);
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());

        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(12, 10, 12, 10));
        sidebar.setPreferredSize(new Dimension(210, 0));

        JLabel brand = new JLabel("BERSIH KILAT");
        brand.setFont(brand.getFont().deriveFont(Font.BOLD, 15f));
        sidebar.add(brand);
        sidebar.add(Box.createVerticalStrut(4));
        sidebar.add(new JLabel(currentUser.getNamaPengguna() + " (" + currentUser.getRole() + ")"));
        sidebar.add(Box.createVerticalStrut(14));

        addNavButton(sidebar, ROUTE_DASHBOARD, "Dashboard");
        addNavButton(sidebar, ROUTE_PELANGGAN, "Pelanggan");
        addNavButton(sidebar, ROUTE_TRANSAKSI, "Penerimaan");
        addNavButton(sidebar, ROUTE_PENGERJAAN, "Pengerjaan");
        addNavButton(sidebar, ROUTE_PEMBAYARAN, "Pembayaran");
        addNavButton(sidebar, ROUTE_PENGAMBILAN, "Pengambilan");
        addNavButton(sidebar, ROUTE_LAPORAN, "Laporan");

        sidebar.add(Box.createVerticalGlue());
        JButton btnLogout = new JButton("Logout");
        btnLogout.addActionListener(e -> {
            dispose();
            onLogout.run();
        });
        sidebar.add(btnLogout);

        registerPanel(ROUTE_DASHBOARD, createPlaceholder("Ringkasan Operasional",
                "Alur: Penerimaan -> Pengerjaan -> Pembayaran -> Pengambilan"));
        registerPanel(ROUTE_PELANGGAN, createPlaceholder("Data Pelanggan", "Hubungkan ke PelangganPanel"));
        registerPanel(ROUTE_TRANSAKSI, createPlaceholder("Penerimaan Cucian", "Hubungkan ke TransaksiPanel"));
        registerPanel(ROUTE_PENGERJAAN, createPlaceholder("Status Pengerjaan", "DICUCI -> DISETRIKA -> SIAP"));
        registerPanel(ROUTE_PEMBAYARAN, createPlaceholder("Pembayaran", "Catat DP / pelunasan"));
        registerPanel(ROUTE_PENGAMBILAN, createPlaceholder("Pengambilan Cucian", "Aktif jika SIAP & lunas"));
        registerPanel(ROUTE_LAPORAN, createPlaceholder("Laporan & Cetak", "Filter tanggal/status + preview"));

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);
    }

    private void addNavButton(JPanel sidebar, String route, String label) {
        JButton btn = new JButton(label);
        btn.setMaximumSize(new Dimension(Integer.MAX_VALUE, 38));
        btn.setAlignmentX(Component.LEFT_ALIGNMENT);
        btn.addActionListener(e -> navigateTo(route));
        navButtons.put(route, btn);
        sidebar.add(btn);
        sidebar.add(Box.createVerticalStrut(6));
    }

    public void registerPanel(String route, JComponent panel) {
        contentPanel.add(panel, route);
    }

    public void navigateTo(String route) {
        cardLayout.show(contentPanel, route);
        navButtons.forEach((key, btn) -> btn.setEnabled(!key.equals(route)));
    }

    private void applyRoleAccess() {
        boolean isAdmin = currentUser.isAdmin();
        if (navButtons.containsKey(ROUTE_LAPORAN)) {
            navButtons.get(ROUTE_LAPORAN).setVisible(true);
        }
        if (!isAdmin) {
            setTitle("Bersih Kilat - Menu Utama (Petugas)");
        }
    }

    private JPanel createPlaceholder(String heading, String subtitle) {
        JPanel p = new JPanel(new GridBagLayout());
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        JLabel h = new JLabel(heading);
        h.setFont(h.getFont().deriveFont(Font.BOLD, 20f));
        JLabel s = new JLabel(subtitle);
        box.add(h);
        box.add(Box.createVerticalStrut(6));
        box.add(s);
        p.add(box);
        return p;
    }
}