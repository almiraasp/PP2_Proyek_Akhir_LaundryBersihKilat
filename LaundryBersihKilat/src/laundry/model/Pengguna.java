package laundry.model;

public class Pengguna {
    private int id;
    private String username;
    private String passwordHash;
    private String namaLengkap;
    private Peran peran;
    private boolean aktif = true;

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }
    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }
    public String getNamaLengkap() { return namaLengkap; }
    public void setNamaLengkap(String namaLengkap) { this.namaLengkap = namaLengkap; }
    public Peran getPeran() { return peran; }
    public void setPeran(Peran peran) { this.peran = peran; }
    public boolean isAktif() { return aktif; }
    public void setAktif(boolean aktif) { this.aktif = aktif; }

    @Override public String toString() { return namaLengkap + " (" + username + ")"; }
}
