package example;

import java.util.ArrayList;

public class methodTabungan {
    // variable, tipe data, encaptulation (protected)
        protected double saldo;
        protected String nama;
        protected int pin;
        protected String noTelp;
        protected ArrayList<String> riwayatTransaksi;


    // constructor dengan parameter
    public methodTabungan(String nama, int pin, double saldo, String noTelp) {
        this.nama = nama;
        this.pin = pin;
        this.saldo = saldo;
        this.noTelp = noTelp;
        this.riwayatTransaksi = new ArrayList<>();
    }

    // constructor kosong
    public methodTabungan() {
        this.nama = "";
        this.pin = 0;
        this.saldo = 0;
        this.noTelp = "";
        this.riwayatTransaksi = new ArrayList<>();
    }

    public ArrayList<String> getRiwayatTransaksi(){
        return riwayatTransaksi;
    }

    // method getter & setter (encaptulation)
    public String getNama() {
        return nama;
    }

    public void setNama(String nama) {
        this.nama = nama;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public String getNoTelp(){
        return noTelp;
    }

    public void setNoTelp(String noTelp){
        this.noTelp = noTelp;
    }

    // method function
    public void setor(double jumlah) {
        if (jumlah < 50000) { // control statement
            throw new IllegalArgumentException("Minimal jumlah setor Rp.50.000"); // exception handling
        }
        saldo += jumlah; // expression perhitungan
        riwayatTransaksi.add("Setor: Rp." + jumlah);
    }

    public void tarik(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penarikan harus lebih dari 0!");
        } // control statement if-else
        if (jumlah < 50000) {
            throw new IllegalArgumentException("Minimal penarikan adalah Rp50.000!");
        }
        if (jumlah > saldo) {
            throw new IllegalArgumentException("Saldo tidak mencukupi.");
        }
        saldo -= jumlah; // expression perhitungan
        riwayatTransaksi.add("Tarik: Rp." + jumlah);
    }

    public void tampilkanRiwayat() {
        if (riwayatTransaksi.isEmpty()) {
            System.out.println("Belum ada transaksi");
        } else { // control statement if-else dan looping
            for (String r : riwayatTransaksi) { 
                System.out.println(r);
            }
        }
    }
}

// inheritance
class TabunganAnak extends methodTabungan {
    private String namaOrangTua;
    private double limitTarik;

    public TabunganAnak(String nama, int pin, double saldoAwal, String noTelp, String namaOrangTua, double limitTarik) {
        super(nama, pin, saldoAwal, noTelp);
        this.namaOrangTua = namaOrangTua;
        this.limitTarik = limitTarik;
    }

    public String getNamaOrangTua(){
        return namaOrangTua;
    }

    // polymorphism (method override)
    @Override
    public void tarik(double jumlah) {
        if (jumlah > limitTarik) {
            throw new IllegalArgumentException("GAGAL! Melebihi limit: Rp." + limitTarik);
        } else if (jumlah > saldo) {
            throw new IllegalArgumentException("GAGAL! Saldo tidak mencukupi");
        } else {
            saldo -= jumlah; 
            riwayatTransaksi.add("Tarik Anak: Rp." + jumlah);
        }
    }
}