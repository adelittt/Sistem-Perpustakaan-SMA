package example;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.sql.*;
import java.util.Optional;
import java.text.NumberFormat;
import java.util.Locale;

public class MainController {
    private final String URL = "jdbc:postgresql://localhost:5432/tabungin";
    private final String USER = "postgres";
    private final String PASS = "Hellofuture";

    @FXML private TextField tfNama, tfOrtu, tfNoTelp;
    @FXML private PasswordField tfPIN;
    @FXML private RadioButton rbBiasa, rbAnak;
    @FXML private VBox panelLogin, panelMenu;

    private methodTabungan tabungan;

    @FXML
    public void initialize() {
        tfOrtu.visibleProperty().bind(rbAnak.selectedProperty());
        tfOrtu.managedProperty().bind(rbAnak.selectedProperty());
    }

    private String formatRupiah(double nominal) {
        Locale localeID = new Locale("in", "ID");
        return NumberFormat.getCurrencyInstance(localeID).format(nominal);
    }

    private void showAlert(String title, String message, Alert.AlertType type) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML
    private void handleRegister() {
        String tipe = rbAnak.isSelected() ? "Anak" : "Biasa";
        String ortu = rbAnak.isSelected() ? tfOrtu.getText() : "";

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "INSERT INTO nasabah (nama, pin, saldo, nama_ortu, tipe_tabungan, no_tlp) VALUES (?, ?, ?, ?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, tfNama.getText());
            pstmt.setInt(2, Integer.parseInt(tfPIN.getText()));
            pstmt.setDouble(3, 0.0);
            pstmt.setString(4, ortu);
            pstmt.setString(5, tipe);
            pstmt.setString(6, tfNoTelp.getText());

            pstmt.executeUpdate();
            showAlert("Sukses", "Registrasi Berhasil! Silahkan Login.", Alert.AlertType.INFORMATION);
        } catch (Exception e) {
            showAlert("Gagal", "Error: " + e.getMessage(), Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleLogin() {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT * FROM nasabah WHERE nama = ? AND pin = ? AND no_tlp = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, tfNama.getText());
            pstmt.setInt(2, Integer.parseInt(tfPIN.getText()));
            pstmt.setString(3, tfNoTelp.getText());
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double saldoDB = rs.getDouble("saldo");
                String tipeDB = rs.getString("tipe_tabungan");
                String ortuDB = rs.getString("nama_ortu");
                String telpDB = rs.getString("no_tlp");

                if ("Anak".equalsIgnoreCase(tipeDB)) {
                    tabungan = new TabunganAnak(rs.getString("nama"), rs.getInt("pin"), saldoDB, telpDB, ortuDB, 300000);
                } else {
                    tabungan = new methodTabungan(rs.getString("nama"), rs.getInt("pin"), saldoDB, telpDB);
                }

                panelLogin.setVisible(false);
                panelLogin.setManaged(false);
                panelMenu.setVisible(true);
                panelMenu.setManaged(true);
            } else {
                showAlert("Login Gagal", "AKUN TIDAK DITEMUKAN! Silahkan Daftar terlebih dahulu.", Alert.AlertType.ERROR);
            }
        } catch (Exception e) {
            showAlert("Error", "Format PIN harus angka!", Alert.AlertType.ERROR);
        }
    }

    @FXML
    private void handleLupaPIN() {
        TextInputDialog dNama = new TextInputDialog();
        dNama.setTitle("Lupa PIN");
        dNama.setHeaderText("Verifikasi Identitas Nasabah");
        dNama.setContentText("Masukkan Nama Nasabah:");
        
        dNama.showAndWait().ifPresent(namaInput -> {
            try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
                String sql = "SELECT pin, no_tlp, nama_ortu, tipe_tabungan FROM nasabah WHERE nama = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, namaInput);
                ResultSet rs = pstmt.executeQuery();

                if (rs.next()) {
                    int pinLama = rs.getInt("pin");
                    String noTlpDB = rs.getString("no_tlp");
                    String namaOrtuDB = rs.getString("nama_ortu");
                    String tipeDB = rs.getString("tipe_tabungan");

                    boolean terverifikasi = false;

                    if ("Anak".equalsIgnoreCase(tipeDB)) {
                        TextInputDialog dWali = new TextInputDialog();
                        dWali.setTitle("Verifikasi Wali");
                        dWali.setContentText("Masukkan Nama Wali:");
                        Optional<String> resWali = dWali.showAndWait();

                        TextInputDialog dTelp = new TextInputDialog();
                        dTelp.setTitle("Verifikasi No Tlp");
                        dTelp.setContentText("Masukkan Nomor Telepon Wali:");
                        Optional<String> resTelp = dTelp.showAndWait();

                        if (resWali.isPresent() && resTelp.isPresent() &&
                            resWali.get().equalsIgnoreCase(namaOrtuDB) && resTelp.get().equals(noTlpDB)) {
                            terverifikasi = true;
                        }
                    } else {
                        TextInputDialog dTelp = new TextInputDialog();
                        dTelp.setTitle("Verifikasi No Tlp");
                        dTelp.setContentText("Masukkan Nomor Telepon:");
                        Optional<String> resTelp = dTelp.showAndWait();

                        if (resTelp.isPresent() && resTelp.get().equals(noTlpDB)) {
                            terverifikasi = true;
                        }
                    }

                    if (terverifikasi) {
                        TextInputDialog dPIN = new TextInputDialog();
                        dPIN.setTitle("Reset PIN");
                        dPIN.setContentText("Masukkan PIN Baru:");
                        dPIN.showAndWait().ifPresent(pinBaruStr -> {
                            try {
                                int pinBaru = Integer.parseInt(pinBaruStr);
                                if (pinBaru == pinLama) {
                                    showAlert("Gagal", "PIN TIDAK BOLEH SAMA!", Alert.AlertType.WARNING);
                                } else {
                                    String upSql = "UPDATE nasabah SET pin = ? WHERE nama = ?";
                                    PreparedStatement pstmtUp = conn.prepareStatement(upSql);
                                    pstmtUp.setInt(1, pinBaru);
                                    pstmtUp.setString(2, namaInput);
                                    pstmtUp.executeUpdate();
                                    showAlert("Berhasil", "PIN berhasil diperbarui!", Alert.AlertType.INFORMATION);
                                }
                            } catch (Exception e) { showAlert("Gagal", "PIN harus angka!", Alert.AlertType.ERROR); }
                        });
                    } else {
                        showAlert("Gagal", "Data Verifikasi Salah!", Alert.AlertType.ERROR);
                    }
                } else {
                    showAlert("Gagal", "AKUN TIDAK DITEMUKAN!", Alert.AlertType.ERROR);
                }
            } catch (Exception e) { showAlert("Error", e.getMessage(), Alert.AlertType.ERROR); }
        });
    }

    @FXML
    private void handleSetor() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Setor Tunai");
        d.setHeaderText("Saldo: " + formatRupiah(tabungan.getSaldo()));
        d.showAndWait().ifPresent(amt -> {
            try {
                double nominal = Double.parseDouble(amt);
                tabungan.setor(nominal);
                
                int lastIdx = tabungan.getRiwayatTransaksi().size() - 1;
                tabungan.getRiwayatTransaksi().set(lastIdx, "Setor: " + formatRupiah(nominal));
                
                updateDatabase(tabungan.getSaldo());
                showAlert("Berhasil", "Setoran sukses!", Alert.AlertType.INFORMATION);
            } catch (Exception e) { showAlert("Gagal", e.getMessage(), Alert.AlertType.ERROR); }
        });
    }

    @FXML
    private void handleTarik() {
        TextInputDialog d = new TextInputDialog();
        d.setTitle("Tarik Tunai");
        d.setHeaderText("Saldo: " + formatRupiah(tabungan.getSaldo()));
        d.showAndWait().ifPresent(amt -> {
            try {
                double nominal = Double.parseDouble(amt);
                tabungan.tarik(nominal);
                
                int lastIdx = tabungan.getRiwayatTransaksi().size() - 1;
                tabungan.getRiwayatTransaksi().set(lastIdx, "Tarik: " + formatRupiah(nominal));
                
                updateDatabase(tabungan.getSaldo());
                showAlert("Berhasil", "Penarikan sukses!", Alert.AlertType.INFORMATION);
            } catch (Exception e) { showAlert("Gagal", e.getMessage(), Alert.AlertType.ERROR); }
        });
    }

    @FXML private void handleSaldo() {
        showAlert("Informasi Saldo", "Nama: " + tabungan.getNama() + "\nSaldo: " + formatRupiah(tabungan.getSaldo()), Alert.AlertType.INFORMATION);
    }

    @FXML private void handleRiwayat() {
        StringBuilder sb = new StringBuilder("--- RIWAYAT TRANSAKSI ---\n");
        for (String r : tabungan.getRiwayatTransaksi()) {
            sb.append(r).append("\n");
        }
        showAlert("Riwayat", sb.toString(), Alert.AlertType.INFORMATION);
    }

    private void updateDatabase(double saldoBaru) {
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "UPDATE nasabah SET saldo = ? WHERE nama = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setDouble(1, saldoBaru);
            pstmt.setString(2, tabungan.getNama());
            pstmt.executeUpdate();
        } catch (SQLException e) { System.out.println("Gagal Update DB"); }
    }

    @FXML
    private void handleLogout() {
        panelLogin.setVisible(true); panelLogin.setManaged(true);
        panelMenu.setVisible(false); panelMenu.setManaged(false);
        tabungan = null;
        tfNama.clear(); tfPIN.clear(); tfOrtu.clear(); tfNoTelp.clear();
    }
}