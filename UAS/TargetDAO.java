import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class TargetDAO {
    private final String URL = "jdbc:mysql://localhost:3306/uas";
    private final String USER = "root";
    private final String PASS = "";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public void simpanTarget(Target t) {
        String query = "INSERT INTO bounty_list (nama_target, harga_bounty) VALUES (?, ?)";
        
        try (Connection conn = getConnection();
             // // [UAS] - Bukti Pemahaman: PreparedStatement Query untuk mencegah SQL Injection
             PreparedStatement pstmt = conn.prepareStatement(query)) {
            
            pstmt.setString(1, t.getNamaTarget());
            pstmt.setInt(2, t.getHargaBounty());
            pstmt.executeUpdate();
            
            SecurityLogger.getInstance().catatLog("Berhasil menyimpan target baru: " + t.getNamaTarget());
            
        } catch (SQLException e) {
            SecurityLogger.getInstance().catatLog("Gagal menyimpan target: " + e.getMessage());
            JOptionPane.showMessageDialog(null, "Gagal Database: " + e.getMessage(), "Error SQL", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        }
    }
}