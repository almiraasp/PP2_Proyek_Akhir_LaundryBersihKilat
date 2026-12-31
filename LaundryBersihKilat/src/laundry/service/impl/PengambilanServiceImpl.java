/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service.impl;

import laundry.dao.PengambilanDao;
import laundry.dao.RiwayatStatusDao;
import laundry.dao.TransaksiDao;
import laundry.model.Metode;
import laundry.model.Pengambilan;
import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.model.RiwayatStatus;
import laundry.model.StatusCucian;
import laundry.model.Tahap;
import laundry.model.Transaksi;
import laundry.service.PembayaranService;
import laundry.service.PengambilanService;
import laundry.util.Db;
import laundry.util.Rupiah;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.util.exception.BusinessRuleException;
import laundry.util.exception.ValidationException;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 *
 * @author MyBook Hype AMD
 */

public class PengambilanServiceImpl implements PengambilanService {
    private final TransaksiDao transaksiDao;
    private final PengambilanDao pengambilanDao;
    private final RiwayatStatusDao riwayatDao;
    private final PembayaranService pembayaranService;

    public PengambilanServiceImpl(TransaksiDao transaksiDao, PengambilanDao pengambilanDao,
                                  RiwayatStatusDao riwayatDao, PembayaranService pembayaranService) {
        this.transaksiDao = transaksiDao;
        this.pengambilanDao = pengambilanDao;
        this.riwayatDao = riwayatDao;
        this.pembayaranService = pembayaranService;
    }

    @Override
    public Pengambilan ambil(int idTransaksi, String namaPengambil, BigDecimal bayarSaatAmbil, Metode metode) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        String nama = Validator.nama("Nama pengambil", namaPengambil);
        BigDecimal bayar = bayarSaatAmbil == null ? BigDecimal.ZERO : bayarSaatAmbil;
        if (bayar.signum() < 0) throw new ValidationException("Pembayaran tidak boleh negatif");
        Pengguna user = Session.get();

        return Db.executeTx(c -> {
            Transaksi t = transaksiDao.findByIdForUpdate(c, idTransaksi)
                    .orElseThrow(() -> new BusinessRuleException("Nota tidak ditemukan"));
            if (t.getStatus() == StatusCucian.DIAMBIL || pengambilanDao.existsByTransaksi(c, idTransaksi))
                throw new BusinessRuleException("Nota ini sudah diambil");
            if (t.getStatus() != StatusCucian.SIAP)
                throw new BusinessRuleException("Cucian belum siap diambil (status: " + t.getStatus() + ")");
            BigDecimal sisa = t.sisa();
            if (sisa.signum() > 0) {
                if (bayar.compareTo(sisa) < 0)
                    throw new BusinessRuleException("Belum lunas. Sisa " + Rupiah.format(sisa));
                pembayaranService.catat(c, idTransaksi, bayar, metode == null ? Metode.TUNAI : metode, Tahap.SAAT_AMBIL);
            } else if (bayar.signum() > 0) {
                throw new ValidationException("Nota sudah lunas, tidak perlu pembayaran lagi");
            }
            LocalDateTime sekarang = LocalDateTime.now();
            Pengambilan p = new Pengambilan();
            p.setIdTransaksi(idTransaksi);
            p.setIdPengguna(user.getId());
            p.setTglAmbil(sekarang);
            p.setNamaPengambil(nama);
            p.setId(pengambilanDao.insert(c, p));
            if (!transaksiDao.updateStatus(c, idTransaksi, StatusCucian.SIAP, StatusCucian.DIAMBIL))
                throw new BusinessRuleException("Status nota sudah diubah pengguna lain. Muat ulang data.");
            riwayatDao.insert(c, new RiwayatStatus(idTransaksi, StatusCucian.SIAP, StatusCucian.DIAMBIL,
                    sekarang, user.getId(), "Diambil oleh " + nama));
            return p;
        });
    }

    @Override
    public boolean bolehDiambil(int idTransaksi) {
        Session.wajibLogin();
        return Db.execute(c -> transaksiDao.findById(c, idTransaksi))
                .map(t -> t.getStatus() == StatusCucian.SIAP && t.lunas()).orElse(false);
    }
}
