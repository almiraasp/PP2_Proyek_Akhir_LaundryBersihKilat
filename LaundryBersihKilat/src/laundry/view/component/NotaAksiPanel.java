/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

/**
 *
 * @author macbook
 */

import laundry.AppContext;
import laundry.model.dto.NotaLengkap;
import laundry.model.dto.TransaksiRingkas;
import java.awt.GridLayout;
import javax.swing.JComponent;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JSplitPane;

/** Kerangka bersama panel Pengerjaan/Pembayaran/Pengambilan: cari nota di atas, info + aksi di bawah. */
public abstract class NotaAksiPanel extends BasePanel {
    protected final AppContext ctx;
    protected final NotaBrowserPanel browser;
    protected final NotaInfoArea info = new NotaInfoArea();
    protected TransaksiRingkas terpilih;
    protected NotaLengkap lengkap;

    protected NotaAksiPanel(AppContext ctx) {
        this.ctx = ctx;
        this.browser = new NotaBrowserPanel(ctx.transaksi, this::pilih);
    }

    /** Dipanggil subclass di akhir konstruktornya. */
    protected final void susun(JComponent aksi) {
        JPanel bawah = new JPanel(new GridLayout(1, 2, 8, 0));
        bawah.add(new JScrollPane(info));
        bawah.add(aksi);
        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, browser, bawah);
        split.setResizeWeight(0.5);
        add(split, java.awt.BorderLayout.CENTER);
    }

    private void pilih(TransaksiRingkas t) {
        terpilih = t;
        jalankan(() -> ctx.transaksi.lengkap(t.idTransaksi), n -> {
            lengkap = n;
            info.tampilkan(n);
            onNotaDimuat(n);
        });
    }

    /** Setelah aksi sukses: muat ulang daftar dan pilih kembali nota yang sama. */
    protected void segarkanNota() { browser.muat(terpilih == null ? null : terpilih.idTransaksi); }

    protected boolean adaNota() {
        if (terpilih == null || lengkap == null) { tampilError("Pilih nota terlebih dahulu"); return false; }
        return true;
    }

    protected abstract void onNotaDimuat(NotaLengkap n);

    @Override public void segarkanData() { browser.muat(terpilih == null ? null : terpilih.idTransaksi); }
}
