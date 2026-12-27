/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service.impl;

import laundry.dao.DetailTransaksiDao;
import laundry.dao.LayananDao;
import laundry.dao.PelangganDao;
import laundry.dao.PembayaranDao;
import laundry.dao.RiwayatStatusDao;
import laundry.dao.TransaksiDao;
import laundry.model.DetailTransaksi;
import laundry.model.Layanan;
import laundry.model.Pelanggan;
import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.model.RiwayatStatus;
import laundry.model.StatusCucian;
import laundry.model.Tahap;
import laundry.model.Transaksi;
import laundry.model.dto.NotaLengkap;
import laundry.model.dto.TerimaRequest;
import laundry.model.dto.TerimaRequest.ItemRequest;
import laundry.model.dto.TransaksiRingkas;
import laundry.service.PembayaranService;
import laundry.service.TransaksiService;
import laundry.util.Db;
import laundry.util.NotaGenerator;
import laundry.util.Rupiah;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.util.exception.BusinessRuleException;
import laundry.util.exception.ValidationException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;

/**
 *
 * @author MyBook Hype AMD
 */

public class TransaksiServiceImpl implements TransaksiService {
    private final TransaksiDao transaksiDao;
    private final DetailTransaksiDao detailDao;
    private final RiwayatStatusDao riwayatDao;
    private final PelangganDao pelangganDao;
    private final LayananDao layananDao;
    private final PembayaranDao pembayaranDao;
    private final PembayaranService pembayaranService;

    public TransaksiServiceImpl(TransaksiDao transaksiDao, DetailTransaksiDao detailDao, RiwayatStatusDao riwayatDao,
                                PelangganDao pelangganDao, LayananDao layananDao, PembayaranDao pembayaranDao,
                                PembayaranService pembayaranService) {
        this.transaksiDao = transaksiDao;
        this.detailDao = detailDao;
        this.riwayatDao = riwayatDao;
        this.pelangganDao = pelangganDao;
        this.layananDao = layananDao;
        this.pembayaranDao = pembayaranDao;
        this.pembayaranService = pembayaranService;
    }

    @Override
    public Transaksi terima(TerimaRequest req) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        if (req.getIdPelanggan() <= 0) throw new ValidationException("Pilih pelanggan terlebih dahulu");
        if (req.getItems().isEmpty()) throw new ValidationException("Tambahkan minimal satu layanan");
        BigDecimal bayarMuka = req.getBayarMuka() == null ? BigDecimal.ZERO : req.getBayarMuka();
        if (bayarMuka.signum() < 0) throw new ValidationException("Pembayaran muka tidak boleh negatif");
        String catatan = Validator.opsional("Catatan", req.getCatatan(), 255);
        Pengguna user = Session.get();

        return Db.executeTx(c -> {
            Pelanggan pel = pelangganDao.findById(c, req.getIdPelanggan())
                    .orElseThrow(() -> new BusinessRuleException("Pelanggan tidak ditemukan"));
            Transaksi trx = new Transaksi();
            Set<Integer> sudah = new HashSet<>();
            int estimasi = 1;
            for (ItemRequest it : req.getItems()) {
                if (!sudah.add(it.idLayanan)) throw new ValidationException("Layanan sudah ada pada nota ini");
                Layanan l = layananDao.findById(c, it.idLayanan)
                        .orElseThrow(() -> new BusinessRuleException("Layanan tidak ditemukan"));
                if (!l.isAktif()) throw new BusinessRuleException("Layanan tidak aktif: " + l.getKode());
                BigDecimal qty = Validator.cekKuantitas(l.getJenis(), it.kuantitas);
                BigDecimal subtotal = l.hitungBiaya(qty);          // polimorfisme: tanpa if per jenis
                trx.tambahDetail(DetailTransaksi.dari(l, qty, subtotal));
                estimasi = Math.max(estimasi, l.getEstimasiHari());
            }
            if (bayarMuka.compareTo(trx.getTotal()) > 0)
                throw new ValidationException("Pembayaran melebihi total tagihan (" + Rupiah.format(trx.getTotal()) + ")");

            LocalDate hariIni = LocalDate.now();
            LocalDateTime sekarang = LocalDateTime.now();
            trx.setNoNota(NotaGenerator.berikut(hariIni,
                    transaksiDao.maxNotaDenganPrefix(c, NotaGenerator.prefix(hariIni))));
            trx.setIdPelanggan(pel.getId());
            trx.setIdPengguna(user.getId());
            trx.setTglMasuk(sekarang);
            trx.setTglEstimasi(hariIni.plusDays(estimasi));
            trx.setStatus(StatusCucian.DITERIMA);
            trx.setCatatan(catatan);
            int id = transaksiDao.insert(c, trx);
            trx.setId(id);
            for (DetailTransaksi d : trx.getDetails()) d.setIdTransaksi(id);
            detailDao.insertBatch(c, trx.getDetails());
            riwayatDao.insert(c, new RiwayatStatus(id, null, StatusCucian.DITERIMA, sekarang, user.getId(), "Cucian diterima"));
            if (bayarMuka.signum() > 0) pembayaranService.catat(c, id, bayarMuka, req.getMetode(), Tahap.DI_MUKA);
            return muat(c, id);
        });
    }

    @Override
    public void ubahStatus(int idTransaksi, StatusCucian baru, String catatan) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        if (baru == null) throw new ValidationException("Status tujuan wajib dipilih");
        String cat = Validator.opsional("Catatan", catatan, 255);
        Pengguna user = Session.get();
        Db.executeTx(c -> {
            Transaksi t = transaksiDao.findByIdForUpdate(c, idTransaksi)
                    .orElseThrow(() -> new BusinessRuleException("Nota tidak ditemukan"));
            StatusCucian lama = t.getStatus();
            if (lama == StatusCucian.DIAMBIL)
                throw new BusinessRuleException("Nota sudah diambil, status tidak dapat diubah");
            if (baru == StatusCucian.DIAMBIL)
                throw new BusinessRuleException("Status DIAMBIL hanya dapat diisi lewat proses Pengambilan");
            if (!lama.bolehKe(baru))
                throw new BusinessRuleException("Status harus berurutan: " + lama + " \u2192 " + lama.berikutnya());
            if (!transaksiDao.updateStatus(c, idTransaksi, lama, baru))
                throw new BusinessRuleException("Status nota sudah diubah pengguna lain. Muat ulang data.");
            riwayatDao.insert(c, new RiwayatStatus(idTransaksi, lama, baru, LocalDateTime.now(), user.getId(), cat));
            return null;
        });
    }

    @Override
    public Optional<Transaksi> cariNota(String noNota) {
        Session.wajibLogin();
        String nota = Validator.wajib("Nomor nota", noNota);
        return Db.execute(c -> {
            Optional<Transaksi> t = transaksiDao.findByNoNota(c, nota);
            if (t.isPresent()) t.get().getDetails().addAll(detailDao.findByTransaksi(c, t.get().getId()));
            return t;
        });
    }

    @Override
    public NotaLengkap lengkap(int idTransaksi) {
        Session.wajibLogin();
        return Db.execute(c -> new NotaLengkap(muat(c, idTransaksi),
                pembayaranDao.findByTransaksi(c, idTransaksi), riwayatDao.findByTransaksi(c, idTransaksi)));
    }

    @Override
    public List<TransaksiRingkas> cari(String keyword, StatusCucian status, LocalDate dari, LocalDate sampai) {
        Session.wajibLogin();
        String k = Validator.keyword(keyword);
        if (dari != null && sampai != null) Validator.rentang(dari, sampai);
        return Db.execute(c -> transaksiDao.search(c, k, status, dari, sampai));
    }

    @Override
    public BigDecimal sisaTagihan(int idTransaksi) {
        Session.wajibLogin();
        return Db.execute(c -> muat(c, idTransaksi)).sisa();
    }

    private Transaksi muat(Connection c, int id) throws SQLException {
        Transaksi t = transaksiDao.findById(c, id).orElseThrow(() -> new BusinessRuleException("Nota tidak ditemukan"));
        t.getDetails().addAll(detailDao.findByTransaksi(c, id));
        return t;
    }
}
