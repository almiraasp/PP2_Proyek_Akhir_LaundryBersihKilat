/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import laundry.AppContext;
import laundry.model.dto.NotaLengkap;
import laundry.model.dto.TransaksiRingkas;
import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;
import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;

/**
 *
 * @author macbook
 */
public abstract class NotaAksiPanel extends BasePanel {
    protected final AppContext ctx;
    protected final NotaBrowserPanel browser;
    protected final NotaInfoArea info = new NotaInfoArea();
    protected TransaksiRingkas terpilih;
    protected NotaLengkap lengkap;

    private final JPanel panelAksiWadah = new JPanel(new BorderLayout());
    private boolean sudahDisusun;

    protected NotaAksiPanel(AppContext ctx) {
        this.ctx = ctx;
        this.browser = new NotaBrowserPanel(ctx.transaksi, this::pilih);

        setLayout(new BorderLayout(0, 12));
        setOpaque(true);
        setBackground(UiKit.PAGE_BG);
        setBorder(BorderFactory.createEmptyBorder(10, 14, 14, 14));

        add(browser, BorderLayout.CENTER);

        JScrollPane spInfo = UiKit.gulir(info);
        spInfo.setBorder(null);
        spInfo.setOpaque(false);
        spInfo.getViewport().setOpaque(false);

        panelAksiWadah.setOpaque(false);

        JPanel bawah = new JPanel(new GridLayout(1, 2, 14, 0));
        bawah.setOpaque(false);
        bawah.setPreferredSize(new Dimension(0, 245));
        bawah.setMinimumSize(new Dimension(0, 220));
        bawah.add(UiKit.kartu("Ringkasan Nota", spInfo));
        bawah.add(UiKit.kartu("Tindakan", panelAksiWadah));
        add(bawah, BorderLayout.SOUTH);
    }

    /** Kompatibilitas dengan subclass lama (PembayaranPanel, PengambilanPanel, PengerjaanPanel). */
    protected void susun(JComponent aksi) {
        panelAksiWadah.removeAll();
        if (aksi != null) {
            panelAksiWadah.add(aksi, BorderLayout.CENTER);
        }
        panelAksiWadah.revalidate();
        panelAksiWadah.repaint();
        sudahDisusun = true;
    }

    /** Hook opsional jika subclass memilih override builder aksi. */
    protected JComponent buatPanelAksi() {
        return null;
    }

    @Override
    public void addNotify() {
        super.addNotify();
        if (!sudahDisusun) {
            JComponent aksi = buatPanelAksi();
            if (aksi != null) {
                susun(aksi);
            }
        }
    }

    protected void pilih(TransaksiRingkas ringkas) {
        this.terpilih = ringkas;
        if (ringkas == null) {
            this.lengkap = null;
            info.kosongkan();
            onNotaDimuat(null);
            onNotaDipilih(null);
            return;
        }
        jalankan(
                () -> ctx.transaksi.lengkap(ringkas.idTransaksi),
                nota -> {
                    this.lengkap = nota;
                    if (nota != null) {
                        info.tampilkan(nota);
                    } else {
                        info.kosongkan();
                    }
                    onNotaDimuat(nota);
                    onNotaDipilih(nota);
                }
        );
    }

    protected void onNotaDimuat(NotaLengkap nota) {
    }

    protected void onNotaDipilih(NotaLengkap nota) {
    }

    protected boolean adaNota() {
        return wajibPilihNota();
    }

    protected boolean wajibPilihNota() {
        if (terpilih == null || lengkap == null) {
            tampilError("Pilih nota terlebih dahulu");
            return false;
        }
        return true;
    }

    protected void segarkanNota() {
        browser.muat(terpilih == null ? null : terpilih.idTransaksi);
    }

    @Override
    public void segarkanData() {
        browser.muat(terpilih == null ? null : terpilih.idTransaksi);
    }
}