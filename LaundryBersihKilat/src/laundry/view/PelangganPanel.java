package laundry.view;

import laundry.AppContext;
import laundry.model.Pelanggan;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

public class PelangganPanel extends BasePanel {
    private final AppContext ctx;
    private final JTextField txtCari = new JTextField(16);
    private final JTextField txtNama = new JTextField(24);
    private final JTextField txtTelepon = new JTextField(24);
    private final JTextField txtAlamat = new JTextField(24);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("ID", "Nama", "Telepon", "Alamat");
    private final JTable tabel = UiKit.tabel(model);
    private List<Pelanggan> data = new ArrayList<>();
    private boolean mengisi;

    public PelangganPanel(AppContext ctx) {
        this.ctx = ctx;
        JButton btnCari = kunci(new JButton("Cari"));
        JButton btnTambah = kunci(new JButton("Tambah"));
        JButton btnUbah = kunci(new JButton("Ubah"));
        JButton btnHapus = kunci(new JButton("Hapus"));
        JButton btnBersih = new JButton("Bersihkan Form");

        add(UiKit.baris(new JLabel("Cari nama/telepon:"), txtCari, btnCari), BorderLayout.NORTH);
        add(UiKit.gulir(tabel), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(UiKit.form(new String[]{"Nama *", "Telepon *", "Alamat"}, new JComponent[]{txtNama, txtTelepon, txtAlamat}), BorderLayout.CENTER);
        bawah.add(UiKit.baris(btnTambah, btnUbah, btnHapus, btnBersih), BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        btnBersih.addActionListener(e -> kosongkan());
        btnTambah.addActionListener(e -> aksi(() -> {
            Pelanggan p = dariForm(0);
            jalankan(() -> ctx.pelanggan.tambah(p), id -> { info("Pelanggan berhasil disimpan"); kosongkan(); muat(); });
        }));
        btnUbah.addActionListener(e -> aksi(() -> {
            Pelanggan sel = terpilih();
            if (sel == null) { tampilError("Pilih pelanggan pada tabel terlebih dahulu"); return; }
            Pelanggan p = dariForm(sel.getId());
            jalankan(() -> { ctx.pelanggan.ubah(p); return null; }, v -> { info("Data pelanggan diperbarui"); muat(); });
        }));
        btnHapus.addActionListener(e -> aksi(() -> {
            Pelanggan sel = terpilih();
            if (sel == null) { tampilError("Pilih pelanggan pada tabel terlebih dahulu"); return; }
            if (!konfirmasi("Hapus pelanggan " + sel.getNama() + "?")) return;
            jalankan(() -> { ctx.pelanggan.hapus(sel.getId()); return null; }, v -> { kosongkan(); muat(); });
        }));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Pelanggan p = terpilih();
            if (!e.getValueIsAdjusting() && !mengisi && p != null) {
                txtNama.setText(p.getNama()); txtTelepon.setText(p.getTelepon());
                txtAlamat.setText(p.getAlamat() == null ? "" : p.getAlamat());
            }
        });
    }

    private Pelanggan dariForm(int id) {
        Pelanggan p = new Pelanggan();
        p.setId(id);
        p.setNama(txtNama.getText());
        p.setTelepon(txtTelepon.getText());
        p.setAlamat(txtAlamat.getText());
        return p;
    }

    private Pelanggan terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    private void kosongkan() {
        txtNama.setText(""); txtTelepon.setText(""); txtAlamat.setText(""); tabel.clearSelection();
    }

    private void muat() {
        aksi(() -> {
            String k = txtCari.getText();
            jalankan(() -> ctx.pelanggan.cari(k), hasil -> {
                mengisi = true;
                try {
                    data = hasil;
                    model.setRowCount(0);
                    for (Pelanggan p : hasil) model.addRow(new Object[]{p.getId(), p.getNama(), p.getTelepon(), p.getAlamat()});
                } finally { mengisi = false; }
            });
        });
    }

    @Override public void segarkanData() { muat(); }
}
