package laundry;

import javax.swing.SwingUtilities;
import laundry.view.LoginFrame;
import laundry.view.MainFrame;

public class App {
    public static void main(String[] args) {
        AppContext ctx = new AppContext();
        SwingUtilities.invokeLater(() -> openLogin(ctx));
    }

    private static void openLogin(AppContext ctx) {
        new LoginFrame(ctx.auth, pengguna -> {
            MainFrame menu = new MainFrame(ctx, pengguna, () -> openLogin(ctx));
            menu.setVisible(true);
        }).setVisible(true);
    }
}