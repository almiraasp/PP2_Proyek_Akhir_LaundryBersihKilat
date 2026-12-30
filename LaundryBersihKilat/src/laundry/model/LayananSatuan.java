package laundry.model;

import laundry.util.exception.ValidationException;
import java.math.BigDecimal;

public class LayananSatuan extends Layanan {

    public LayananSatuan(String kode, String nama, BigDecimal tarifPerItem, Kecepatan kecepatan, BigDecimal faktor) {
        super(kode, nama, tarifPerItem, kecepatan, faktor);
    }

    @Override
    public BigDecimal hitungBiaya(BigDecimal jumlah) {
        if (jumlah == null || jumlah.signum() <= 0 || jumlah.stripTrailingZeros().scale() > 0)
            throw new ValidationException("Jumlah item harus bilangan bulat lebih dari 0");
        return terapkanFaktor(getTarif().multiply(jumlah));
    }

    @Override public JenisLayanan getJenis() { return JenisLayanan.SATUAN; }
    @Override public String satuanLabel() { return "pcs"; }
}
