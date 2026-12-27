/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.util;

import laundry.config.AppConstants;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author MyBook Hype AMD
 */

/** Nomor nota: BK-yyyyMMdd-nnnn (urutan per hari). */
public final class NotaGenerator {
    private NotaGenerator() {}

    public static String prefix(LocalDate tgl) {
        return AppConstants.PREFIX_NOTA + "-" + DateTimeFormatter.BASIC_ISO_DATE.format(tgl) + "-";
    }

    /** @param notaTerbesar nota terbesar pada hari itu, atau null bila belum ada. */
    public static String berikut(LocalDate tgl, String notaTerbesar) {
        int urut = 1;
        if (notaTerbesar != null && notaTerbesar.length() > prefix(tgl).length()) {
            try { urut = Integer.parseInt(notaTerbesar.substring(prefix(tgl).length())) + 1; }
            catch (NumberFormatException ignored) { }
        }
        return prefix(tgl) + String.format("%04d", urut);
    }
}
