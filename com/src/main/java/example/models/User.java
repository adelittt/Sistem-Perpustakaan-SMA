package example.models;

public class User {
    private String nis, nama, password;
    private boolean isAdmin;

    public User(String nis, String nama, String password, boolean isAdmin) {
        this.nis = nis;
        this.nama = nama;
        this.password = password;
        this.isAdmin = isAdmin;
    }

    // Getter
    public String getNis() { return nis; }
    public String getNama() { return nama; }
    public boolean isAdmin() { return isAdmin; }
}