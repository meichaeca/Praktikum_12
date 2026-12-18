import java.sql.*;

public class CrudMahasiswa {
    private static final String URL = "jdbc:mysql://localhost:3306/praktikum_pbo";
    private static final String USER = "root";
    private static final String PASS = "meichacauy@";

    // ===== CREATE (INSERT) =====
    public static void tambahMahasiswa(String nim, String nama, String jurusan, double ipk) {
        String sql = "INSERT INTO mahasiswa (nim, nama, jurusan, ipk) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            // Bind parameter (1-based index)
            ps.setString(1, nim);
            ps.setString(2, nama);
            ps.setString(3, jurusan);
            ps.setDouble(4, ipk);

            int baris = ps.executeUpdate(); // INSERT/UPDATE/DELETE pakai executeUpdate()
            System.out.println(baris + " baris ditambahkan: " + nim + " - " + nama);

        } catch (SQLException e) {
            // Kode 1062 = duplicate primary key
            if (e.getErrorCode() == 1062) {
                System.err.println("NIM " + nim + " sudah ada di database!");
            } else {
                System.err.println("Error INSERT: " + e.getMessage());
            }
        }
    }

    // ===== UPDATE =====
    public static void updateIPK(String nim, double ipkBaru) {
        String sql = "UPDATE mahasiswa SET ipk = ? WHERE nim = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setDouble(1, ipkBaru);
            ps.setString(2, nim);

            int baris = ps.executeUpdate();
            if (baris > 0) {
                System.out.println("IPK " + nim + " diupdate menjadi " + ipkBaru);
            } else {
                System.out.println("NIM " + nim + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            System.err.println("Error UPDATE: " + e.getMessage());
        }
    }

    // ===== DELETE =====
    public static void hapusMahasiswa(String nim) {
        String sql = "DELETE FROM mahasiswa WHERE nim = ?";
        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, nim);
            int baris = ps.executeUpdate();
            if (baris > 0) {
                System.out.println("Mahasiswa NIM " + nim + " dihapus.");
            } else {
                System.out.println("NIM " + nim + " tidak ditemukan.");
            }
        } catch (SQLException e) {
            System.err.println("Error DELETE: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        // Test CREATE
        tambahMahasiswa("2023999", "Farhan Maulana", "SI", 3.55);
        tambahMahasiswa("2023001", "Test Duplikat", "SI", 2.00); // harus gagal (duplikat NIM)

        // Test UPDATE
        updateIPK("2023003", 3.85);
        updateIPK("9999999", 4.00); // tidak ditemukan

        // Test DELETE
        hapusMahasiswa("2023999");
        hapusMahasiswa("9999999"); // tidak ditemukan

        // Verifikasi: jalankan BacaMahasiswa (Kegiatan 3) untuk melihat data terbaru
    }
}
