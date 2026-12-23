import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

public class ServisDAO {
    private static final String URL = "jdbc:mariadb://localhost:3306/bengkel_db";
    private static final String USER = "root";
    private static final String PASS = "bimo";

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }

    public void tambah(String plat, String servis, int km) throws SQLException {
        String sql = "INSERT INTO riwayat_servis (plat_nomor, jenis_servis, kilometer) VALUES (?, ?, ?)";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, plat);
                ps.setString(2, servis);
                ps.setInt(3, km);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }

    public List<CatatanServis> ambilSemua() throws SQLException {
        List<CatatanServis> list = new ArrayList<>();
        String sql = "SELECT * FROM riwayat_servis ORDER BY id DESC";

        try (Connection conn = getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                list.add(new CatatanServis(
                    rs.getInt("id"),
                    rs.getString("plat_nomor"),
                    rs.getString("jenis_servis"),
                    rs.getInt("kilometer")
                ));
            }
        }
        return list;
    }

    public void ubah(int id, String plat, String servis, int km) throws SQLException {
        String sql = "UPDATE riwayat_servis SET plat_nomor = ?, jenis_servis = ?, kilometer = ? WHERE id = ?";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setString(1, plat);
                ps.setString(2, servis);
                ps.setInt(3, km);
                ps.setInt(4, id);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }

    public void hapus(int id) throws SQLException {
        String sql = "DELETE FROM riwayat_servis WHERE id = ?";
        Connection conn = null;
        try {
            conn = getConnection();
            conn.setAutoCommit(false);

            try (PreparedStatement ps = conn.prepareStatement(sql)) {
                ps.setInt(1, id);
                ps.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                conn.rollback();
            }
            throw e;
        } finally {
            if (conn != null) {
                conn.close();
            }
        }
    }
}