package laundry;

import laundry.model.Pengguna;
import laundry.view.AuthService;
import laundry.view.LoginFrame;
import laundry.view.MainMenuFrame;

import javax.swing.SwingUtilities;

public class Main {
    public static void main(String[] args) {
        SwingUtilities.invokeLater(Main::openLogin);
    }

    private static void openLogin() {
        AuthService dummyAuth = (username, password) -> {
            if ("admin".equals(username) && "admin123".equals(password)) {
                return new Pengguna(1L, "admin", "Administrator", "ADMIN");
            }
            if ("petugas".equals(username) && "petugas123".equals(password)) {
                return new Pengguna(2L, "petugas", "Petugas Kasir", "PETUGAS");
            }
            return null;
        };

        new LoginFrame(dummyAuth, pengguna -> {
            MainMenuFrame menu = new MainMenuFrame(pengguna, Main::openLogin);
            menu.setVisible(true);
        }).setVisible(true);
    }
}