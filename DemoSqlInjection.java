import java.sql.*;

public class DemoSqlInjection {
    private static final String URL = "jdbc:mysql://localhost:3306/praktikum_pbo";
    private static final String USER = "root";
    private static final String PASS = "meichacauy@";

    // ===== RENTAN: pakai Statement dengan string concat =====
    public static void cariRentan(String jurusanInput) {
        // PERINGATAN: JANGAN tulis kode seperti ini di produksi!
        String sql = "SELECT * FROM mahasiswa WHERE jurusan = '" + jurusanInput + "'";
        System.out.println("[RENTAN] SQL: " + sql);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            int count = 0;
            while (rs.next()) {
                System.out.println(" - " + rs.getString("nim") + " | " + rs.getString("nama"));
                count++;
            }
            System.out.println(" Ditemukan: " + count + " baris");
        } catch (SQLException e) {
            System.err.println(" Error: " + e.getMessage());
        }
    }

    // ===== AMAN: pakai PreparedStatement dengan binding =====
    public static void cariAman(String jurusanInput) {
        String sql = "SELECT * FROM mahasiswa WHERE jurusan = ?";
        System.out.println("[AMAN] SQL: " + sql + " | param: " + jurusanInput);

        try (Connection conn = DriverManager.getConnection(URL, USER, PASS);
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, jurusanInput);
            try (ResultSet rs = ps.executeQuery()) {
                int count = 0;
                while (rs.next()) {
                    System.out.println(" - " + rs.getString("nim") + " | " + rs.getString("nama"));
                    count++;
                }
                System.out.println(" Ditemukan: " + count + " baris");
            }
        } catch (SQLException e) {
            System.err.println(" Error: " + e.getMessage());
        }
    }

    public static void main(String[] args) {
        System.out.println("===== Input normal: SI =====");
        cariRentan("SI");
        cariAman("SI");

        System.out.println("\n===== Input berbahaya: SI' OR '1'='1 =====");
        cariRentan("SI' OR '1'='1"); // akan mengembalikan SEMUA baris!
        cariAman("SI' OR '1'='1"); // aman: mencari jurusan literal "SI' OR '1'='1"
    }
}
