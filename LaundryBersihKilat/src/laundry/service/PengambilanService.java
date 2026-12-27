/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service;

import laundry.model.Metode;
import laundry.model.Pengambilan;
import java.math.BigDecimal;

/**
 *
 * @author MyBook Hype AMD
 */

public interface PengambilanService {
    Pengambilan ambil(int idTransaksi, String namaPengambil, BigDecimal bayarSaatAmbil, Metode metode);
    boolean bolehDiambil(int idTransaksi);
}
