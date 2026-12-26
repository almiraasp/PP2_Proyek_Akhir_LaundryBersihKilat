/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.view.component;

import javax.swing.table.DefaultTableModel;

/**
 *
 * @author macbook
 */

public class ReadOnlyTableModel extends DefaultTableModel {

    public ReadOnlyTableModel(String... kolom) {
        super(kolom, 0);
    }

    @Override
    public boolean isCellEditable(int row, int column) {
        return false;
    }
}