/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package laundry.model;

/**
 *
 * @author MyBook Hype AMD
 */


/** Alur status satu arah: DITERIMA -> DICUCI -> DISETRIKA -> SIAP -> DIAMBIL. */
public enum StatusCucian {
    DITERIMA, DICUCI, DISETRIKA, SIAP, DIAMBIL;

    /** Hanya langkah berikutnya yang diizinkan. */
    public boolean bolehKe(StatusCucian tujuan) {
        return tujuan != null && tujuan.ordinal() == this.ordinal() + 1;
    }

    /** Status berikutnya, atau null bila sudah terakhir. */
    public StatusCucian berikutnya() {
        return this == DIAMBIL ? null : values()[ordinal() + 1];
    }
}
