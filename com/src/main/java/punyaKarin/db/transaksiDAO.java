package punyaKarin.db;

// PERBAIKAN: Import model dari package yang benar
import punyaKarin.model.Sepatu;
import java.sql.*;
import java.util.ArrayList;

public class transaksiDAO {
    public static void simpanTransaksi(ArrayList<Sepatu> keranjang, int total, int diskon, String metode) throws Exception {
        String sqlT = "INSERT INTO transaksi (total_harga, diskon, total_bayar, metode_pembayaran) VALUES (?, ?, ?, ?) RETURNING id";
        String sqlD = "INSERT INTO detail_transaksi (transaksi_id, merk, harga_satuan, jumlah, subtotal) VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConfig.getConnection()) {
            conn.setAutoCommit(false);
            int idBaru = 0;
            
            try (PreparedStatement ps = conn.prepareStatement(sqlT)) {
                ps.setInt(1, total + diskon);
                ps.setInt(2, diskon);
                ps.setInt(3, total);
                ps.setString(4, metode);
                ResultSet rs = ps.executeQuery();
                if (rs.next()) idBaru = rs.getInt(1);
            }

            try (PreparedStatement psD = conn.prepareStatement(sqlD)) {
                for (Sepatu s : keranjang) {
                    psD.setInt(1, idBaru);
                    psD.setString(2, s.getMerk());
                    psD.setInt(3, s.getHarga());
                    psD.setInt(4, s.getJumlah());
                    psD.setInt(5, s.getTotalHarga());
                    psD.addBatch();
                }
                psD.executeBatch();
            }
            conn.commit();
        }
    }
}