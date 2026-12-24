package laundry.view;

import java.awt.BorderLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

public class PenerimaanPanel extends JPanel {
    private final JTextField txtCariPelanggan = new JTextField(12);
    private final JComboBox<String> cmbPelanggan = new JComboBox<>(new String[]{"- Pilih Pelanggan -"});
    private final JComboBox<String> cmbLayanan = new JComboBox<>(new String[]{"Cuci Kering (kg)", "Cuci Setrika (kg)", "Setrika Saja (kg)"});
    private final JLabel lblSatuan = new JLabel("kg");
    private final JTextField txtQty = new JTextField(6);

    private final DefaultTableModel model = new DefaultTableModel(
            new Object[]{"Layanan", "Kuantitas", "Satuan", "Subtotal"}, 0
    ) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };

    private final JTable tabel = new JTable(model);
    private final JLabel lblTotal = new JLabel("Total: Rp 0");
    private final JTextField txtBayarMuka = new JTextField("0", 10);
    private final JComboBox<String> cmbMetode = new JComboBox<>(new String[]{"TUNAI", "QRIS", "TRANSFER"});
    private final JTextField txtCatatan = new JTextField(24);
    private BigDecimal total = BigDecimal.ZERO;

    public PenerimaanPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(new EmptyBorder(8, 8, 8, 8));

        JButton btnCariPel = new JButton("Cari");
        JButton btnTambahItem = new JButton("Tambah ke Nota");
        JButton btnHapusItem = new JButton("Hapus Item");
        JButton btnSimpan = new JButton("Simpan Transaksi");
        JButton btnReset = new JButton("Reset");

        JPanel baris1 = new JPanel();
        baris1.add(new JLabel("Cari pelanggan:"));
        baris1.add(txtCariPelanggan);
        baris1.add(btnCariPel);
        baris1.add(new JLabel("Pelanggan *"));
        baris1.add(cmbPelanggan);

        JPanel baris2 = new JPanel();
        baris2.add(new JLabel("Layanan *"));
        baris2.add(cmbLayanan);
        baris2.add(new JLabel("Jumlah *"));
        baris2.add(txtQty);
        baris2.add(lblSatuan);
        baris2.add(btnTambahItem);
        baris2.add(btnHapusItem);

        JPanel atas = new JPanel(new BorderLayout());
        atas.add(baris1, BorderLayout.NORTH);
        atas.add(baris2, BorderLayout.SOUTH);

        add(atas, BorderLayout.NORTH);
        add(new JScrollPane(tabel), BorderLayout.CENTER);

        lblTotal.setFont(lblTotal.getFont().deriveFont(Font.BOLD, 16f));

        JPanel formBawah = new JPanel();
        formBawah.add(new JLabel("Bayar muka (Rp)"));
        formBawah.add(txtBayarMuka);
        formBawah.add(new JLabel("Metode"));
        formBawah.add(cmbMetode);
        formBawah.add(new JLabel("Catatan"));
        formBawah.add(txtCatatan);

        JPanel tombol = new JPanel();
        tombol.add(btnSimpan);
        tombol.add(btnReset);

        JPanel bawah = new JPanel(new BorderLayout(4, 4));
        bawah.add(lblTotal, BorderLayout.NORTH);
        bawah.add(formBawah, BorderLayout.CENTER);
        bawah.add(tombol, BorderLayout.SOUTH);
        add(bawah, BorderLayout.SOUTH);

        btnCariPel.addActionListener(e -> JOptionPane.showMessageDialog(this, "Pencarian pelanggan belum terhubung ke DAO."));
        btnTambahItem.addActionListener(e -> tambahItem());
        btnHapusItem.addActionListener(e -> hapusItem());
        btnSimpan.addActionListener(e -> simpan());
        btnReset.addActionListener(e -> reset());
    }

    private void tambahItem() {
        try {
            BigDecimal qty = new BigDecimal(txtQty.getText().trim().replace(',', '.'));
            if (qty.compareTo(BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(this, "Jumlah harus lebih dari 0.");
                return;
            }
            String layanan = String.valueOf(cmbLayanan.getSelectedItem());
            BigDecimal harga = layanan.contains("Setrika") && !layanan.contains("Cuci")
                    ? new BigDecimal("5000")
                    : new BigDecimal("7000");
            BigDecimal subtotal = harga.multiply(qty);

            model.addRow(new Object[]{layanan, qty.stripTrailingZeros().toPlainString(), "kg", formatRupiah(subtotal)});
            total = total.add(subtotal);
            lblTotal.setText("Total: " + formatRupiah(total));
            txtQty.setText("");
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Format jumlah tidak valid.");
        }
    }

    private void hapusItem() {
        int row = tabel.getSelectedRow();
        if (row >= 0) {
            model.removeRow(row);
            hitungUlangTotal();
        }
    }

    private void hitungUlangTotal() {
        total = BigDecimal.ZERO;
        for (int i = 0; i < model.getRowCount(); i++) {
            String raw = String.valueOf(model.getValueAt(i, 3)).replaceAll("[^0-9]", "");
            if (!raw.isEmpty()) {
                total = total.add(new BigDecimal(raw));
            }
        }
        lblTotal.setText("Total: " + formatRupiah(total));
    }

    private void simpan() {
        if (model.getRowCount() == 0) {
            JOptionPane.showMessageDialog(this, "Tambahkan minimal 1 item ke nota.");
            return;
        }
        JOptionPane.showMessageDialog(this, "Draft nota tersimpan (belum terhubung ke service/DB). Total: " + formatRupiah(total));
        reset();
    }

    private void reset() {
        model.setRowCount(0);
        total = BigDecimal.ZERO;
        lblTotal.setText("Total: Rp 0");
        txtQty.setText("");
        txtBayarMuka.setText("0");
        txtCatatan.setText("");
    }

    private String formatRupiah(BigDecimal amount) {
        NumberFormat nf = NumberFormat.getCurrencyInstance(new Locale("id", "ID"));
        nf.setMaximumFractionDigits(0);
        return nf.format(amount);
    }
}