package example;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.layout.VBox;
import java.sql.*;
import java.util.Optional;

public class MainController {
    // Sesuaikan URL, User, dan Password database kamu
    private final String URL = "jdbc:postgresql://localhost:5432/tabungin";
    private final String USER = "postgres";
    private final String PASS = "Hellofuture";

    @FXML private TextField tfNama, tfOrtu;
    @FXML private PasswordField tfPIN;
    @FXML private RadioButton rbBiasa, rbAnak;
    @FXML private Label lblOrtu;
    @FXML private VBox panelLogin, panelMenu;
    @FXML private TextArea areaOutput;

    private methodTabungan tabungan;

    @FXML
    public void initialize() {
        tfOrtu.visibleProperty().bind(rbAnak.selectedProperty());
        lblOrtu.visibleProperty().bind(rbAnak.selectedProperty());
        areaOutput.setText("Siap digunakan. Silakan Login atau Daftar.");
    }

    @FXML
    private void handleRegister() {
        String nama = tfNama.getText();
        String pinStr = tfPIN.getText();

        if (nama.isEmpty() || pinStr.isEmpty()) {
            areaOutput.setText("Nama dan PIN tidak boleh kosong!");
            return;
        }

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "INSERT INTO nasabah (nama, pin, saldo) VALUES (?, ?, ?)";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nama);
            pstmt.setInt(2, Integer.parseInt(pinStr));
            pstmt.setDouble(3, 0.0); 

            pstmt.executeUpdate();
            areaOutput.setText("Pendaftaran Berhasil! Silakan Login.");
        } catch (SQLException e) {
            areaOutput.setText("Gagal Daftar: " + (e.getSQLState().equals("23505") ? "Nama sudah ada!" : e.getMessage()));
        } catch (NumberFormatException e) {
            areaOutput.setText("PIN harus angka!");
        }
    }

    @FXML
    private void handleLogin() {
        String nama = tfNama.getText();
        String pin = tfPIN.getText();

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS)) {
            String sql = "SELECT * FROM nasabah WHERE nama = ? AND pin = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setString(1, nama);
            pstmt.setInt(2, Integer.parseInt(pin));
            ResultSet rs = pstmt.executeQuery();

            if (rs.next()) {
                double saldoDB = rs.getDouble("saldo");
                if (rbBiasa.isSelected()) {
                    tabungan = new methodTabungan(nama, Integer.parseInt(pin), saldoDB);
                } else {
                    tabungan = new TabunganAnak(nama, Integer.parseInt(pin), saldoDB, tfOrtu.getText(), 200000);
                }

                panelLogin.setVisible(false);
                panelLogin.setManaged(false);
                panelMenu.setVisible(true);
                panelMenu.setManaged(true);
                areaOutput.setText("Login Berhasil! Selamat Datang " + nama);
            } else {
                areaOutput.setText("Akun tidak ditemukan!");
            }
        } catch (Exception e) {
            areaOutput.setText("Error: " + e.getMessage());
        }
    }

    @FXML
    private void handleSetor() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Masukkan jumlah setor (Min 50rb):");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(amount -> {
            try {
                double jml = Double.parseDouble(amount);
                tabungan.setor(jml);
                updateDatabase(tabungan.getSaldo());
                areaOutput.appendText("\nSetor berhasil: Rp" + jml);
            } catch (Exception e) { areaOutput.appendText("\nError: " + e.getMessage()); }
        });
    }

    @FXML
    private void handleTarik() {
        TextInputDialog dialog = new TextInputDialog();
        dialog.setHeaderText("Masukkan jumlah tarik:");
        Optional<String> result = dialog.showAndWait();
        result.ifPresent(amount -> {
            try {
                double jml = Double.parseDouble(amount);
                tabungan.tarik(jml);
                updateDatabase(tabungan.getSaldo());
                areaOutput.appendText("\nTarik berhasil: Rp" + jml);
            } catch (Exception e) { areaOutput.appendText("\nError: " + e.getMessage()); }
        });
    }

    @FXML
    private void handleSaldo() {
        if (tabungan != null) areaOutput.setText("Saldo Anda: Rp" + tabungan.getSaldo());
    }

    @FXML
    private void handleRiwayat() {
        if (tabungan != null) {
            areaOutput.setText("--- Riwayat ---");
            for (String r : tabungan.getRiwayatTransaksi()) areaOutput.appendText("\n" + r);
        }
    }

    private void updateDatabase(double saldoBaru) {
        String sql = "UPDATE nasabah SET saldo = ? WHERE nama = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setDouble(1, saldoBaru);
            pstmt.setString(2, tabungan.getNama());
            pstmt.executeUpdate();
        } catch (SQLException e) { System.out.println("Update gagal"); }
    }

    @FXML
    private void handleLogout() {
        panelLogin.setVisible(true); panelLogin.setManaged(true);
        panelMenu.setVisible(false); panelMenu.setManaged(false);
        tabungan = null; areaOutput.setText("Berhasil Logout.");
    }
}