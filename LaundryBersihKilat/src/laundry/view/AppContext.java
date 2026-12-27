/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view;

import laundry.dao.impl.DetailTransaksiDaoImpl;
import laundry.dao.impl.LayananDaoImpl;
import laundry.dao.impl.PelangganDaoImpl;
import laundry.dao.impl.PembayaranDaoImpl;
import laundry.dao.impl.PengambilanDaoImpl;
import laundry.dao.impl.PenggunaDaoImpl;
import laundry.dao.impl.RiwayatStatusDaoImpl;
import laundry.dao.impl.TransaksiDaoImpl;
import laundry.service.AuthService;
import laundry.service.LaporanService;
import laundry.service.LayananService;
import laundry.service.PelangganService;
import laundry.service.PembayaranService;
import laundry.service.PengambilanService;
import laundry.service.PenggunaService;
import laundry.service.RiwayatStatusService;
import laundry.service.TransaksiService;
import laundry.service.impl.AuthServiceImpl;
import laundry.service.impl.LaporanServiceImpl;
import laundry.service.impl.LayananServiceImpl;
import laundry.service.impl.PelangganServiceImpl;
import laundry.service.impl.PembayaranServiceImpl;
import laundry.service.impl.PengambilanServiceImpl;
import laundry.service.impl.PenggunaServiceImpl;
import laundry.service.impl.RiwayatStatusServiceImpl;
import laundry.service.impl.TransaksiServiceImpl;

/**
 *
 * @author MyBook Hype AMD
 */

/** Composition root: merakit DAO dan service (constructor injection tanpa framework). */
public final class AppContext {
    public final AuthService auth;
    public final PenggunaService pengguna;
    public final PelangganService pelanggan;
    public final LayananService layanan;
    public final TransaksiService transaksi;
    public final PembayaranService pembayaran;
    public final PengambilanService pengambilan;
    public final RiwayatStatusService riwayat;
    public final LaporanService laporan;

    public AppContext() {
        PenggunaDaoImpl penggunaDao = new PenggunaDaoImpl();
        PelangganDaoImpl pelangganDao = new PelangganDaoImpl();
        LayananDaoImpl layananDao = new LayananDaoImpl();
        TransaksiDaoImpl transaksiDao = new TransaksiDaoImpl();
        DetailTransaksiDaoImpl detailDao = new DetailTransaksiDaoImpl();
        PembayaranDaoImpl pembayaranDao = new PembayaranDaoImpl();
        RiwayatStatusDaoImpl riwayatDao = new RiwayatStatusDaoImpl();
        PengambilanDaoImpl pengambilanDao = new PengambilanDaoImpl();

        auth = new AuthServiceImpl(penggunaDao);
        pengguna = new PenggunaServiceImpl(penggunaDao);
        pelanggan = new PelangganServiceImpl(pelangganDao);
        layanan = new LayananServiceImpl(layananDao);
        pembayaran = new PembayaranServiceImpl(pembayaranDao, transaksiDao);
        transaksi = new TransaksiServiceImpl(transaksiDao, detailDao, riwayatDao, pelangganDao, layananDao,
                pembayaranDao, pembayaran);
        pengambilan = new PengambilanServiceImpl(transaksiDao, pengambilanDao, riwayatDao, pembayaran);
        riwayat = new RiwayatStatusServiceImpl(riwayatDao);
        laporan = new LaporanServiceImpl(pembayaranDao, transaksiDao);
    }
}
