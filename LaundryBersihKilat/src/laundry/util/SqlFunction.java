/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.util;

import java.sql.Connection;
import java.sql.SQLException;

/**
 *
 * @author MyBook Hype AMD
 */

@FunctionalInterface
public interface SqlFunction<T> {
    T apply(Connection c) throws SQLException;
}

