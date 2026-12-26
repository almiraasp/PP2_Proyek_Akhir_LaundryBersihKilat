package laundry.model;

import laundry.util.Validator;
import laundry.util.exception.ValidationException;
import java.math.BigDecimal;
import java.math.RoundingMode;

public abstract class Layanan {
    private int id;
    private String kode;
    private String nama;
    private BigDecimal tarif;
    private Kecepatan kecepatan = Kecepatan.REGULER;
    private BigDecimal faktorKecepatan = BigDecimal.ONE;
    private int estimasiHari = 3;
    private boolean aktif = true;

    protected Layanan(String kode, String nama, BigDecimal tarif, Kecepatan kecepatan, BigDecimal faktorKecepatan) {
        setKode(kode);
        setNama(nama);
        setTarif(tarif);
        setKecepatan(kecepatan);
        setFaktorKecepatan(faktorKecepatan);
    }

    public abstract BigDecimal hitungBiaya(BigDecimal kuantitas);

    public abstract JenisLayanan getJenis();

    public abstract String satuanLabel();

    protected BigDecimal terapkanFaktor(BigDecimal dasar) {
        return dasar.multiply(faktorKecepatan).setScale(0, RoundingMode.HALF_UP);
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getKode() { return kode; }
    public void setKode(String kode) { this.kode = Validator.kode(kode); }
    public String getNama() { return nama; }
    public void setNama(String nama) {
        String v = Validator.wajib("Nama layanan", nama);
        if (v.length() > 80) throw new ValidationException("Nama layanan maksimal 80 karakter");
        this.nama = v;
    }
    public BigDecimal getTarif() { return tarif; }
    public void setTarif(BigDecimal tarif) { this.tarif = Validator.cekTarif(tarif); }
    public Kecepatan getKecepatan() { return kecepatan; }
    public void setKecepatan(Kecepatan kecepatan) {
        if (kecepatan == null) throw new ValidationException("Kecepatan layanan wajib dipilih");
        this.kecepatan = kecepatan;
    }
    public BigDecimal getFaktorKecepatan() { return faktorKecepatan; }
    public void setFaktorKecepatan(BigDecimal f) {
        if (f == null || f.compareTo(new BigDecimal("0.5")) < 0 || f.compareTo(new BigDecimal("5")) > 0)
            throw new ValidationException("Faktor kecepatan harus 0,5 - 5");
        this.faktorKecepatan = f;
    }
    public int getEstimasiHari() { return estimasiHari; }
    public void setEstimasiHari(int estimasiHari) {
        if (estimasiHari < 1 || estimasiHari > 30) throw new ValidationException("Estimasi hari harus 1 - 30");
        this.estimasiHari = estimasiHari;
    }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override public String toString() { return kode + " - " + nama; }
}
