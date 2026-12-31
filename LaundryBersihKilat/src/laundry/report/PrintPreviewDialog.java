package laundry.report;

import laundry.util.DbWorker;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.print.PageFormat;
import java.awt.print.Paper;
import java.awt.print.PrinterException;
import java.awt.print.PrinterJob;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;

/** Pratinjau cetak (render Printable ke layar) dan fasilitas cetak. */
public class PrintPreviewDialog extends JDialog {
    private final LaporanPrintable printable;
    private final PageFormat pf = halamanA4();
    private final ReportData data;
    private int halaman = 0;
    private final JLabel lblHalaman = new JLabel();
    private final JPanel kertas = new JPanel() {
        @Override protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.translate(20, 20);
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, (int) pf.getWidth(), (int) pf.getHeight());
            g2.setColor(Color.GRAY);
            g2.drawRect(0, 0, (int) pf.getWidth(), (int) pf.getHeight());
            try { printable.print(g2, pf, halaman); } catch (PrinterException ignored) { }
            g2.dispose();
        }
    };

    public PrintPreviewDialog(Component parent, ReportData data) {
        super(SwingUtilities.getWindowAncestor(parent), "Pratinjau Cetak", ModalityType.APPLICATION_MODAL);
        this.data = data;
        this.printable = new LaporanPrintable(data);
        kertas.setBackground(new Color(120, 120, 120));
        kertas.setPreferredSize(new Dimension((int) pf.getWidth() + 40, (int) pf.getHeight() + 40));

        JButton prev = new JButton("< Sebelumnya");
        JButton next = new JButton("Berikutnya >");
        JButton cetak = new JButton("Cetak...");
        JButton tutup = new JButton("Tutup");
        prev.addActionListener(e -> geser(-1));
        next.addActionListener(e -> geser(1));
        cetak.addActionListener(e -> cetak(this, data));
        tutup.addActionListener(e -> dispose());
        JPanel bar = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 6));
        bar.add(prev); bar.add(lblHalaman); bar.add(next); bar.add(cetak); bar.add(tutup);

        setLayout(new BorderLayout());
        add(bar, BorderLayout.NORTH);
        add(new JScrollPane(kertas), BorderLayout.CENTER);
        ((JPanel) getContentPane()).setBorder(new EmptyBorder(0, 0, 0, 0));
        perbarui();
        setSize(700, 720);
        setLocationRelativeTo(parent);
    }

    private void geser(int d) {
        int n = printable.jumlahHalaman(pf);
        halaman = Math.max(0, Math.min(n - 1, halaman + d));
        perbarui();
    }

    private void perbarui() {
        lblHalaman.setText("Halaman " + (halaman + 1) + " / " + printable.jumlahHalaman(pf));
        kertas.repaint();
    }

    static PageFormat halamanA4() {
        PageFormat f = new PageFormat();
        Paper p = new Paper();
        p.setSize(595.28, 841.89);
        p.setImageableArea(40, 40, 595.28 - 80, 841.89 - 80);
        f.setPaper(p);
        return f;
    }

    /** Dialog cetak sistem; pekerjaan mencetak dijalankan di thread latar agar GUI tidak membeku. */
    public static void cetak(Component parent, ReportData data) {
        PrinterJob job = PrinterJob.getPrinterJob();
        job.setJobName(data.getJudul());
        job.setPrintable(new LaporanPrintable(data), halamanA4());
        if (!job.printDialog()) return;
        new DbWorker<Void>(() -> { job.print(); return null; },
                v -> JOptionPane.showMessageDialog(parent, "Dokumen dikirim ke printer.", "Cetak", JOptionPane.INFORMATION_MESSAGE),
                msg -> JOptionPane.showMessageDialog(parent, "Gagal mencetak: " + msg, "Cetak", JOptionPane.ERROR_MESSAGE),
                () -> parent.setCursor(java.awt.Cursor.getPredefinedCursor(java.awt.Cursor.WAIT_CURSOR)),
                () -> parent.setCursor(java.awt.Cursor.getDefaultCursor())).mulai();
    }

    public static void tampilkan(Component parent, ReportData data) {
        new PrintPreviewDialog(parent, data).setVisible(true);
    }
}
