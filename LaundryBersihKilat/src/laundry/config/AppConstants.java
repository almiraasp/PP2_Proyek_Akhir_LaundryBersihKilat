package laundry.config;

import java.math.BigDecimal;

public final class AppConstants {
    private AppConstants() {}
    public static final BigDecimal MIN_KG = new BigDecimal("0.1");
    public static final BigDecimal MAX_KG = new BigDecimal("50");
    public static final int MAX_ITEM_JUMLAH = 100;
    public static final BigDecimal MAX_TARIF = new BigDecimal("1000000");
    public static final int MAX_RENTANG_HARI = 366;
    public static final int MAX_KEYWORD = 50;
    public static final String FORMAT_TANGGAL = "dd-MM-yyyy";
    public static final String FORMAT_TANGGAL_JAM = "dd-MM-yyyy HH:mm";
    public static final String PREFIX_NOTA = "BK";
}
