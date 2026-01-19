package punyaKarin.app;

import javafx.application.Application;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.stage.Stage;
import punyaKarin.model.Sepatu;
import punyaKarin.db.transaksiDAO;
import java.util.ArrayList;

public class SneakyrskuFX extends Application {
    private ArrayList<Sepatu> keranjang = new ArrayList<>();
    private int totalBelanja = 0;
    private int grandTotalGlobal = 0;
    private int diskonGlobal = 0;

    private int hitungDiskon(int total) {
        if (total >= 3000000) return total / 10;
        if (total >= 2000000) return total / 20;
        return 0;
    }

    private int dapatkanHarga(String merk) {
        if (merk == null) return 0;
        return switch (merk) {
            case "Nike" -> 1500000;
            case "Adidas" -> 1200000;
            case "Converse" -> 800000;
            case "Puma" -> 900000;
            default -> 0;
        };
    }

    @Override //buat ambil function dgn nilai berbeda
    public void start(Stage stage) {
        VBox root = new VBox(15);
        root.setPadding(new Insets(20));
        root.setAlignment(Pos.TOP_CENTER);
        root.setStyle("-fx-background-color: #f4f4f4;");

        Label title = new Label("👟 SNEAKYRSKU POS SYSTEM");
        title.setStyle("-fx-font-size:24px; -fx-font-weight:bold;");

        // --- SECTION 1: PILIH PRODUK ---
        ComboBox<String> cbMerk = new ComboBox<>();
        cbMerk.getItems().addAll("Nike", "Adidas", "Converse", "Puma");
        cbMerk.setPromptText("Pilih Merk");

        Label lblHargaOtomatis = new Label("Harga Satuan: Rp 0");
        lblHargaOtomatis.setStyle("-fx-font-weight: bold; -fx-text-fill: #2563eb;");

        cbMerk.setOnAction(e -> {
            int harga = dapatkanHarga(cbMerk.getValue());
            lblHargaOtomatis.setText("Harga Satuan: Rp " + String.format("%,d", harga));
        });

        TextField tfQty = new TextField();
        tfQty.setPromptText("Jumlah Beli");

        Button btnAdd = new Button("Tambah ke Keranjang");
        btnAdd.setMaxWidth(Double.MAX_VALUE);
        btnAdd.setStyle("-fx-background-color: #2563eb; -fx-text-fill: white;");

        VBox boxInput = new VBox(10, new Label("1. Pilih Produk"), cbMerk, lblHargaOtomatis, tfQty, btnAdd);
        boxInput.setPadding(new Insets(15));
        boxInput.setStyle("-fx-background-color: white; -fx-border-color: #ccc; -fx-border-radius: 5;");

        // --- SECTION 2: PEMBAYARAN ---
        Label lblTotal = new Label("Subtotal: Rp 0");
        Label lblDiskon = new Label("Diskon: Rp 0");
        Label lblGrandTotal = new Label("TOTAL AKHIR: Rp 0");
        lblGrandTotal.setStyle("-fx-font-size: 16px; -fx-font-weight: bold; -fx-text-fill: #16a34a;");

        ComboBox<String> cbMetode = new ComboBox<>();
        cbMetode.getItems().addAll("Cash", "Debit");
        cbMetode.setPromptText("Metode Pembayaran");

        TextField tfUangBayar = new TextField(); 
        tfUangBayar.setPromptText("Input Uang Cash / No. Kartu");
        
        Label lblKembalian = new Label("Kembalian: Rp 0");
        lblKembalian.setStyle("-fx-font-weight: bold; -fx-text-fill: #e11d48;");

        PasswordField pfPin = new PasswordField();
        pfPin.setPromptText("PIN (Khusus Debit)");
        pfPin.setDisable(true);

        // OTOMATIS HITUNG KEMBALIAN SAAT MENGETIK
        tfUangBayar.textProperty().addListener((observable, oldValue, newValue) -> {
            if ("Cash".equals(cbMetode.getValue()) && !newValue.isEmpty()) {
                try {
                    int uang = Integer.parseInt(newValue.replace(".", ""));
                    int kembalian = uang - grandTotalGlobal;
                    if (kembalian >= 0) {
                        lblKembalian.setText("Kembalian: Rp " + String.format("%,d", kembalian));
                    } else {
                        lblKembalian.setText("Uang Kurang: Rp " + String.format("%,d", Math.abs(kembalian)));
                    }
                } catch (Exception ex) { }
            }
        });

        cbMetode.setOnAction(e -> {
            boolean isDebit = "Debit".equals(cbMetode.getValue());
            pfPin.setDisable(!isDebit);
            lblKembalian.setVisible(!isDebit);
        });

        Button btnBayar = new Button("Proses Bayar");
        btnBayar.setMaxWidth(Double.MAX_VALUE);
        btnBayar.setStyle("-fx-background-color: #16a34a; -fx-text-fill: white;");

        VBox boxPay = new VBox(10, new Label("2. Pembayaran"), lblTotal, lblDiskon, lblGrandTotal, cbMetode, tfUangBayar, lblKembalian, pfPin, btnBayar);
        boxPay.setPadding(new Insets(15));
        boxPay.setStyle("-fx-background-color: white; -fx-border-color: #ccc; -fx-border-radius: 5;");

        TextArea areaStruk = new TextArea();
        areaStruk.setEditable(false);
        areaStruk.setPrefHeight(250);
        areaStruk.setStyle("-fx-font-family: 'Courier New';");

        // --- LOGIKA TOMBOL TAMBAH ---
        btnAdd.setOnAction(e -> {
            try {
                if (cbMerk.getValue() == null || tfQty.getText().isEmpty()) return;
                int qty = Integer.parseInt(tfQty.getText());
                Sepatu baru = new Sepatu(cbMerk.getValue(), dapatkanHarga(cbMerk.getValue()), qty);
                keranjang.add(baru);
                
                totalBelanja += baru.getTotalHarga();
                diskonGlobal = hitungDiskon(totalBelanja);
                grandTotalGlobal = totalBelanja - diskonGlobal;

                lblTotal.setText("Subtotal: Rp " + String.format("%,d", totalBelanja));
                lblDiskon.setText("Diskon: Rp " + String.format("%,d", diskonGlobal));
                lblGrandTotal.setText("TOTAL AKHIR: Rp " + String.format("%,d", grandTotalGlobal));

                areaStruk.appendText(String.format("✔ %-10s x%d = Rp %,d\n", baru.getMerk(), qty, baru.getTotalHarga()));
                tfQty.clear();
            } catch (Exception ex) { showError("Input jumlah tidak valid!"); }
        });

        // --- LOGIKA TOMBOL BAYAR ---
        btnBayar.setOnAction(e -> {
            try {
                if (keranjang.isEmpty()) { showError("Keranjang kosong!"); return; }
                String metode = cbMetode.getValue();
                if (metode == null) { showError("Pilih Metode Bayar!"); return; }

                int kembalianFinal = 0;
                if ("Cash".equals(metode)) {
                    int uangMasuk = Integer.parseInt(tfUangBayar.getText().replace(".", ""));
                    if (uangMasuk < grandTotalGlobal) { showError("Uang tidak cukup!"); return; }
                    kembalianFinal = uangMasuk - grandTotalGlobal;
                }

                // Simpan ke Database
                transaksiDAO.simpanTransaksi(keranjang, grandTotalGlobal, diskonGlobal, metode);
                
                // CETAK STRUK FINAL
                areaStruk.clear();
                areaStruk.appendText("========= SNEAKYRSKU STORE =========\n");
                for (Sepatu s : keranjang) {
                    areaStruk.appendText(String.format("%-15s x%d  Rp %,d\n", s.getMerk(), s.getJumlah(), s.getTotalHarga()));
                }
                areaStruk.appendText("------------------------------------\n");
                areaStruk.appendText(String.format("Subtotal    : Rp %,d\n", totalBelanja));
                areaStruk.appendText(String.format("Diskon      : Rp %,d\n", diskonGlobal));
                areaStruk.appendText(String.format("GRAND TOTAL : Rp %,d\n", grandTotalGlobal));
                areaStruk.appendText(String.format("Metode      : %s\n", metode));
                if ("Cash".equals(metode)) {
                    areaStruk.appendText(String.format("Bayar       : Rp %,d\n", Integer.parseInt(tfUangBayar.getText())));
                    areaStruk.appendText(String.format("Kembalian   : Rp %,d\n", kembalianFinal));
                }
                areaStruk.appendText("====================================\n");
                areaStruk.appendText("      TERIMA KASIH TELAH BELANJA    ");

                showInfo("Transaksi Berhasil!");

                // Reset Data
                keranjang.clear();
                totalBelanja = 0; diskonGlobal = 0; grandTotalGlobal = 0;
                lblTotal.setText("Subtotal: Rp 0"); lblDiskon.setText("Diskon: Rp 0"); lblGrandTotal.setText("TOTAL AKHIR: Rp 0"); lblKembalian.setText("Kembalian: Rp 0");
                tfUangBayar.clear(); pfPin.clear();
            } catch (Exception ex) { showError("Gagal: " + ex.getMessage()); }
        });

        HBox center = new HBox(20, boxInput, boxPay);
        center.setAlignment(Pos.CENTER);
        root.getChildren().addAll(title, center, new Label("Rincian Transaksi:"), areaStruk);
        stage.setScene(new Scene(root, 850, 750));
        stage.show();
    }

    private void showError(String msg) { Alert a = new Alert(Alert.AlertType.ERROR); a.setContentText(msg); a.show(); }
    private void showInfo(String msg) { Alert a = new Alert(Alert.AlertType.INFORMATION); a.setContentText(msg); a.show(); }

    public static void main(String[] args) { launch(args); }
}