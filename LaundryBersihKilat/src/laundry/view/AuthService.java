package laundry.view;

import laundry.model.Pengguna;

@FunctionalInterface
public interface AuthService {
    Pengguna authenticate(String username, String password) throws Exception;
}