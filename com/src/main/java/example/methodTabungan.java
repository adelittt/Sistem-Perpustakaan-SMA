package example;

import java.util.ArrayList;

public class methodTabungan {
    protected double saldo;
    protected String nama;
    protected int pin;
    protected ArrayList<String> riwayatTransaksi;

    public methodTabungan(String nama, int pin, double saldo) {
        this.nama = nama;
        this.pin = pin;
        this.saldo = saldo;
        this.riwayatTransaksi = new ArrayList<>();
    }

    public methodTabungan() {
        this.nama = "";
        this.pin = 0;
        this.saldo = 0;
        this.riwayatTransaksi = new ArrayList<>();
    }

    public ArrayList<String> getRiwayatTransaksi(){
        return riwayatTransaksi;
    }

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

    public int getPin() {
        return pin;
    }

    public void setPin(int pin) {
        this.pin = pin;
    }

    public void tampilkanData() {
        System.out.println("----- DATA NASABAH -----");
        System.out.println("Nama: " + nama);
        System.out.println("Saldo anda saat ini: Rp." + saldo);
        System.out.println("======================================");
    }

    public void setor(double jumlah) {
        if (jumlah < 50000) {
            throw new IllegalArgumentException("Minimal jumlah setor Rp.50.000");
        }
        saldo += jumlah;
        riwayatTransaksi.add("Setor: Rp." + jumlah);
        System.out.println("----- Setoran berhasil! -----");
        System.out.println("Anda menyetor: Rp." + jumlah);
    }

    public void tarik(double jumlah) {
        if (jumlah <= 0) {
            throw new IllegalArgumentException("Jumlah penarikan harus lebih dari 0 rupiah!");
        }
        if (jumlah > saldo) {
            throw new IllegalArgumentException("Saldo tidak mencukupi.");
        }
        saldo -= jumlah;
        riwayatTransaksi.add("Tarik: Rp." + jumlah);
        System.out.println("----- Penarikan berhasil! -----");
        System.out.println("Anda menarik: Rp." + jumlah);
    }

    public void tampilkanRiwayat() {
        System.out.println("\n=========== RIWAYAT TRANSAKSI ===========");
        if (riwayatTransaksi.isEmpty()) {
            System.out.println("Belum ada transaksi");
        } else {
            for (String r : riwayatTransaksi) {
                System.out.println(r);
            }
        }
        System.out.println("=========================================");
    }
}

class TabunganAnak extends methodTabungan {
    private String namaOrangTua;
    private double limitTarik;

    public TabunganAnak(String nama, int pin, double saldoAwal, String namaOrangTua, double limitTarik) {
        this.nama = nama;
        this.pin = pin;
        this.saldo = saldoAwal;
        this.namaOrangTua = namaOrangTua;
        this.limitTarik = limitTarik;
    }

    @Override
    public void tarik(double jumlah) {
        if (jumlah > limitTarik) {
            throw new IllegalArgumentException("GAGAL! Penarikan melebihi batas harian Rp." + limitTarik);
        } else if (jumlah > saldo) {
            throw new IllegalArgumentException("GAGAL! Saldo anda tidak mencukupi");
        } else {
            saldo -= jumlah;
            riwayatTransaksi.add("Anda menarik: Rp."+jumlah +("Limit sisa: Rp."+(limitTarik-jumlah)+")"));
        }
    }

    @Override
    public void tampilkanData() {
        System.out.println("----- DATA NASABAH (TABUNGAN ANAK) -----");
        System.out.println("Nama: " + getNama());
        System.out.println("Nama Orang Tua: " + namaOrangTua);
        System.out.println("Saldo anda saat ini: Rp." + getSaldo());
        System.out.println("===========================================");
    }
}