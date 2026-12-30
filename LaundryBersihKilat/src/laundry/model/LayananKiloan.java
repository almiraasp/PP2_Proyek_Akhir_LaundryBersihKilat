package laundry.model;

import laundry.util.exception.ValidationException;
import java.math.BigDecimal;

public class LayananKiloan extends Layanan {
    private BigDecimal minimumKg;

    public LayananKiloan(String kode, String nama, BigDecimal tarifPerKg, Kecepatan kecepatan,
                         BigDecimal faktor, BigDecimal minimumKg) {
        super(kode, nama, tarifPerKg, kecepatan, faktor);
        setMinimumKg(minimumKg);
    }

    @Override
    public BigDecimal hitungBiaya(BigDecimal kg) {
        if (kg == null || kg.signum() <= 0) throw new ValidationException("Berat harus lebih dari 0");
        BigDecimal dikenakan = kg.max(minimumKg);
        return terapkanFaktor(getTarif().multiply(dikenakan));
    }

    @Override public JenisLayanan getJenis() { return JenisLayanan.KILOAN; }
    @Override public String satuanLabel() { return "kg"; }

    public BigDecimal getMinimumKg() { return minimumKg; }
    public void setMinimumKg(BigDecimal minimumKg) {
        if (minimumKg == null || minimumKg.signum() <= 0 || minimumKg.compareTo(new BigDecimal("50")) > 0)
            throw new ValidationException("Minimum kg harus lebih dari 0 dan maksimal 50");
        this.minimumKg = minimumKg;
    }
}
