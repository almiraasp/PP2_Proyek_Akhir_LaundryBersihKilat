package laundry.view;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.lang.reflect.Method;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JMenu;
import javax.swing.JMenuBar;
import javax.swing.JMenuItem;
import javax.swing.JPanel;
import javax.swing.JTabbedPane;
import javax.swing.WindowConstants;
import javax.swing.border.EmptyBorder;
import laundry.model.Pengguna;

public class MainFrame extends JFrame {
    public MainFrame(Pengguna user, Runnable onLogout) {
        super("Bersih Kilat - Laundry Kiloan");
        setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);

        String nama = ekstrakString(user, "getNamaLengkap", "getNama", "getUsername");
        if (nama.isEmpty() && user != null) {
            nama = "User #" + ekstrakString(user, "getId");
        }
        if (nama.isEmpty() || nama.startsWith("laundry.model.Pengguna@")) {
            nama = "Pengguna";
        }

        String peran = ekstrakString(user, "getPeran", "getRole", "getLevel");

        JTabbedPane tab = new JTabbedPane();
        tab.addTab("Penerimaan", new PenerimaanPanel());

        // Placeholder panel lain (ganti ke panel asli kalau sudah ada di laundry.view)
        tab.addTab("Pengerjaan", new JPanel());
        tab.addTab("Pembayaran", new JPanel());
        tab.addTab("Pengambilan", new JPanel());
        tab.addTab("Pelanggan", new JPanel());

        if ("ADMIN".equalsIgnoreCase(peran)) {
            tab.addTab("Layanan", new JPanel());
            tab.addTab("Pengguna", new JPanel());
        }
        tab.addTab("Laporan", new JPanel());

        JMenuBar bar = new JMenuBar();
        JMenu berkas = new JMenu("Berkas");
        JMenuItem keluarAkun = new JMenuItem("Keluar Akun");
        JMenuItem tutup = new JMenuItem("Tutup Aplikasi");

        keluarAkun.addActionListener(e -> {
            dispose();
            if (onLogout != null) {
                onLogout.run();
            }
        });
        tutup.addActionListener(e -> System.exit(0));

        berkas.add(keluarAkun);
        berkas.add(tutup);
        bar.add(berkas);
        setJMenuBar(bar);

        String labelPeran = peran.isEmpty() ? "-" : peran;
        JLabel header = new JLabel("  Login: " + nama + "  (" + labelPeran + ")");
        header.setBorder(new EmptyBorder(4, 4, 4, 4));

        setLayout(new BorderLayout());
        add(header, BorderLayout.NORTH);
        add(tab, BorderLayout.CENTER);

        setPreferredSize(new Dimension(1100, 720));
        pack();
        setLocationRelativeTo(null);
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
                // Coba kandidat getter berikutnya
            }
        }
        return "";
    }
}