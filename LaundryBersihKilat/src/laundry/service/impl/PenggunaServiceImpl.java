package laundry.service.impl;

import laundry.dao.PenggunaDao;
import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.service.PenggunaService;
import laundry.util.Db;
import laundry.util.PasswordUtil;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.util.exception.BusinessRuleException;
import laundry.util.exception.ValidationException;
import java.util.List;

public class PenggunaServiceImpl implements PenggunaService {
    private final PenggunaDao dao;

    public PenggunaServiceImpl(PenggunaDao dao) { this.dao = dao; }

    private void validasi(Pengguna p, Integer excludeId) {
        p.setUsername(Validator.username(p.getUsername()));
        p.setNamaLengkap(Validator.nama("Nama lengkap", p.getNamaLengkap()));
        if (p.getPeran() == null) throw new ValidationException("Peran wajib dipilih");
    }

    @Override
    public int tambah(Pengguna p, String passwordPlain) {
        Session.requirePeran(Peran.ADMIN);
        validasi(p, null);
        Validator.passwordBaru(passwordPlain);
        p.setPasswordHash(PasswordUtil.hash(passwordPlain));
        return Db.executeTx(c -> {
            if (dao.existsByUsername(c, p.getUsername(), null)) throw new ValidationException("Username sudah dipakai");
            return dao.insert(c, p);
        });
    }

    @Override
    public void ubah(Pengguna p) {
        Session.requirePeran(Peran.ADMIN);
        validasi(p, p.getId());
        Db.executeTx(c -> {
            if (dao.existsByUsername(c, p.getUsername(), p.getId())) throw new ValidationException("Username sudah dipakai");
            if (Session.get().getId() == p.getId() && (!p.isAktif() || p.getPeran() != Peran.ADMIN))
                throw new BusinessRuleException("Anda tidak dapat menonaktifkan atau menurunkan peran akun sendiri");
            if (!dao.update(c, p)) throw new BusinessRuleException("Pengguna tidak ditemukan");
            return null;
        });
    }

    @Override
    public void gantiPassword(int id, String passwordBaru) {
        Session.requirePeran(Peran.ADMIN);
        Validator.passwordBaru(passwordBaru);
        String hash = PasswordUtil.hash(passwordBaru);
        Db.execute(c -> {
            if (!dao.updatePassword(c, id, hash)) throw new BusinessRuleException("Pengguna tidak ditemukan");
            return null;
        });
    }

    @Override
    public void setAktif(int id, boolean aktif) {
        Session.requirePeran(Peran.ADMIN);
        if (!aktif && Session.get().getId() == id)
            throw new BusinessRuleException("Anda tidak dapat menonaktifkan akun sendiri");
        Db.execute(c -> dao.setAktif(c, id, aktif));
    }

    @Override
    public List<Pengguna> cari(String keyword) {
        Session.requirePeran(Peran.ADMIN);
        String k = Validator.keyword(keyword);
        return Db.execute(c -> dao.search(c, k));
    }
}
