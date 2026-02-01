package example.controllers;

import javafx.scene.Node;
import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.scene.text.Text;
import javafx.scene.image.*;
import javafx.stage.FileChooser;
import javafx.geometry.Insets; 
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;

import java.io.File;
import java.sql.*;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.net.URL;

import example.utils.EncryptionUtil;

public class MainController {
    @FXML
    private VBox panelLogin, panelRegis, viewStok, viewPeminjaman, viewSaran;
    @FXML
    private ScrollPane panelUser;
    @FXML
    private HBox panelAdmin;
    @FXML
    private TextField tfLoginNIS, tfRegisNIS, tfRegisNama, tfJudul, tfStok, tfSearchBuku;
    @FXML
    private PasswordField pfLoginPass, pfRegisPass;
    @FXML
    private TextArea taDeskripsi, taSaran, taKritikBuku;
    @FXML
    private Label lblJudulSiswa, lblStokSiswa, lblNamaUser, lblStatusPeringatan;
    @FXML
    private Text txtDeskripsiSiswa;
    @FXML
    private ImageView ivSampulSiswa;
    @FXML
    private ListView<String> lvBukuUser;
    @FXML
    private ListView<SaranItem> lvDaftarSaranAdmin;
    @FXML
    private ComboBox<String> cbKategori;
    @FXML
    private TableView<Buku> tableBuku;
    @FXML
    private TableColumn<Buku, Integer> colBukuId, colBukuStok;
    @FXML
    private TableColumn<Buku, String> colBukuJudul;
    @FXML
    private TableView<Pinjam> tablePinjam;
    @FXML
    private TableColumn<Pinjam, String> colPinjamNIS, colPinjamNama, colPinjamBuku, colPinjamStatus;
    @FXML
    private TableColumn<Pinjam, LocalDate> colPinjamTanggal, colPinjamTenggat;
    @FXML
    private TableColumn<Pinjam, Void> colAksi;

    private final String DB_URL = "jdbc:postgresql://localhost:5432/perpus";
    private final String DB_USER = "postgres";
    private final String DB_PASS = "Hellofuture";
    private final int HARGA_DENDA_PER_HARI = 1000;

    private static String currentNIS = "";
    private static String currentNama = "";
    private String selectedImagePath = "";

    @FXML
    public void initialize() {
        if (cbKategori != null) {
            cbKategori.setItems(FXCollections.observableArrayList("Fiksi", "Pendidikan", "Sejarah"));
        }

        // Konfigurasi Tabel Buku
        colBukuId.setCellValueFactory(new PropertyValueFactory<>("id"));
        colBukuJudul.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colBukuStok.setCellValueFactory(new PropertyValueFactory<>("stok"));

        // Konfigurasi Tabel Pinjam
        colPinjamNIS.setCellValueFactory(new PropertyValueFactory<>("nis"));
        colPinjamNama.setCellValueFactory(new PropertyValueFactory<>("nama"));
        colPinjamBuku.setCellValueFactory(new PropertyValueFactory<>("judul"));
        colPinjamStatus.setCellValueFactory(new PropertyValueFactory<>("statusTerlambat"));
        colPinjamTanggal.setCellValueFactory(new PropertyValueFactory<>("tgl"));
        if (colPinjamTenggat != null) {
            colPinjamTenggat.setCellValueFactory(new PropertyValueFactory<>("tglTenggat"));
        }

        colPinjamStatus.setCellFactory(column -> new TableCell<Pinjam, String>() {
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                if (item == null || empty) {
                    setText(null);
                    setStyle("");
                } else {
                    setText(item);
                    setStyle(item.contains("TERLAMBAT") ? "-fx-text-fill: #ff4757; -fx-font-weight: bold;"
                            : "-fx-text-fill: #2ed573; -fx-font-weight: bold;");
                }
            }
        });

        setupActionColumn();
        setupSaranCellFactory();
        
        // Memanggil background estetik agar muncul di dashboard
        setBackgroundEstetik();
    }

    /**
 * BACKGROUND GRADASI ORANGE - BIRU (FIX SCROLLPANE)
 */
    private void setBackgroundEstetik() {
        if (panelUser == null) return;

        try {
            // ===== WARNA GRADASI =====
            LinearGradient gradient = new LinearGradient(
                    0, 0, 1, 1,
                    true,
                    CycleMethod.NO_CYCLE,
                    new Stop(0, Color.web("#1e90ff")), // biru
                    new Stop(1, Color.web("#ff9f43"))  // orange
            );

            BackgroundFill gradientFill = new BackgroundFill(
                    gradient,
                    CornerRadii.EMPTY,
                    Insets.EMPTY
            );

            // overlay putih transparan agar teks tetap jelas
            BackgroundFill overlay = new BackgroundFill(
                    Color.rgb(255, 255, 255, 0.25),
                    CornerRadii.EMPTY,
                    Insets.EMPTY
            );

            // === INI BAGIAN PALING PENTING ===
            Node content = panelUser.getContent();

            if (content instanceof Region) {
                ((Region) content).setBackground(
                        new Background(gradientFill, overlay)
                );
            }

            // hilangkan background default scrollpane
            panelUser.setStyle("""
                -fx-background-color: transparent;
                -fx-control-inner-background: transparent;
                -fx-viewport-background-color: transparent;
            """);

        } catch (Exception e) {
            System.out.println("Gagal set background: " + e.getMessage());
        }
    }


        @FXML
        public void handleLogout() {
            currentNIS = "";
            currentNama = "";
            showPanel(panelLogin);
        }

    @FXML
    private void handleLogin() {
        String nis = tfLoginNIS.getText().trim();
        String pass = pfLoginPass.getText();
        if (nis.isEmpty() || pass.isEmpty()) {
            showAlert(Alert.AlertType.WARNING, "Login Gagal", "NIS dan Password wajib diisi!");
            return;
        }
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "SELECT nis, nama, password, is_admin FROM users WHERE nis = ?";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, nis);
            ResultSet rs = ps.executeQuery();
            if (!rs.next()) {
                showAlert(Alert.AlertType.ERROR, "Login Gagal", "Akun tidak ditemukan!");
                return;
            }
            String dbPass = rs.getString("password");
            boolean isAdmin = rs.getBoolean("is_admin");
            
            // Verifikasi password (mendukung PBKDF2 dan fallback plaintext lama)
            if (!EncryptionUtil.verifyPassword(pass, dbPass)) {
                showAlert(Alert.AlertType.ERROR, "Login Gagal", "Password salah!");
                return;
            }

            // Jika password di DB masih plaintext (legacy), re-hash dengan PBKDF2
            if (!EncryptionUtil.isStoredAsPBKDF2(dbPass)) {
                try (PreparedStatement ups = c.prepareStatement("UPDATE users SET password = ? WHERE nis = ?")) {
                    String newHash = EncryptionUtil.hashPassword(pass);
                    ups.setString(1, newHash);
                    ups.setString(2, nis);
                    ups.executeUpdate();
                } catch (SQLException ex) {
                    // Tidak fatal: user tetap login, namun catat error
                    ex.printStackTrace();
                }
            }
            currentNIS = rs.getString("nis");
            currentNama = rs.getString("nama");
            if (isAdmin) {
                showPanel(panelAdmin);
                showAdminStok();
            } else {
                lblNamaUser.setText("Halo, " + currentNama);
                showPanel(panelUser);
                loadBukuUser();
                checkStatusSiswa();
            }
        } catch (SQLException e) {
            e.printStackTrace();
            showAlert(Alert.AlertType.ERROR, "Database Error", "Tidak dapat terhubung ke database!");
        }
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }

    @FXML private void filterSemua() { if (tfSearchBuku != null) tfSearchBuku.clear(); loadBukuUser("Semua"); }
    @FXML private void filterPendidikan() { if (tfSearchBuku != null) tfSearchBuku.clear(); loadBukuUser("Pendidikan"); }
    @FXML private void filterSejarah() { if (tfSearchBuku != null) tfSearchBuku.clear(); loadBukuUser("Sejarah"); }
    @FXML private void filterFiksi() { if (tfSearchBuku != null) tfSearchBuku.clear(); loadBukuUser("Fiksi"); }

    @FXML
    private void handleKirimKritikBuku() {
        String judul = lblJudulSiswa.getText();
        String kritik = taKritikBuku.getText();
        if (judul.isEmpty() || kritik.trim().isEmpty()) return;
        saveSaranToDB("[KRITIK BUKU: " + judul + "] " + kritik);
        taKritikBuku.clear();
        new Alert(Alert.AlertType.INFORMATION, "Terkirim!").show();
    }

    @FXML
    private void handleKirimSaran() {
        if (taSaran.getText().trim().isEmpty()) return;
        saveSaranToDB("[SARAN SISTEM] " + taSaran.getText());
        taSaran.clear();
        new Alert(Alert.AlertType.INFORMATION, "Saran Terkirim!").show();
    }

    private void saveSaranToDB(String pesan) {
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = c.prepareStatement("INSERT INTO saran (isi_saran, nama, nis, tanggal) VALUES (?,?,?,?)");
            ps.setString(1, pesan);
            ps.setString(2, currentNama);
            ps.setString(3, currentNIS);
            ps.setDate(4, Date.valueOf(LocalDate.now()));
            ps.executeUpdate();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void loadBukuUser() { loadBukuUser("Semua"); }

    private void loadBukuUser(String kategori) {
        lvBukuUser.getItems().clear();
        String query = (kategori.equals("Semua")) ? "SELECT DISTINCT judul FROM buku ORDER BY judul ASC"
                : "SELECT DISTINCT judul FROM buku WHERE kategori = ? ORDER BY judul ASC";
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = c.prepareStatement(query);
            if (!kategori.equals("Semua")) ps.setString(1, kategori);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                lvBukuUser.getItems().add(rs.getString("judul"));
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePilihBukuSiswa() {
        String sel = lvBukuUser.getSelectionModel().getSelectedItem();
        if (sel == null) return;
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = c.prepareStatement("SELECT * FROM buku WHERE judul=? LIMIT 1");
            ps.setString(1, sel);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                lblJudulSiswa.setText(rs.getString("judul"));
                lblStokSiswa.setText("Kategori: " + rs.getString("kategori") + " | Stok: " + rs.getInt("stok"));
                txtDeskripsiSiswa.setText(rs.getString("deskripsi"));
                String p = rs.getString("gambar");
                if (p != null && !p.isEmpty())
                    ivSampulSiswa.setImage(new Image(new File(p).toURI().toString()));
                else
                    ivSampulSiswa.setImage(null);
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handlePinjamBuku() {
        if (lblJudulSiswa.getText().isEmpty()) return;
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement psCek = c.prepareStatement("SELECT tanggal_kembali FROM peminjaman WHERE nis = ?");
            psCek.setString(1, currentNIS);
            ResultSet rsCek = psCek.executeQuery();
            while (rsCek.next()) {
                LocalDate tenggat = rsCek.getDate("tanggal_kembali").toLocalDate();
                long selisih = ChronoUnit.DAYS.between(tenggat, LocalDate.now());
                if (selisih > 0) {
                    showAlert(Alert.AlertType.ERROR, "Peminjaman Ditolak", 
                        "Anda memiliki buku yang terlambat!\nHarap kembalikan buku tersebut dan lunasi denda (Rp " + (selisih * 1000) + ") terlebih dahulu.");
                    return;
                }
            }
            c.setAutoCommit(false);
            PreparedStatement psUp = c.prepareStatement("UPDATE buku SET stok = stok - 1 WHERE judul=? AND stok > 0");
            psUp.setString(1, lblJudulSiswa.getText());
            if (psUp.executeUpdate() > 0) {
                LocalDate tglPinjam = LocalDate.now();
                LocalDate tglKembali = tglPinjam.plusDays(7);
                PreparedStatement psIn = c.prepareStatement("INSERT INTO peminjaman (nis, nama, judul, tanggal_pinjam, tanggal_kembali) VALUES (?,?,?,?,?)");
                psIn.setString(1, currentNIS);
                psIn.setString(2, currentNama);
                psIn.setString(3, lblJudulSiswa.getText());
                psIn.setDate(4, Date.valueOf(tglPinjam));
                psIn.setDate(5, Date.valueOf(tglKembali));
                psIn.executeUpdate();
                c.commit();
                showAlert(Alert.AlertType.INFORMATION, "Berhasil", "Buku berhasil dipinjam. Tenggat: " + tglKembali);
                handlePilihBukuSiswa();
                checkStatusSiswa();
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleAdminTambahBuku() {
        String judul = tfJudul.getText();
        String stokStr = tfStok.getText();
        String kategori = cbKategori.getValue();
        String deskripsi = taDeskripsi.getText();
        if (judul.isEmpty() || stokStr.isEmpty() || kategori == null) {
            new Alert(Alert.AlertType.WARNING, "Isi semua data buku!").show();
            return;
        }
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String sql = "INSERT INTO buku (judul, stok, kategori, deskripsi, gambar) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = c.prepareStatement(sql);
            ps.setString(1, judul);
            ps.setInt(2, Integer.parseInt(stokStr));
            ps.setString(3, kategori);
            ps.setString(4, deskripsi);
            ps.setString(5, selectedImagePath);
            ps.executeUpdate();
            new Alert(Alert.AlertType.INFORMATION, "Buku berhasil ditambahkan!").show();
            tfJudul.clear(); tfStok.clear(); taDeskripsi.clear(); selectedImagePath = "";
            loadBukuAdmin();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML private void handlePilihGambar() { FileChooser fc = new FileChooser(); File f = fc.showOpenDialog(null); if (f != null) selectedImagePath = f.getAbsolutePath(); }

    @FXML
    private void handleSearchBuku() {
        if (tfSearchBuku == null) return;
        String keyword = tfSearchBuku.getText();
        lvBukuUser.getItems().clear();
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = c.prepareStatement("SELECT DISTINCT judul FROM buku WHERE judul ILIKE ? ORDER BY judul ASC");
            ps.setString(1, "%" + keyword + "%");
            ResultSet rs = ps.executeQuery();
            while (rs.next()) lvBukuUser.getItems().add(rs.getString("judul"));
        } catch (Exception e) { e.printStackTrace(); }
    }

    @FXML public void showAdminStok() { switchAdminView(viewStok); loadBukuAdmin(); }
    @FXML public void showAdminPinjam() { switchAdminView(viewPeminjaman); loadPinjamAdmin(); }
    @FXML public void showAdminSaran() { switchAdminView(viewSaran); loadSaranKeAdmin(); }

    private void showPanel(Node n) {
        Node[] allPanels = { panelLogin, panelUser, panelAdmin };
        for (Node p : allPanels) {
            if (p != null) { p.setVisible(false); p.setManaged(false); p.setOpacity(0); }
        }
        if (n != null) { n.setVisible(true); n.setManaged(true); n.setOpacity(1); n.toFront(); }
    }

    private void switchAdminView(VBox v) {
        viewStok.setVisible(false); viewStok.setManaged(false);
        viewPeminjaman.setVisible(false); viewPeminjaman.setManaged(false);
        viewSaran.setVisible(false); viewSaran.setManaged(false);
        v.setVisible(true); v.setManaged(true);
    }

    private void loadBukuAdmin() {
        ObservableList<Buku> list = FXCollections.observableArrayList();
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             ResultSet rs = c.createStatement().executeQuery("SELECT * FROM buku")) {
            while (rs.next()) list.add(new Buku(rs.getInt("id"), rs.getString("judul"), rs.getInt("stok")));
            tableBuku.setItems(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadPinjamAdmin() {
        ObservableList<Pinjam> list = FXCollections.observableArrayList();
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             ResultSet rs = c.createStatement().executeQuery("SELECT * FROM peminjaman")) {
            while (rs.next()) list.add(new Pinjam(rs.getString("nis"), rs.getString("nama"), rs.getString("judul"),
                        rs.getDate("tanggal_pinjam").toLocalDate(), rs.getDate("tanggal_kembali").toLocalDate()));
            tablePinjam.setItems(list);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadSaranKeAdmin() {
        lvDaftarSaranAdmin.getItems().clear();
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             ResultSet rs = c.createStatement().executeQuery("SELECT id, isi_saran, nama FROM saran")) {
            while (rs.next()) lvDaftarSaranAdmin.getItems().add(new SaranItem(rs.getInt("id"), rs.getString("nama"), rs.getString("isi_saran")));
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleHapusSaran(int id) {
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            PreparedStatement ps = c.prepareStatement("DELETE FROM saran WHERE id = ?");
            ps.setInt(1, id);
            ps.executeUpdate();
            loadSaranKeAdmin();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void handleReturnBook(Pinjam data) {
        try (Connection c = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            c.setAutoCommit(false);
            PreparedStatement psDel = c.prepareStatement("DELETE FROM peminjaman WHERE nis=? AND judul=?");
            psDel.setString(1, data.getNis()); psDel.setString(2, data.getJudul());
            PreparedStatement psAdd = c.prepareStatement("UPDATE buku SET stok = stok + 1 WHERE judul=?");
            psAdd.setString(1, data.getJudul());
            if (psDel.executeUpdate() > 0) { psAdd.executeUpdate(); c.commit(); loadPinjamAdmin(); }
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void checkStatusSiswa() { if (lblStatusPeringatan != null) lblStatusPeringatan.setText(""); }

    private void setupActionColumn() {
        colAksi.setCellFactory(param -> new TableCell<>() {
            private final Button btn = new Button("Selesai");
            { btn.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white;");
              btn.setOnAction(e -> handleReturnBook(getTableView().getItems().get(getIndex()))); }
            @Override protected void updateItem(Void item, boolean empty) { super.updateItem(item, empty); setGraphic(empty ? null : btn); }
        });
    }

    private void setupSaranCellFactory() {
        if (lvDaftarSaranAdmin == null) return;
        lvDaftarSaranAdmin.setCellFactory(param -> new ListCell<>() {
            private final HBox container = new HBox(10);
            private final Label label = new Label();
            private final Button btnHapus = new Button("Hapus");
            { btnHapus.setStyle("-fx-background-color: #ff4757; -fx-text-fill: white;"); container.getChildren().addAll(btnHapus, label); }
            @Override protected void updateItem(SaranItem item, boolean empty) {
                super.updateItem(item, empty);
                if (empty || item == null) setGraphic(null);
                else { label.setText("[" + item.getNama() + "]: " + item.getIsi()); btnHapus.setOnAction(e -> handleHapusSaran(item.getId())); setGraphic(container); }
            }
        });
    }

    // Static Classes for Table Data
    public static class Buku {
        private int id, stok; private String judul;
        public Buku(int i, String j, int s) { this.id = i; this.judul = j; this.stok = s; }
        public int getId() { return id; } public String getJudul() { return judul; } public int getStok() { return stok; }
    }

    public static class Pinjam {
        private String nis, nama, judul; private LocalDate tgl, tglTenggat;
        public Pinjam(String ni, String na, String j, LocalDate t, LocalDate tenggat) { this.nis = ni; this.nama = na; this.judul = j; this.tgl = t; this.tglTenggat = tenggat; }
        public String getNis() { return nis; } public String getNama() { return nama; } public String getJudul() { return judul; }
        public LocalDate getTgl() { return tgl; } public LocalDate getTglTenggat() { return tglTenggat; }
        public String getStatusTerlambat() { long l = ChronoUnit.DAYS.between(tglTenggat, LocalDate.now()); return l > 0 ? "TERLAMBAT (Rp " + (l * 1000) + ")" : "Aktif"; }
    }

    public static class SaranItem {
        private int id; private String nama, isi;
        public SaranItem(int id, String nama, String isi) { this.id = id; this.nama = nama; this.isi = isi; }
        public int getId() { return id; } public String getNama() { return nama; } public String getIsi() { return isi; }
    }
}