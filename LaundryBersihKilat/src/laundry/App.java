package laundry;

import javax.swing.SwingUtilities;
import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.view.AuthService;
import laundry.view.LoginFrame;
import laundry.view.MainFrame;

public class App {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(App::openLogin);
    }

    private static void openLogin() {
        AuthService dummyAuth = (username, password) -> {
            if ("admin".equals(username) && "admin123".equals(password)) {
                Pengguna p = new Pengguna();
                p.setId(1);
                p.setUsername("admin");
                p.setNamaLengkap("Administrator");
                p.setPeran(Peran.ADMIN);
                p.setAktif(true);
                return p;
            }
            if ("petugas".equals(username) && "petugas123".equals(password)) {
                Pengguna p = new Pengguna();
                p.setId(2);
                p.setUsername("petugas");
                p.setNamaLengkap("Petugas Kasir");
                p.setPeran(Peran.PETUGAS);
                p.setAktif(true);
                return p;
            }
            return null;
        };

        new LoginFrame(dummyAuth, pengguna -> {
            MainFrame menu = new MainFrame(pengguna, App::openLogin);
            menu.setVisible(true);
        }).setVisible(true);
    }
}