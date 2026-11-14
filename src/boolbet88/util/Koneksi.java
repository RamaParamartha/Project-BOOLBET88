package boolbet88.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Pengelola koneksi JDBC MySQL untuk database boolbet88_db.
 */
public class Koneksi {

    private static final String DRIVER = "com.mysql.cj.jdbc.Driver";
    private static final String URL = "jdbc:mysql://localhost:3306/boolbet88_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    /**
     * Membuka koneksi baru ke database MySQL.
     * @return Connection objek koneksi JDBC
     * @throws DataException jika driver tidak ditemukan atau koneksi database gagal
     */
    public static Connection getConnection() throws DataException {
        try {
            Class.forName(DRIVER);
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new DataException("Driver JDBC (" + DRIVER + ") tidak ditemukan! Periksa file JAR pada folder lib.", e);
        } catch (SQLException e) {
            throw new DataException("Koneksi ke database boolbet88_db gagal! Pastikan MySQL berjalan di port 3306. Detail: " + e.getMessage(), e);
        }
    }
}
