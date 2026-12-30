package laundry.util;

import laundry.config.AppConstants;
import laundry.model.JenisLayanan;
import laundry.util.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.time.format.ResolverStyle;
import java.time.temporal.ChronoUnit;
import java.util.regex.Pattern;

public final class Validator {
    private static final Pattern USERNAME = Pattern.compile("[A-Za-z0-9_]{4,30}");
    private static final Pattern TELEPON = Pattern.compile("(08|628)\\d{8,11}");
    private static final Pattern KODE = Pattern.compile("[A-Za-z0-9\\-]{1,10}");
    private static final Pattern ANGKA = Pattern.compile("\\d+([.,]\\d+)?");
    private static final Pattern RUPIAH_RIBUAN = Pattern.compile("\\d{1,3}(\\.\\d{3})+(,\\d{1,2})?");
    private static final Pattern RUPIAH_BIASA = Pattern.compile("\\d+([.,]\\d{1,2})?");
    private static final DateTimeFormatter TGL =
            DateTimeFormatter.ofPattern("dd-MM-uuuu").withResolverStyle(ResolverStyle.STRICT);

    private Validator() {}

    public static String wajib(String field, String nilai) {
        String v = nilai == null ? "" : nilai.trim();
        if (v.isEmpty()) throw new ValidationException(field + " wajib diisi");
        return v;
    }

    public static String passwordWajib(String nilai) {
        if (nilai == null || nilai.isEmpty()) throw new ValidationException("Kata sandi wajib diisi");
        return nilai;
    }

    public static String username(String nilai) {
        String v = wajib("Username", nilai);
        if (!USERNAME.matcher(v).matches())
            throw new ValidationException("Username 4-30 karakter, hanya huruf, angka, dan garis bawah");
        return v;
    }

    public static String passwordBaru(String nilai) {
        if (nilai == null || nilai.length() < 6) throw new ValidationException("Kata sandi minimal 6 karakter");
        if (nilai.length() > 72) throw new ValidationException("Kata sandi maksimal 72 karakter");
        return nilai;
    }

    public static String nama(String field, String nilai) {
        String v = wajib(field, nilai);
        if (v.length() < 2 || v.length() > 100)
            throw new ValidationException(field + " wajib diisi (2-100 karakter)");
        if (v.matches("[\\d\\s]+")) throw new ValidationException(field + " tidak boleh hanya angka");
        return v;
    }

    public static String opsional(String field, String nilai, int maks) {
        String v = nilai == null ? "" : nilai.trim();
        if (v.length() > maks) throw new ValidationException(field + " maksimal " + maks + " karakter");
        return v.isEmpty() ? null : v;
    }

    public static String telepon(String nilai) {
        String v = wajib("Nomor telepon", nilai).replaceAll("[\\s-]", "");
        if (!TELEPON.matcher(v).matches())
            throw new ValidationException("Format telepon tidak valid (contoh: 081234567890)");
        return v;
    }

    public static String kode(String nilai) {
        String v = wajib("Kode layanan", nilai);
        if (!KODE.matcher(v).matches())
            throw new ValidationException("Kode layanan maksimal 10 karakter (huruf, angka, tanda minus)");
        return v.toUpperCase();
    }

    public static BigDecimal angka(String field, String nilai) {
        String v = wajib(field, nilai);
        if (!ANGKA.matcher(v).matches())
            throw new ValidationException("Masukkan angka yang valid untuk " + field.toLowerCase());
        return new BigDecimal(v.replace(',', '.'));
    }

    public static BigDecimal uang(String field, String nilai) {
        String v = wajib(field, nilai).replaceAll("(?i)rp", "").replace(" ", "");
        if (RUPIAH_RIBUAN.matcher(v).matches()) v = v.replace(".", "").replace(',', '.');
        else if (RUPIAH_BIASA.matcher(v).matches()) v = v.replace(',', '.');
        else throw new ValidationException("Masukkan nominal yang valid untuk " + field.toLowerCase());
        return new BigDecimal(v);
    }

    public static BigDecimal tarif(String nilai) {
        return cekTarif(uang("Tarif", nilai));
    }

    public static BigDecimal cekTarif(BigDecimal t) {
        if (t == null || t.signum() <= 0) throw new ValidationException("Tarif harus lebih dari 0");
        if (t.compareTo(AppConstants.MAX_TARIF) > 0) throw new ValidationException("Tarif maksimal Rp 1.000.000");
        return t;
    }

    public static BigDecimal berat(String nilai) {
        return cekBerat(angka("Berat", nilai));
    }

    public static BigDecimal cekBerat(BigDecimal kg) {
        if (kg == null) throw new ValidationException("Berat wajib diisi");
        if (kg.stripTrailingZeros().scale() > 2) throw new ValidationException("Berat maksimal 2 angka desimal");
        if (kg.compareTo(AppConstants.MIN_KG) < 0 || kg.compareTo(AppConstants.MAX_KG) > 0)
            throw new ValidationException("Berat harus 0,1 - 50 kg");
        return kg;
    }

    public static BigDecimal jumlahItem(String nilai) {
        String v = wajib("Jumlah", nilai);
        if (!v.matches("\\d+")) throw new ValidationException("Jumlah harus bilangan bulat 1-" + AppConstants.MAX_ITEM_JUMLAH);
        return cekJumlah(new BigDecimal(v));
    }

    public static BigDecimal cekJumlah(BigDecimal n) {
        if (n == null || n.stripTrailingZeros().scale() > 0
                || n.compareTo(BigDecimal.ONE) < 0 || n.compareTo(BigDecimal.valueOf(AppConstants.MAX_ITEM_JUMLAH)) > 0)
            throw new ValidationException("Jumlah harus bilangan bulat 1-" + AppConstants.MAX_ITEM_JUMLAH);
        return n;
    }

    public static BigDecimal kuantitas(JenisLayanan jenis, String nilai) {
        return jenis == JenisLayanan.KILOAN ? berat(nilai) : jumlahItem(nilai);
    }

    public static BigDecimal cekKuantitas(JenisLayanan jenis, BigDecimal nilai) {
        return jenis == JenisLayanan.KILOAN ? cekBerat(nilai) : cekJumlah(nilai);
    }

    public static LocalDate tanggal(String field, String nilai) {
        String v = wajib(field, nilai);
        try {
            return LocalDate.parse(v, TGL);
        } catch (DateTimeParseException e) {
            throw new ValidationException(field + " tidak valid. Gunakan format dd-MM-yyyy (contoh 18-12-2026)");
        }
    }

    public static LocalDate tanggalOpsional(String field, String nilai) {
        return nilai == null || nilai.trim().isEmpty() ? null : tanggal(field, nilai);
    }

    public static void rentang(LocalDate dari, LocalDate sampai) {
        if (dari == null || sampai == null) throw new ValidationException("Tanggal awal dan akhir wajib diisi");
        if (sampai.isBefore(dari)) throw new ValidationException("Tanggal akhir tidak boleh sebelum tanggal awal");
        if (ChronoUnit.DAYS.between(dari, sampai) > AppConstants.MAX_RENTANG_HARI)
            throw new ValidationException("Rentang tanggal maksimal " + AppConstants.MAX_RENTANG_HARI + " hari");
    }

    public static String keyword(String nilai) {
        String v = nilai == null ? "" : nilai.trim();
        if (v.length() > AppConstants.MAX_KEYWORD)
            throw new ValidationException("Kata kunci maksimal " + AppConstants.MAX_KEYWORD + " karakter");
        return v;
    }
}
