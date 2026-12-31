/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service.impl;

import laundry.dao.PembayaranDao;
import laundry.dao.TransaksiDao;
import laundry.model.Metode;
import laundry.model.Pembayaran;
import laundry.model.Peran;
import laundry.model.StatusCucian;
import laundry.model.Tahap;
import laundry.model.Transaksi;
import laundry.service.PembayaranService;
import laundry.util.Db;
import laundry.util.Rupiah;
import laundry.util.Session;
import laundry.util.exception.BusinessRuleException;
import laundry.util.exception.ValidationException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */

public class PembayaranServiceImpl implements PembayaranService {
    private final PembayaranDao pembayaranDao;
    private final TransaksiDao transaksiDao;

    public PembayaranServiceImpl(PembayaranDao pembayaranDao, TransaksiDao transaksiDao) {
        this.pembayaranDao = pembayaranDao;
        this.transaksiDao = transaksiDao;
    }

    @Override
    public Pembayaran catat(int idTransaksi, BigDecimal jumlah, Metode metode) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        return Db.executeTx(c -> {
            Transaksi t = transaksiDao.findByIdForUpdate(c, idTransaksi)
                    .orElseThrow(() -> new BusinessRuleException("Nota tidak ditemukan"));
            Tahap tahap = t.getStatus() == StatusCucian.SIAP ? Tahap.SAAT_AMBIL : Tahap.DI_MUKA;
            return catat(c, idTransaksi, jumlah, metode, tahap);
        });
    }

    @Override
    public Pembayaran catat(Connection c, int idTransaksi, BigDecimal jumlah, Metode metode, Tahap tahap)
            throws SQLException {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        if (jumlah == null || jumlah.signum() <= 0) throw new ValidationException("Jumlah pembayaran harus lebih dari 0");
        if (metode == null) throw new ValidationException("Metode pembayaran wajib dipilih");
        Transaksi t = transaksiDao.findByIdForUpdate(c, idTransaksi)
                .orElseThrow(() -> new BusinessRuleException("Nota tidak ditemukan"));
        BigDecimal sisa = t.sisa();
        if (sisa.signum() <= 0) throw new BusinessRuleException("Nota sudah lunas");
        if (jumlah.compareTo(sisa) > 0)
            throw new ValidationException("Jumlah melebihi sisa tagihan (" + Rupiah.format(sisa) + ")");
        Pembayaran p = new Pembayaran();
        p.setIdTransaksi(idTransaksi);
        p.setIdPengguna(Session.get().getId());
        p.setTglBayar(LocalDateTime.now());
        p.setTahap(tahap);
        p.setMetode(metode);
        p.setJumlah(jumlah);
        p.setId(pembayaranDao.insert(c, p));
        transaksiDao.addTotalDibayar(c, idTransaksi, jumlah);
        return p;
    }

    @Override
    public List<Pembayaran> riwayat(int idTransaksi) {
        Session.wajibLogin();
        return Db.execute(c -> pembayaranDao.findByTransaksi(c, idTransaksi));
    }

    @Override
    public boolean lunas(int idTransaksi) {
        Session.wajibLogin();
        return Db.execute(c -> transaksiDao.findById(c, idTransaksi)).map(Transaksi::lunas).orElse(false);
    }
}
