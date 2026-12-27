package laundry.service;

import laundry.model.Pengguna;
import java.util.List;

public interface PenggunaService {
    int tambah(Pengguna p, String passwordPlain);
    void ubah(Pengguna p);
    void gantiPassword(int id, String passwordBaru);
    void setAktif(int id, boolean aktif);
    List<Pengguna> cari(String keyword);
}
