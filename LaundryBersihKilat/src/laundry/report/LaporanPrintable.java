package laundry.report;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.print.PageFormat;
import java.awt.print.Printable;
import java.awt.print.PrinterException;
import java.util.ArrayList;
import java.util.List;


public class LaporanPrintable implements Printable {
    private static final double BARIS = 16, HEADER = 20, JUDUL = 34, PARAM = 14, FOOTER = 24, RINGKAS = 15;

    private final ReportData data;

    public LaporanPrintable(ReportData data) { this.data = data; }

    private double blokJudul() { return JUDUL + data.getParameter().size() * PARAM + 10; }
    private double blokRingkasan() { return 12 + data.getRingkasan().size() * RINGKAS; }

    /** Daftar {awal, akhir} indeks baris per halaman. */
    List<int[]> paginasi(double tinggi) {
        List<int[]> hal = new ArrayList<>();
        int n = data.getBaris().size();
        int kap0 = Math.max(1, (int) ((tinggi - FOOTER - blokJudul() - HEADER) / BARIS));
        int kapN = Math.max(1, (int) ((tinggi - FOOTER - HEADER) / BARIS));
        int i = 0;
        boolean pertama = true;
        do {
            int kap = pertama ? kap0 : kapN;
            int akhir = Math.min(n, i + kap);
            hal.add(new int[]{i, akhir});
            i = akhir;
            pertama = false;
        } while (i < n);
        int[] last = hal.get(hal.size() - 1);
        double pakai = FOOTER + HEADER + (last[1] - last[0]) * BARIS + (hal.size() == 1 ? blokJudul() : 0);
        if (n == 0) pakai += BARIS;
        if (pakai + blokRingkasan() > tinggi) hal.add(new int[]{n, n});
        return hal;
    }

    public int jumlahHalaman(PageFormat pf) { return paginasi(pf.getImageableHeight()).size(); }

    @Override
    public int print(Graphics g, PageFormat pf, int pageIndex) throws PrinterException {
        List<int[]> hal = paginasi(pf.getImageableHeight());
        if (pageIndex < 0 || pageIndex >= hal.size()) return NO_SUCH_PAGE;

        Graphics2D g2 = (Graphics2D) g.create();
        try {
            g2.translate(pf.getImageableX(), pf.getImageableY());
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            double w = pf.getImageableWidth();
            g2.setColor(Color.BLACK);
            double y = 0;
            int[] r = hal.get(pageIndex);

            if (pageIndex == 0) {
                g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 14));
                g2.drawString(data.getJudul(), 0, (float) (y + 16));
                y += JUDUL;
                g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 9));
                for (String p : data.getParameter()) { g2.drawString(p, 0, (float) (y + 10)); y += PARAM; }
                y += 10;
            }

            // kolom
            double total = 0;
            for (double b : data.getBobotKolom()) total += b;
            double[] x = new double[data.getHeader().length + 1];
            for (int i = 0; i < data.getHeader().length; i++) x[i + 1] = x[i] + data.getBobotKolom()[i] / total * w;

            g2.setFont(new Font(Font.SANS_SERIF, Font.BOLD, 8));
            g2.setColor(new Color(225, 225, 225));
            g2.fillRect(0, (int) y, (int) w, (int) HEADER);
            g2.setColor(Color.BLACK);
            g2.drawRect(0, (int) y, (int) w, (int) HEADER);
            for (int c = 0; c < data.getHeader().length; c++) sel(g2, data.getHeader()[c], x[c], x[c + 1], y + 13, data.getRata()[c]);
            y += HEADER;

            g2.setFont(new Font(Font.SANS_SERIF, Font.PLAIN, 8));
            if (data.getBaris().isEmpty() && pageIndex == 0) {
                g2.drawString("Tidak ada data pada parameter yang dipilih.", 4, (float) (y + 11));
                y += BARIS;
            }
            for (int i = r[0]; i < r[1]; i++) {
                String[] baris = data.getBaris().get(i);
                for (int c = 0; c < baris.length; c++) sel(g2, baris[c], x[c], x[c + 1], y + 11, data.getRata()[c]);
                g2.setColor(new Color(200, 200, 200));
                g2.drawLine(0, (int) (y + BARIS), (int) w, (int) (y + BARIS));
                g2.setColor(Color.BLACK);
                y += BARIS;
            }

            if (pageIndex == hal.size() - 1) {
                y += 12;
                g2.setFont(new Font(Font.MONOSPACED, Font.BOLD, 9));
                for (String s : data.getRingkasan()) { g2.drawString(s, 0, (float) (y + 10)); y += RINGKAS; }
            }

            g2.setFont(new Font(Font.SANS_SERIF, Font.ITALIC, 8));
            g2.setStroke(new BasicStroke(0.5f));
            String foot = "Halaman " + (pageIndex + 1) + " dari " + hal.size();
            g2.drawString(foot, (float) (w - g2.getFontMetrics().stringWidth(foot)), (float) (pf.getImageableHeight() - 4));
        } finally {
            g2.dispose();
        }
        return PAGE_EXISTS;
    }

    private static void sel(Graphics2D g2, String teks, double kiri, double kanan, double y, int rata) {
        FontMetrics fm = g2.getFontMetrics();
        double lebar = kanan - kiri - 8;
        String t = teks == null ? "" : teks;
        while (fm.stringWidth(t) > lebar && t.length() > 1) t = t.substring(0, t.length() - 1);
        if (!t.equals(teks) && t.length() > 1) t = t.substring(0, t.length() - 1) + "\u2026";
        float px = rata == ReportData.KANAN ? (float) (kanan - 4 - fm.stringWidth(t)) : (float) (kiri + 4);
        g2.drawString(t, px, (float) y);
    }
}
