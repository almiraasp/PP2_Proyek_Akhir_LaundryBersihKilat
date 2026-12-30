package laundry.model.dto;

import laundry.model.StatusCucian;
import java.util.List;
import java.util.Map;

public final class LaporanStatus {

    public final StatusCucian filter;
    public final List<TransaksiRingkas> baris;
    public final Map<StatusCucian, Integer> jumlahPerStatus;

    public LaporanStatus(StatusCucian filter, List<TransaksiRingkas> baris, Map<StatusCucian, Integer> jumlahPerStatus) {
        this.filter = filter;
        this.baris = baris;
        this.jumlahPerStatus = jumlahPerStatus;
    }
}
