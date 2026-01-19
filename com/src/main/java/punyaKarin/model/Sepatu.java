package punyaKarin.model;

public class Sepatu {
    private String merk;
    private int harga;
    private int jumlah;

    public Sepatu(String merk, int harga, int jumlah) {
        this.merk = merk;
        this.harga = harga;
        this.jumlah = jumlah;
    }

    // Encapsulation: Getter untuk keamanan data
    public String getMerk() { return merk; }
    public int getHarga() { return harga; }
    public int getJumlah() { return jumlah; }
    public int getTotalHarga() { return harga * jumlah; }
}
