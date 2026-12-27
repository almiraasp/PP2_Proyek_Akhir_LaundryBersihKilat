/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.service.impl;

import laundry.dao.RiwayatStatusDao;
import laundry.model.RiwayatStatus;
import laundry.service.RiwayatStatusService;
import laundry.util.Db;
import laundry.util.Session;
import java.util.List;

/**
 *
 * @author MyBook Hype AMD
 */

public class RiwayatStatusServiceImpl implements RiwayatStatusService {
    private final RiwayatStatusDao dao;

    public RiwayatStatusServiceImpl(RiwayatStatusDao dao) { this.dao = dao; }

    @Override
    public List<RiwayatStatus> lacak(int idTransaksi) {
        Session.wajibLogin();
        return Db.execute(c -> dao.findByTransaksi(c, idTransaksi));
    }
}
