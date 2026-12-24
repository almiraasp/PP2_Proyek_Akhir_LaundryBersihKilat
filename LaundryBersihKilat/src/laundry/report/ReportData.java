/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.report;

import java.util.ArrayList;
import java.util.List;

/**
 *
 * @author macbook
 */
public class ReportData {
    public static final int KIRI = 0;
    public static final int KANAN = 1;

    private final String judul;
    private final List<String> parameter = new ArrayList<>();
    private final String[] header;
    private final double[] bobotKolom;
    private final int[] rata;
    private final List<String[]> baris = new ArrayList<>();
    private final List<String> ringkasan = new ArrayList<>();

    public ReportData(String judul, String[] header, double[] bobotKolom, int[] rata) {
        this.judul = judul;
        this.header = header;
        this.bobotKolom = bobotKolom;
        this.rata = rata;
    }

    public ReportData param(String p) { parameter.add(p); return this; }
    public ReportData baris(String... sel) { baris.add(sel); return this; }
    public ReportData ringkas(String r) { ringkasan.add(r); return this; }

    public String getJudul() { return judul; }
    public List<String> getParameter() { return parameter; }
    public String[] getHeader() { return header; }
    public double[] getBobotKolom() { return bobotKolom; }
    public int[] getRata() { return rata; }
    public List<String[]> getBaris() { return baris; }
    public List<String> getRingkasan() { return ringkasan; }
}
