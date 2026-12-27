package laundry.service;

import laundry.model.JenisLayanan;
import laundry.model.Layanan;
import laundry.model.dto.TerimaRequest.ItemRequest;
import java.util.List;

public interface LayananService {

    int tambah(Layanan l);

    void ubah(Layanan l);

    void setAktif(int id, boolean aktif);
    List<Layanan> daftarAktif();
    List<Layanan> cari(String keyword, JenisLayanan jenis);

    ItemRequest buatItem(int idLayanan, String kuantitasInput);
}
