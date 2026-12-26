/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.util;

import laundry.config.AppConstantss
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

/**
 *
 * @author macbook
 */

public final class Tanggal {
    private static final DateTimeFormatter D = DateTimeFormatter.ofPattern(AppConstants.FORMAT_TANGGAL);
    private static final DateTimeFormatter DJ = DateTimeFormatter.ofPattern(AppConstants.FORMAT_TANGGAL_JAM);

    private Tanggal() {}

    public static String format(LocalDate d) { return d == null ? "-" : D.format(d); }
    public static String format(LocalDateTime d) { return d == null ? "-" : DJ.format(d); }
}