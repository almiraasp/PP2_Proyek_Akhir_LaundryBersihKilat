package laundry.service;

import laundry.model.Pelanggan;
import java.util.List;

public interface PelangganService {
    int tambah(Pelanggan p);
    void ubah(Pelanggan p);
    void hapus(int id);
    Pelanggan ambil(int id);
    List<Pelanggan> cari(String keyword);
}
