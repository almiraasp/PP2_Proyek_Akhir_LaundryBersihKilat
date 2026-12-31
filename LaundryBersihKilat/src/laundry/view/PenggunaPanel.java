package laundry.view;

import laundry.AppContext;
import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.util.ArrayList;
import java.util.List;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTable;
import javax.swing.JTextField;

/** Manajemen pengguna (ADMIN). */
public class PenggunaPanel extends BasePanel {
    private final AppContext ctx;
    private final JTextField txtCari = new JTextField(14);
    private final JTextField txtUsername = new JTextField(18);
    private final JTextField txtNama = new JTextField(24);
    private final JComboBox<Peran> cmbPeran = new JComboBox<>(Peran.values());
    private final JPasswordField txtPassword = new JPasswordField(18);
    private final JCheckBox chkAktif = new JCheckBox("Aktif", true);
    private final ReadOnlyTableModel model = new ReadOnlyTableModel("Username", "Nama Lengkap", "Peran", "Aktif");
    private final JTable tabel = UiKit.tabel(model);
    private List<Pengguna> data = new ArrayList<>();
    private boolean mengisi;

    public PenggunaPanel(AppContext ctx) {
        this.ctx = ctx;
        JButton btnCari = kunci(new JButton("Cari"));
        JButton btnTambah = kunci(new JButton("Tambah"));
        JButton btnUbah = kunci(new JButton("Ubah"));
        JButton btnBersih = new JButton("Bersihkan Form");

        add(UiKit.baris(new JLabel("Cari username/nama:"), txtCari, btnCari), BorderLayout.NORTH);
        add(UiKit.gulir(tabel), BorderLayout.CENTER);
        JPanel bawah = new JPanel(new BorderLayout());
        bawah.add(UiKit.form(new String[]{"Username *", "Nama lengkap *", "Peran *", "Kata sandi (kosongkan bila tidak diubah)", ""},
                new JComponent[]{txtUsername, txtNama, cmbPeran, txtPassword, chkAktif}), BorderLayout.CENTER);
        bawah.add(UiKit.baris(btnTambah, btnUbah, btnBersih), BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        btnCari.addActionListener(e -> muat());
        txtCari.addActionListener(e -> muat());
        btnBersih.addActionListener(e -> kosongkan());
        btnTambah.addActionListener(e -> aksi(() -> {
            Pengguna p = dariForm(0);
            String pw = new String(txtPassword.getPassword());
            jalankan(() -> ctx.pengguna.tambah(p, pw), id -> { info("Pengguna berhasil disimpan"); kosongkan(); muat(); });
        }));
        btnUbah.addActionListener(e -> aksi(() -> {
            Pengguna sel = terpilih();
            if (sel == null) { tampilError("Pilih pengguna pada tabel terlebih dahulu"); return; }
            Pengguna p = dariForm(sel.getId());
            String pw = new String(txtPassword.getPassword());
            jalankan(() -> {
                ctx.pengguna.ubah(p);
                if (!pw.isEmpty()) ctx.pengguna.gantiPassword(p.getId(), pw);
                return null;
            }, v -> { info("Pengguna diperbarui"); txtPassword.setText(""); muat(); });
        }));
        tabel.getSelectionModel().addListSelectionListener(e -> {
            Pengguna p = terpilih();
            if (!e.getValueIsAdjusting() && !mengisi && p != null) {
                txtUsername.setText(p.getUsername()); txtNama.setText(p.getNamaLengkap());
                cmbPeran.setSelectedItem(p.getPeran()); chkAktif.setSelected(p.isAktif()); txtPassword.setText("");
            }
        });
    }

    private Pengguna dariForm(int id) {
        Pengguna p = new Pengguna();
        p.setId(id);
        p.setUsername(txtUsername.getText());
        p.setNamaLengkap(txtNama.getText());
        p.setPeran((Peran) cmbPeran.getSelectedItem());
        p.setAktif(chkAktif.isSelected());
        return p;
    }

    private Pengguna terpilih() {
        int r = tabel.getSelectedRow();
        return r >= 0 && r < data.size() ? data.get(r) : null;
    }

    private void kosongkan() {
        txtUsername.setText(""); txtNama.setText(""); txtPassword.setText("");
        cmbPeran.setSelectedIndex(0); chkAktif.setSelected(true); tabel.clearSelection();
    }

    private void muat() {
        aksi(() -> {
            String k = txtCari.getText();
            jalankan(() -> ctx.pengguna.cari(k), hasil -> {
                mengisi = true;
                try {
                    data = hasil;
                    model.setRowCount(0);
                    for (Pengguna p : hasil)
                        model.addRow(new Object[]{p.getUsername(), p.getNamaLengkap(), p.getPeran(), p.isAktif() ? "Ya" : "Tidak"});
                } finally { mengisi = false; }
            });
        });
    }

    @Override public void segarkanData() { muat(); }
}
