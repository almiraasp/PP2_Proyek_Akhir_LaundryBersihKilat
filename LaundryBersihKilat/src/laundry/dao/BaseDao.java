/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

/**
 *
 * @author MyBook Hype AMD
 */

/**
 * Kontrak dasar DAO. Semua method menerima Connection dari pemanggil (service),
 * DAO tidak pernah membuka/menutup/commit koneksi.
 */
public interface BaseDao<T, ID> {
    ID insert(Connection c, T entity) throws SQLException;
    Optional<T> findById(Connection c, ID id) throws SQLException;
    List<T> findAll(Connection c) throws SQLException;
}
