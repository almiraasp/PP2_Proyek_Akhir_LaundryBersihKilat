/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;

/**
 *
 * @author macbook
 */

public final class Rupiah {
    private Rupiah() {}

    /** 54500 -> "Rp 54.500" */
    public static String format(BigDecimal nilai) {
        if (nilai == null) nilai = BigDecimal.ZERO;
        DecimalFormatSymbols s = new DecimalFormatSymbols();
        s.setGroupingSeparator('.');
        s.setDecimalSeparator(',');
        return "Rp " + new DecimalFormat("#,##0", s).format(nilai.setScale(0, RoundingMode.HALF_UP));
    }
}