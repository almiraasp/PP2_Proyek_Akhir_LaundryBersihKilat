package laundry.view;

import laundry.AppContext;
import laundry.model.Peran;
import laundry.model.StatusCucian;
import laundry.report.LaporanPendapatanReport;
import laundry.report.LaporanStatusReport;
import laundry.report.PrintPreviewDialog;
import laundry.report.ReportData;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.view.component.BasePanel;
import laundry.view.component.ReadOnlyTableModel;
import laundry.view.component.UiKit;
import java.awt.BorderLayout;
import java.awt.Font;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;

/** Laporan berparameter (F6): pendapatan per rentang tanggal (ADMIN) dan daftar cucian per status. */
public class LaporanPanel extends BasePanel {
    private static final String PENDAPATAN = "Pendapatan per rentang tanggal";
    private static final String PER_STATUS = "Daftar cucian per status";

    private final AppContext ctx;
    private final JComboBox<String> cmbJenis = new JComboBox<>();
    private final JTextField txtDari = new JTextField(9);
    private final JTextField txtSampai = new JTextField(9);
    private final JComboBox<String> cmbStatus = new JComboBox<>();
    private final JTable tabel = UiKit.tabel(new ReadOnlyTableModel("(belum ada data)"));
    private final JTextArea txtRingkasan = new JTextArea(4, 40);
    private final JButton btnPreview = new JButton("Pratinjau Cetak");
    private final JButton btnCetak = new JButton("Cetak");
    private ReportData terakhir;

    public LaporanPanel(AppContext ctx) {
        this.ctx = ctx;
        if (Session.get() != null && Session.get().getPeran() == Peran.ADMIN) cmbJenis.addItem(PENDAPATAN);
        cmbJenis.addItem(PER_STATUS);
        cmbStatus.addItem("SEMUA");
        for (StatusCucian s : StatusCucian.values()) cmbStatus.addItem(s.name());
        DateTimeFormatter f = DateTimeFormatter.ofPattern("dd-MM-yyyy");
        txtDari.setText(LocalDate.now().minusDays(30).format(f));
        txtSampai.setText(LocalDate.now().format(f));

        JButton btnTampil = kunci(new JButton("Tampilkan"));
        btnPreview.setEnabled(false);
        btnCetak.setEnabled(false);
        kunci(btnPreview);
        kunci(btnCetak);

        add(UiKit.baris(new JLabel("Laporan:"), cmbJenis, new JLabel("Dari:"), txtDari, new JLabel("Sampai:"), txtSampai,
                new JLabel("Status:"), cmbStatus, btnTampil, btnPreview, btnCetak), BorderLayout.NORTH);
        add(UiKit.gulir(tabel), BorderLayout.CENTER);
        txtRingkasan.setEditable(false);
        txtRingkasan.setFont(new Font(Font.MONOSPACED, Font.BOLD, 12));
        add(new JScrollPane(txtRingkasan), BorderLayout.SOUTH);

        cmbJenis.addActionListener(e -> aturParameter());
        aturParameter();
        btnTampil.addActionListener(e -> aksi(this::tampilkan));
        btnPreview.addActionListener(e -> { if (terakhir != null) PrintPreviewDialog.tampilkan(this, terakhir); });
        btnCetak.addActionListener(e -> { if (terakhir != null) PrintPreviewDialog.cetak(this, terakhir); });
    }

    private void aturParameter() {
        boolean pendapatan = PENDAPATAN.equals(cmbJenis.getSelectedItem());
        txtDari.setEnabled(pendapatan);
        txtSampai.setEnabled(pendapatan);
        cmbStatus.setEnabled(!pendapatan);
    }

    private void tampilkan() {
        if (PENDAPATAN.equals(cmbJenis.getSelectedItem())) {
            LocalDate dari = Validator.tanggal("Tanggal awal", txtDari.getText());
            LocalDate sampai = Validator.tanggal("Tanggal akhir", txtSampai.getText());
            Validator.rentang(dari, sampai);
            jalankan(() -> LaporanPendapatanReport.susun(ctx.laporan.laporanPendapatan(dari, sampai)), this::isi);
        } else {
            String st = (String) cmbStatus.getSelectedItem();
            StatusCucian status = "SEMUA".equals(st) ? null : StatusCucian.valueOf(st);
            jalankan(() -> LaporanStatusReport.susun(ctx.laporan.laporanPerStatus(status)), this::isi);
        }
    }

    private void isi(ReportData r) {
        terakhir = r;
        ReadOnlyTableModel m = new ReadOnlyTableModel(r.getHeader());
        for (String[] baris : r.getBaris()) m.addRow(baris);
        tabel.setModel(m);
        StringBuilder sb = new StringBuilder(r.getJudul()).append('\n');
        for (String p : r.getParameter()) sb.append(p).append('\n');
        for (String s : r.getRingkasan()) sb.append(s).append('\n');
        txtRingkasan.setText(sb.toString());
        btnPreview.setEnabled(true);
        btnCetak.setEnabled(true);
    }
}
