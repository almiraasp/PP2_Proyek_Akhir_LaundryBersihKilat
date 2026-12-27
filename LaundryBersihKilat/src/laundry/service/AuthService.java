package laundry.service;

import laundry.model.Pengguna;
import laundry.model.Peran;

public interface AuthService {
    Pengguna login(String username, String password);
    void logout();
    void requirePeran(Peran... diizinkan);
}
