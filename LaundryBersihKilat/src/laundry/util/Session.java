package laundry.util;

import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.util.exception.BusinessRuleException;

public final class Session {
    private static volatile Pengguna current;

    private Session() {}

    public static void set(Pengguna p) { current = p; }
    public static void clear() { current = null; }
    public static Pengguna get() { return current; }

    public static Pengguna wajibLogin() {
        Pengguna p = current;
        if (p == null) throw new BusinessRuleException("Anda belum login.");
        return p;
    }

    public static void requirePeran(Peran... diizinkan) {
        Pengguna p = wajibLogin();
        for (Peran r : diizinkan) if (p.getPeran() == r) return;
        throw new BusinessRuleException("Anda tidak memiliki akses untuk fitur ini.");
    }
}
