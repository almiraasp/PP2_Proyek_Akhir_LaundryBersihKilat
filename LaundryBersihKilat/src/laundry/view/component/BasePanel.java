/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import laundry.util.DbWorker;
import laundry.util.exception.AppException;
import java.awt.BorderLayout;
import java.awt.Cursor;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.Callable;
import java.util.function.Consumer;
import javax.swing.AbstractButton;
import javax.swing.JOptionPane;
import javax.swing.JPanel;

/**
 *
 * @author macbook
 */

/**
 * Induk panel: menjalankan akses database lewat SwingWorker (GUI tidak freeze),
 * mengunci tombol selama proses, dan menampilkan pesan kesalahan yang jelas.
 */
public abstract class BasePanel extends JPanel {
    private final List<AbstractButton> kunci = new ArrayList<>();
    private final Map<AbstractButton, Boolean> status = new HashMap<>();
    private int sibuk = 0;

    protected BasePanel() { super(new BorderLayout(8, 8)); }

    /** Daftarkan tombol agar otomatis dinonaktifkan saat worker berjalan (mencegah klik ganda). */
    protected <B extends AbstractButton> B kunci(B b) { kunci.add(b); return b; }

    /** Dipanggil MainFrame saat tab dibuka. */
    public void segarkanData() { }

    protected <T> void jalankan(Callable<T> task, Consumer<T> onOk) {
        new DbWorker<>(task, onOk, this::tampilError, () -> setSibuk(true), () -> setSibuk(false)).mulai();
    }

    /** Membungkus handler tombol: exception validasi pada thread EDT ditampilkan sebagai pesan, bukan crash. */
    protected void aksi(Runnable r) {
        try {
            r.run();
        } catch (AppException e) {
            tampilError(e.getMessage());
        } catch (RuntimeException e) {
            tampilError("Terjadi kesalahan tak terduga: " + e.getClass().getSimpleName());
        }
    }

    private void setSibuk(boolean b) {
        if (b) {
            if (sibuk++ == 0) {
                status.clear();
                for (AbstractButton k : kunci) { status.put(k, k.isEnabled()); k.setEnabled(false); }
                setCursor(Cursor.getPredefinedCursor(Cursor.WAIT_CURSOR));
            }
        } else if (--sibuk == 0) {
            for (AbstractButton k : kunci) k.setEnabled(status.getOrDefault(k, true));
            setCursor(Cursor.getDefaultCursor());
        }
    }

    protected void tampilError(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Peringatan", JOptionPane.WARNING_MESSAGE);
    }

    protected void info(String pesan) {
        JOptionPane.showMessageDialog(this, pesan, "Informasi", JOptionPane.INFORMATION_MESSAGE);
    }

    protected boolean konfirmasi(String pesan) {
        return JOptionPane.showConfirmDialog(this, pesan, "Konfirmasi", JOptionPane.YES_NO_OPTION) == JOptionPane.YES_OPTION;
    }
}
