package laundry.service.impl;

import laundry.dao.PenggunaDao;
import laundry.model.Pengguna;
import laundry.model.Peran;
import laundry.service.AuthService;
import laundry.util.Db;
import laundry.util.PasswordUtil;
import laundry.util.Session;
import laundry.util.Validator;
import laundry.util.exception.BusinessRuleException;

public class AuthServiceImpl implements AuthService {
    private static final String GAGAL = "Username atau kata sandi salah";
    private final PenggunaDao penggunaDao;

    public AuthServiceImpl(PenggunaDao penggunaDao) { this.penggunaDao = penggunaDao; }

    @Override
    public Pengguna login(String username, String password) {
        String u = Validator.wajib("Username", username);
        String p = Validator.passwordWajib(password);
        Pengguna user = Db.execute(c -> penggunaDao.findByUsername(c, u)).orElse(null);
        if (user == null || !user.isAktif() || !PasswordUtil.verify(p, user.getPasswordHash()))
            throw new BusinessRuleException(GAGAL);
        Session.set(user);
        return user;
    }

    @Override public void logout() { Session.clear(); }

    @Override public void requirePeran(Peran... diizinkan) { Session.requirePeran(diizinkan); }
}
