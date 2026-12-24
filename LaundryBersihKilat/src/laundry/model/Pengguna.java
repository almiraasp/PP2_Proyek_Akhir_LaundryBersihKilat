package laundry.model;

public class Pengguna {
    private final long idPengguna;
    private final String username;
    private final String namaPengguna;
    private final String role; // "ADMIN" atau "PETUGAS"

    public Pengguna(long idPengguna, String username, String namaPengguna, String role) {
        this.idPengguna = idPengguna;
        this.username = username;
        this.namaPengguna = namaPengguna;
        this.role = role;
    }

    public long getIdPengguna() { return idPengguna; }
    public String getUsername() { return username; }
    public String getNamaPengguna() { return namaPengguna; }
    public String getRole() { return role; }

    public boolean isAdmin() {
        return "ADMIN".equalsIgnoreCase(role);
    }
}