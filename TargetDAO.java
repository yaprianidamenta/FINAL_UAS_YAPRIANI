import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class TargetDAO {

    private static final String URL = "jdbc:mysql://localhost:3306/bounty_db";
    private static final String USER = "root";
    private static final String PASSWORD = ""; 
    private Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Driver MySQL JDBC tidak ditemukan.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    public boolean simpanTarget(Target t) {
        // [UAS] - Bukti Pemahaman
        // Query memakai tanda "?" (placeholder), BUKAN string concatenation.
        // PreparedStatement mengirim nilai secara terpisah dari perintah SQL,
        // sehingga input yang diketik user tidak pernah dianggap sebagai
        // bagian dari perintah SQL itu sendiri -> aman dari SQL Injection.
        String sql = "INSERT INTO bounty_list (nama_target, harga_bounty) VALUES (?, ?)";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, t.getNamaTarget());
            ps.setInt(2, t.getHargaBounty());

            int rowsAffected = ps.executeUpdate();

            if (rowsAffected > 0) {
                SecurityLogger.getInstance().catatLog(
                        "TAMBAH TARGET -> nama: " + t.getNamaTarget() +
                        ", bounty: " + t.getHargaBounty()
                );
                return true;
            }
            return false;

        } catch (SQLException e) {
            SecurityLogger.getInstance().catatLog(
                    "GAGAL simpan target '" + t.getNamaTarget() + "' -> " + e.getMessage()
            );
            e.printStackTrace();
            return false;
        }
    }

    public List<Target> getAllTarget() {
        List<Target> daftar = new ArrayList<>();
        String sql = "SELECT id, nama_target, harga_bounty FROM bounty_list ORDER BY id ASC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Target t = new Target(
                        rs.getInt("id"),
                        rs.getString("nama_target"),
                        rs.getInt("harga_bounty")
                );
                daftar.add(t);
            }

        } catch (SQLException e) {
            SecurityLogger.getInstance().catatLog("GAGAL mengambil daftar target -> " + e.getMessage());
            e.printStackTrace();
        }

        return daftar;
    }
}