/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import laundry.util.DbWorker;
import java.awt.Component;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Supplier;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

/**
 *
 * @author macbook
 */

/** Kelas dasar panel: menyatukan eksekusi DB, dialog pesan, dan kunci tombol saat proses. */
public abstract class BasePanel extends JPanel {
    private final List<Component> dikunci = new ArrayList<>();

    protected BasePanel() {
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
    }

    protected <T extends Component> T kunci(T c) {
        dikunci.add(c);
        return c;
    }

    protected void setKunci(boolean aktif) {
        for (Component c : dikunci) c.setEnabled(!aktif);
    }

    protected void aksi(Runnable r) {
        try {
            r.run();
        } catch (Exception ex) {
            tampilError(ex.getMessage());
        }
    }

    protected <T> void jalankan(Supplier<T> tugas, Consumer<T> sukses) {
        jalankan(tugas, sukses, this::tampilError);
    }

    protected <T> void jalankan(Supplier<T> tugas, Consumer<T> sukses, Consumer<String> gagal) {
        new DbWorker<>(
                tugas::get,
                sukses,
                msg -> {
                    if (gagal != null) {
                        gagal.accept(msg);
                    } else {
                        tampilError(msg);
                    }
                },
                () -> setKunci(true),
                () -> setKunci(false)
        ).mulai();
    }

    protected void info(String pesan) {
        tampilInfo(pesan);
    }

    protected void error(String pesan) {
        tampilError(pesan);
    }

    protected void tampilInfo(String pesan) {
        JOptionPane.showMessageDialog(window(), pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected void tampilError(String pesan) {
        String msg = (pesan == null || pesan.isBlank()) ? "Terjadi kesalahan." : pesan;
        JOptionPane.showMessageDialog(window(), msg, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    protected boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(window(), pesan, "Konfirmasi",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE) == JOptionPane.YES_OPTION;
    }

    private Component window() {
        return SwingUtilities.getWindowAncestor(this);
    }

    public void segarkanData() {
    }
}