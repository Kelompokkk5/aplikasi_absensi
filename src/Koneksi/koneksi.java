package Koneksi;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import javax.swing.JOptionPane;

/**
 * Kelas untuk mengelola koneksi ke database MySQL
 * Database: db_absensi_ssb | Host: localhost | Port: 3306
 */
public class koneksi {

    // ─── Konfigurasi Database ────────────────────────────────────────────────
    private static final String HOST     = "localhost";
    private static final String PORT     = "3306";
    private static final String DATABASE = "db_absensi_ssb";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";  // kosong untuk XAMPP default

    private static final String URL =
        "jdbc:mysql://" + HOST + ":" + PORT + "/" + DATABASE
        + "?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";

    private static Connection connection = null;

    // ─── Singleton: ambil koneksi ────────────────────────────────────────────
    public static Connection getConnection() {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(URL, USERNAME, PASSWORD);
            }
        } catch (ClassNotFoundException e) {
            JOptionPane.showMessageDialog(null,
                "Driver MySQL tidak ditemukan!\nPastikan mysql-connector-java sudah ditambahkan ke library.",
                "Error Driver", JOptionPane.ERROR_MESSAGE);
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(null,
                "Gagal terhubung ke database!\n"
                + "Periksa:\n"
                + "  1. XAMPP MySQL sudah dijalankan\n"
                + "  2. Database '" + DATABASE + "' sudah dibuat\n"
                + "  3. Username/password benar\n\n"
                + "Detail: " + e.getMessage(),
                "Error Koneksi", JOptionPane.ERROR_MESSAGE);
        }
        return connection;
    }

    // ─── Tutup koneksi ───────────────────────────────────────────────────────
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.err.println("Error menutup koneksi: " + e.getMessage());
        }
    }

    // ─── Cek status koneksi ──────────────────────────────────────────────────
    public static boolean isConnected() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // ─── Test koneksi (opsional untuk debugging) ─────────────────────────────
    public static void main(String[] args) {
        Connection conn = getConnection();
        if (conn != null) {
            System.out.println("Koneksi berhasil ke database: " + DATABASE);
        } else {
            System.out.println("Koneksi gagal!");
        }
        closeConnection();
    }
}


 