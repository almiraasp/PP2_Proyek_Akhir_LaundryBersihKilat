package laundry.service.impl;

import laundry.dao.LayananDao;
import laundry.model.JenisLayanan;
import laundry.model.Layanan;
import laundry.model.Peran;
import laundry.model.dto.TerimaRequest.ItemRequest;
import laundry.service.LayananService;
import laundry.util.Db;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.util.exception.BusinessRuleException;
import laundry.util.exception.ValidationException;
import java.math.BigDecimal;
import java.util.List;

public class LayananServiceImpl implements LayananService {
    private final LayananDao dao;

    public LayananServiceImpl(LayananDao dao) { this.dao = dao; }

    @Override
    public int tambah(Layanan l) {
        Session.requirePeran(Peran.ADMIN);
        return Db.executeTx(c -> {
            if (dao.existsByKode(c, l.getKode(), null)) throw new ValidationException("Kode layanan sudah ada");
            return dao.insert(c, l);
        });
    }

    @Override
    public void ubah(Layanan l) {
        Session.requirePeran(Peran.ADMIN);
        Db.executeTx(c -> {
            if (dao.existsByKode(c, l.getKode(), l.getId())) throw new ValidationException("Kode layanan sudah ada");
            if (!dao.update(c, l)) throw new BusinessRuleException("Layanan tidak ditemukan");
            return null;
        });
    }

    @Override
    public void setAktif(int id, boolean aktif) {
        Session.requirePeran(Peran.ADMIN);
        Db.execute(c -> dao.setAktif(c, id, aktif));
    }

    @Override
    public List<Layanan> daftarAktif() {
        Session.wajibLogin();
        return Db.execute(dao::findAktif);
    }

    @Override
    public List<Layanan> cari(String keyword, JenisLayanan jenis) {
        Session.wajibLogin();
        String k = Validator.keyword(keyword);
        return Db.execute(c -> dao.search(c, k, jenis));
    }

    @Override
    public ItemRequest buatItem(int idLayanan, String kuantitasInput) {
        Session.wajibLogin();
        Layanan l = Db.execute(c -> dao.findById(c, idLayanan))
                .orElseThrow(() -> new BusinessRuleException("Layanan tidak ditemukan"));
        if (!l.isAktif()) throw new BusinessRuleException("Layanan tidak aktif: " + l.getKode());
        BigDecimal qty = Validator.kuantitas(l.getJenis(), kuantitasInput);
        return new ItemRequest(l.getId(), qty, l.toString(), l.satuanLabel(), l.hitungBiaya(qty));
    }
}
