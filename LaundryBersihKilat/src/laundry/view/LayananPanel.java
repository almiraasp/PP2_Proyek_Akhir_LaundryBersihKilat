package laundry.view;

import laundry.AppContext;
import laundry.model.JenisLayanan;
import laundry.model.Kecepatan;
import laundry.model.Layanan;
import laundry.model.LayananKiloan;
import laundry.model.LayananSatuan;
import laundry.util.Rupiah;
import laundry.util.Validator;
import laundry.util.exception.ValidationException;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Master layanan (ADMIN). */
public class LayananPanel extends BasePanel {
    private final AppContext ctx;
    private final JTextField txtCari = new JTextField(14);
    private final JComboBox<String> cmbFilter = new JComboBox<>(new String[]{"SEMUA", "KILOAN", "SATUAN"});
    private final JTextField txtKode = new JTextField(10);
    private final JTextField txtNama = new JTextField(24);
    private final JComboBox<JenisLayanan> cmbJenis = new JComboBox<>(JenisLayanan.values());
    private final JComboBox<Kecepatan> cmbKecepatan = new JComboBox<>(Kecepatan.values());
    private final JTextField txtTarif = new JTextField(10);
    private final JTextField txtFaktor = new JTextField("1.00", 6);
    private final JTextField txtMinimum = new JTextField("1.00", 6);
    private final JTextField txtEstimasi = new JTextField("3", 4);
    private final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel(
            "Kode", "Nama", "Jenis", "Kecepatan", "Tarif", "Faktor", "Minimum kg", "Estimasi (hari)", "Aktif");
    private final JTable tabel = UiKit.tabel(model);
    private List<Layanan> data = new ArrayList<>();
    private boolean mengisi;

    public LayananPanel(AppContext ctx) {
        this.ctx = ctx;
        JButton btnCari = kunci(new JButton("Cari"));
        JButton btnTambah = kunci(new JButton("Tambah"));
        JButton btnUbah = kunci(new JButton("Ubah"));
        JButton btnAktif = kunci(new JButton("Aktif/Nonaktifkan"));
        JButton btnBersih = new JButton("Bersihkan Form");

        add(UiKit.baris(new JLabel("Cari kode/nama:"), txtCari, new JLabel("Jenis:"), cmbFilter, btnCari), BorderLayout.NORTH);
        add(UiKit.gulir(tabel), BorderLayout.CENTER);
        UiKit.rataKanan(tabel, 4, 5, 6);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(UiKit.form(
                new String[]{"Kode *", "Nama *", "Jenis *", "Kecepatan *", "Tarif (per kg / per item) *", "Faktor kecepatan *",
                             "Minimum kg (kiloan)", "Estimasi hari *", ""},
                new JComponent[]{txtKode, txtNama, cmbJenis, cmbKecepatan, txtTarif, txtFaktor, txtMinimum, txtEstimasi, chkAktif}),
                BorderLayout.CENTER);
        bawah.add(UiKit.baris(btnTambah, btnUbah, btnAktif, btnBersih), BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        cmbKecepatan.addActionListener(e -> {
            if (!mengisi) txtFaktor.setText(cmbKecepatan.getSelectedItem() == Kecepatan.EXPRESS ? "1.50" : "1.00");
        });
        cmbJenis.addActionListener(e -> txtMinimum.setEnabled(cmbJenis.getSelectedItem() == JenisLayanan.KILOAN));
        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        btnBersih.addActionListener(e -> kosongkan());
        btnTambah.addActionListener(e -> aksi(() -> {
            Layanan l = dariForm(0);
            jalankan(() -> ctx.layanan.tambah(l), id -> { info("Layanan berhasil disimpan"); kosongkan(); muat(); });
        }));
        btnUbah.addActionListener(e -> aksi(() -> {
            Layanan sel = terpilih();
            if (sel == null) { tampilError("Pilih layanan pada tabel terlebih dahulu"); return; }
            Layanan l = dariForm(sel.getId());
            jalankan(() -> { ctx.layanan.ubah(l); return null; }, v -> { info("Layanan diperbarui"); muat(); });
        }));
        btnAktif.addActionListener(e -> aksi(() -> {
            Layanan sel = terpilih();
            if (sel == null) { tampilError("Pilih layanan pada tabel terlebih dahulu"); return; }
            boolean baru = !sel.isAktif();
            jalankan(() -> { ctx.layanan.setAktif(sel.getId(), baru); return null; }, v -> muat());
        }));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Layanan l = terpilih();
            if (!e.getValueIsAdjusting() && !mengisi && l != null) isiForm(l);
        });
    }

    private Layanan dariForm(int id) {
        JenisLayanan jenis = (JenisLayanan) cmbJenis.getSelectedItem();
        Kecepatan kec = (Kecepatan) cmbKecepatan.getSelectedItem();
        BigDecimal tarif = Validator.tarif(txtTarif.getText());
        BigDecimal faktor = Validator.angka("Faktor kecepatan", txtFaktor.getText());
        Layanan l = jenis == JenisLayanan.KILOAN
                ? new LayananKiloan(txtKode.getText(), txtNama.getText(), tarif, kec, faktor,
                        Validator.angka("Minimum kg", txtMinimum.getText()))
                : new LayananSatuan(txtKode.getText(), txtNama.getText(), tarif, kec, faktor);
        BigDecimal est = Validator.angka("Estimasi hari", txtEstimasi.getText());
        if (est.stripTrailingZeros().scale() > 0) throw new ValidationException("Estimasi hari harus bilangan bulat");
        l.setEstimasiHari(est.intValue());
        l.setAktif(chkAktif.isSelected());
        l.setId(id);
        return l;
    }

    private void isiForm(Layanan l) {
        mengisi = true;
        try {
            txtKode.setText(l.getKode());
            txtNama.setText(l.getNama());
            cmbJenis.setSelectedItem(l.getJenis());
            cmbKecepatan.setSelectedItem(l.getKecepatan());
            txtTarif.setText(l.getTarif().stripTrailingZeros().toPlainString());
            txtFaktor.setText(l.getFaktorKecepatan().toPlainString());
            txtMinimum.setText(l instanceof LayananKiloan ? ((LayananKiloan) l).getMinimumKg().toPlainString() : "1.00");
            txtEstimasi.setText(String.valueOf(l.getEstimasiHari()));
            chkAktif.setSelected(l.isAktif());
        } finally { mengisi = false; }
    }

    private Layanan terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    private void kosongkan() {
        mengisi = true;
        try {
            txtKode.setText(""); txtNama.setText(""); txtTarif.setText(""); txtFaktor.setText("1.00");
            txtMinimum.setText("1.00"); txtEstimasi.setText("3"); chkAktif.setSelected(true);
            cmbJenis.setSelectedIndex(0); cmbKecepatan.setSelectedIndex(0); tabel.clearSelection();
        } finally { mengisi = false; }
    }

    private void muat() {
        aksi(() -> {
            String k = txtCari.getText();
            String f = (String) cmbFilter.getSelectedItem();
            JenisLayanan jenis = "SEMUA".equals(f) ? null : JenisLayanan.valueOf(f);
            jalankan(() -> ctx.layanan.cari(k, jenis), hasil -> {
                mengisi = true;
                try {
                    data = hasil;
                    model.setRowCount(0);
                    for (Layanan l : hasil)
                        model.addRow(new Object[]{l.getKode(), l.getNama(), l.getJenis(), l.getKecepatan(), Rupiah.format(l.getTarif()),
                                l.getFaktorKecepatan().toPlainString(),
                                l instanceof LayananKiloan ? ((LayananKiloan) l).getMinimumKg().toPlainString() : "-",
                                l.getEstimasiHari(), l.isAktif() ? "Ya" : "Tidak"});
                } finally { mengisi = false; }
            });
        });
    }

    @Override public void segarkanData() { muat(); }
}
