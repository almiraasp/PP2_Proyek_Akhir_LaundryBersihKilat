package laundry.service;

import laundry.model.StatusCucian;
import laundry.model.dto.LaporanPendapatan;
import laundry.model.dto.LaporanStatus;
import java.time.LocalDate;

public interface LaporanService {

    LaporanPendapatan laporanPendapatan(LocalDate dari, LocalDate sampai);

    LaporanStatus laporanPerStatus(StatusCucian statusAtauNull);
}
