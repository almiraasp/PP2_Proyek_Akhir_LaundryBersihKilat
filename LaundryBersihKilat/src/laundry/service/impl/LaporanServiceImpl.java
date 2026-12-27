package laundry.service.impl;

import laundry.dao.PembayaranDao;
import laundry.dao.TransaksiDao;
import laundry.model.Peran;
import laundry.model.StatusCucian;
import laundry.model.dto.LaporanPendapatan;
import laundry.model.dto.LaporanPendapatanRow;
import laundry.model.dto.LaporanStatus;
import laundry.model.dto.TransaksiRingkas;
import laundry.service.LaporanService;
import laundry.util.Db;
import laundry.util.Session;
import laundry.util.Validator;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public class LaporanServiceImpl implements LaporanService {
    private final PembayaranDao pembayaranDao;
    private final TransaksiDao transaksiDao;

    public LaporanServiceImpl(PembayaranDao pembayaranDao, TransaksiDao transaksiDao) {
        this.pembayaranDao = pembayaranDao;
        this.transaksiDao = transaksiDao;
    }

    @Override
    public LaporanPendapatan laporanPendapatan(LocalDate dari, LocalDate sampai) {
        Session.requirePeran(Peran.ADMIN);
        Validator.rentang(dari, sampai);
        return Db.execute(c -> {
            List<LaporanPendapatanRow> baris = pembayaranDao.laporanPendapatan(c, dari, sampai);
            BigDecimal total = pembayaranDao.sumPendapatan(c, dari, sampai);
            return new LaporanPendapatan(dari, sampai, baris, total);
        });
    }

    @Override
    public LaporanStatus laporanPerStatus(StatusCucian statusAtauNull) {
        Session.requirePeran(Peran.ADMIN, Peran.PETUGAS);
        return Db.execute(c -> {
            List<TransaksiRingkas> baris = transaksiDao.search(c, null, statusAtauNull, null, null);
            Map<StatusCucian, Integer> jumlah = transaksiDao.countGroupByStatus(c);
            return new LaporanStatus(statusAtauNull, baris, jumlah);
        });
    }
}
