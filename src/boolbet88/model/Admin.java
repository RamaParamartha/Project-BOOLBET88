package boolbet88.model;

import boolbet88.util.DataException;
import boolbet88.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Representasi Admin Database / Back-Office pada BOOLBET88.
 */
public class Admin extends Person {

    private String divisi;

    public Admin() {
        super();
    }

    public Admin(int id, String nama, String username, String password, String divisi) {
        super(id, nama, username, password);
        this.divisi = divisi;
    }

    public String getDivisi() {
        return divisi;
    }

    public void setDivisi(String divisi) {
        this.divisi = divisi;
    }

    @Override
    public String getRole() {
        return "Admin Database (" + (divisi != null ? divisi : "General") + ")";
    }

    /**
     * Memvalidasi kredensial login admin ke tabel `admin`.
     * Jika valid, atribut id, nama, dan divisi akan terisi.
     * @return true jika autentikasi berhasil
     * @throws DataException jika kredensial salah atau terjadi kesalahan SQL
     */
    public boolean login() throws DataException {
        if (username == null || username.trim().isEmpty() || password == null || password.trim().isEmpty()) {
            throw new DataException("Username dan password tidak boleh kosong!");
        }

        String sql = "SELECT id, nama, username, password, divisi FROM `admin` WHERE username = ? AND password = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, this.username.trim());
            ps.setString(2, this.password.trim());

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    this.id = rs.getInt("id");
                    this.nama = rs.getString("nama");
                    this.username = rs.getString("username");
                    this.divisi = rs.getString("divisi");
                    return true;
                } else {
                    throw new DataException("Username atau password salah!");
                }
            }
        } catch (SQLException e) {
            throw new DataException("Gagal melakukan proses login: " + e.getMessage(), e);
        }
    }
}
