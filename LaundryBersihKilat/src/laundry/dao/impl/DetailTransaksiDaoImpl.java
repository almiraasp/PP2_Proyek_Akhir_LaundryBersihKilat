/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao.impl;

import static laundry.dao.impl.JdbcSupport.*;

import laundry.dao.DetailTransaksiDao;
import laundry.model.DetailTransaksi;
import laundry.model.JenisLayanan;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

public class DetailTransaksiDaoImpl implements DetailTransaksiDao {
    private static final String SELECT =
            "SELECT d.id_detail, d.id_transaksi, d.id_layanan, l.kode, l.nama, l.jenis, d.berat_kg, d.jumlah, "
            + "d.tarif_saat_transaksi, d.faktor_saat_transaksi, d.subtotal "
            + "FROM detail_transaksi d JOIN layanan l ON l.id_layanan = d.id_layanan ";

    private static DetailTransaksi map(ResultSet rs) throws SQLException {
        DetailTransaksi d = new DetailTransaksi();
        d.setId(rs.getInt("id_detail"));
        d.setIdTransaksi(rs.getInt("id_transaksi"));
        d.setIdLayanan(rs.getInt("id_layanan"));
        d.setKodeLayanan(rs.getString("kode"));
        d.setNamaLayanan(rs.getString("nama"));
        d.setJenis(JenisLayanan.valueOf(rs.getString("jenis")));
        d.setBeratKg(rs.getBigDecimal("berat_kg"));
        int j = rs.getInt("jumlah");
        d.setJumlah(rs.wasNull() ? null : j);
        d.setTarif(rs.getBigDecimal("tarif_saat_transaksi"));
        d.setFaktor(rs.getBigDecimal("faktor_saat_transaksi"));
        d.setSubtotal(rs.getBigDecimal("subtotal"));
        return d;
    }

    private static void isi(PreparedStatement ps, DetailTransaksi d) throws SQLException {
        ps.setInt(1, d.getIdTransaksi());
        ps.setInt(2, d.getIdLayanan());
        if (d.getBeratKg() == null) ps.setNull(3, Types.DECIMAL); else ps.setBigDecimal(3, d.getBeratKg());
        if (d.getJumlah() == null) ps.setNull(4, Types.INTEGER); else ps.setInt(4, d.getJumlah());
        ps.setBigDecimal(5, d.getTarif());
        ps.setBigDecimal(6, d.getFaktor());
        ps.setBigDecimal(7, d.getSubtotal());
    }

    private static final String INSERT = "INSERT INTO detail_transaksi (id_transaksi, id_layanan, berat_kg, jumlah, "
            + "tarif_saat_transaksi, faktor_saat_transaksi, subtotal) VALUES (?,?,?,?,?,?,?)";

    @Override
    public Integer insert(Connection c, DetailTransaksi d) throws SQLException {
        try (PreparedStatement ps = prepInsert(c, INSERT)) {
            isi(ps, d);
            return insertDapatId(ps);
        }
    }

    @Override
    public void insertBatch(Connection c, List<DetailTransaksi> details) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(INSERT)) {
            for (DetailTransaksi d : details) { isi(ps, d); ps.addBatch(); }
            ps.executeBatch();
        }
    }

    @Override
    public Optional<DetailTransaksi> findById(Connection c, Integer id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE d.id_detail=?")) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) { return rs.next() ? Optional.of(map(rs)) : Optional.empty(); }
        }
    }

    @Override
    public List<DetailTransaksi> findAll(Connection c) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "ORDER BY d.id_detail");
             ResultSet rs = ps.executeQuery()) {
            return kumpulkan(rs, DetailTransaksiDaoImpl::map);
        }
    }

    @Override
    public List<DetailTransaksi> findByTransaksi(Connection c, int idTransaksi) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SELECT + "WHERE d.id_transaksi=? ORDER BY d.id_detail")) {
            ps.setInt(1, idTransaksi);
            try (ResultSet rs = ps.executeQuery()) { return kumpulkan(rs, DetailTransaksiDaoImpl::map); }
        }
    }
}
