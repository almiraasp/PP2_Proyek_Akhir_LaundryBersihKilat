package laundry.service.impl;

import laundry.dao.PelangganDao;
import laundry.model.Pelanggan;
import laundry.model.Peran;
import laundry.service.PelangganService;
import laundry.util.Db;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.util.exception.BusinessRuleException;
import laundry.util.exception.ValidationException;
import java.util.List;

public class PelangganServiceImpl implements PelangganService {
    private final PelangganDao dao;

    public PelangganServiceImpl(PelangganDao dao) { this.dao = dao; }

    private void validasi(Pelanggan p) {
        p.setNama(Validator.nama("Nama pelanggan", p.getNama()));
        p.setTelepon(Validator.telepon(p.getTelepon()));
        p.setAlamat(Validator.opsional("Alamat", p.getAlamat(), 255));
    }

    private void cekDuplikat(java.sql.Connection c, Pelanggan p, Integer excludeId) throws java.sql.SQLException {
        if (dao.existsByTelepon(c, p.getTelepon(), excludeId)) {
            String pemilik = dao.findByTelepon(c, p.getTelepon()).map(Pelanggan::getNama).orElse("pelanggan lain");
            throw new ValidationException("Nomor telepon sudah terdaftar atas nama " + pemilik);
        }
    }

    @Override
    public int tambah(Pelanggan p) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        validasi(p);
        return Db.executeTx(c -> {
            cekDuplikat(c, p, null);
            return dao.insert(c, p);
        });
    }

    @Override
    public void ubah(Pelanggan p) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        validasi(p);
        Db.executeTx(c -> {
            cekDuplikat(c, p, p.getId());
            if (!dao.update(c, p)) throw new BusinessRuleException("Pelanggan tidak ditemukan");
            return null;
        });
    }

    @Override
    public void hapus(int id) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        Db.executeTx(c -> {
            if (dao.hasTransaksi(c, id))
                throw new BusinessRuleException("Pelanggan tidak dapat dihapus karena sudah memiliki transaksi");
            if (!dao.deleteById(c, id)) throw new BusinessRuleException("Pelanggan tidak ditemukan");
            return null;
        });
    }

    @Override
    public Pelanggan ambil(int id) {
        Session.wajibLogin();
        return Db.execute(c -> dao.findById(c, id)).orElseThrow(() -> new BusinessRuleException("Pelanggan tidak ditemukan"));
    }

    @Override
    public List<Pelanggan> cari(String keyword) {
        Session.wajibLogin();
        String k = Validator.keyword(keyword);
        return Db.execute(c -> dao.search(c, k));
    }
}
