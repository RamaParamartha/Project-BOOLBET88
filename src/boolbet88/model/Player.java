package boolbet88.model;

import boolbet88.util.DataException;
import boolbet88.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import javax.swing.table.DefaultTableModel;

/**
 * Representasi entitas Player (Pemain) pada BOOLBET88.
 * Mengimplementasikan kontrak CRUD untuk tabel `player`.
 */
public class Player extends Person implements Crud {

    private double saldo;
    private String statusAkun; // "Aktif" atau "Suspend"

    public Player() {
        super();
        this.statusAkun = "Aktif";
    }

    public Player(int id, String nama, String username, String password, double saldo, String statusAkun) {
        super(id, nama, username, password);
        this.saldo = saldo;
        this.statusAkun = statusAkun;
    }

    public double getSaldo() {
        return saldo;
    }

    public void setSaldo(double saldo) {
        this.saldo = saldo;
    }

    public String getStatusAkun() {
        return statusAkun;
    }

    public void setStatusAkun(String statusAkun) {
        this.statusAkun = statusAkun;
    }

    @Override
    public String getRole() {
        return "Player - " + (statusAkun != null ? statusAkun : "Aktif");
    }

    @Override
    public void tambah() throws DataException {
        validasiInput();
        String sql = "INSERT INTO `player` (nama, username, password, saldo, status_akun) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, this.nama.trim());
            ps.setString(2, this.username.trim());
            ps.setString(3, this.password.trim());
            ps.setDouble(4, this.saldo);
            ps.setString(5, this.statusAkun);

            ps.executeUpdate();
            try (ResultSet generatedKeys = ps.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    this.id = generatedKeys.getInt(1);
                }
            }
        } catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("duplicate") || e.getMessage().toLowerCase().contains("unique")) {
                throw new DataException("Username '" + this.username + "' sudah digunakan oleh player lain!");
            }
            throw new DataException("Gagal menambahkan data player: " + e.getMessage(), e);
        }
    }

    @Override
    public void ubah() throws DataException {
        if (this.id <= 0) {
            throw new DataException("Pilih data player yang valid untuk diubah!");
        }
        validasiInput();

        String sql = "UPDATE `player` SET nama = ?, username = ?, password = ?, saldo = ?, status_akun = ? WHERE id = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, this.nama.trim());
            ps.setString(2, this.username.trim());
            ps.setString(3, this.password.trim());
            ps.setDouble(4, this.saldo);
            ps.setString(5, this.statusAkun);
            ps.setInt(6, this.id);

            int rowsUpdated = ps.executeUpdate();
            if (rowsUpdated == 0) {
                throw new DataException("Data player dengan ID " + this.id + " tidak ditemukan!");
            }
        } catch (SQLException e) {
            if (e.getMessage().toLowerCase().contains("duplicate") || e.getMessage().toLowerCase().contains("unique")) {
                throw new DataException("Username '" + this.username + "' sudah digunakan oleh player lain!");
            }
            throw new DataException("Gagal mengubah data player: " + e.getMessage(), e);
        }
    }

    @Override
    public void hapus() throws DataException {
        if (this.id <= 0) {
            throw new DataException("Pilih data player yang valid untuk dihapus!");
        }

        // Validasi relasi data ke tabel transaction
        String cekRelasiSql = "SELECT COUNT(*) FROM `transaction` WHERE id_player = ?";
        String hapusSql = "DELETE FROM `player` WHERE id = ?";

        try (Connection conn = Koneksi.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(cekRelasiSql)) {
                psCek.setInt(1, this.id);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new DataException("Player tidak dapat dihapus karena masih memiliki riwayat transaksi!");
                    }
                }
            }

            try (PreparedStatement psHapus = conn.prepareStatement(hapusSql)) {
                psHapus.setInt(1, this.id);
                int rowsDeleted = psHapus.executeUpdate();
                if (rowsDeleted == 0) {
                    throw new DataException("Data player dengan ID " + this.id + " tidak ditemukan!");
                }
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus data player: " + e.getMessage(), e);
        }
    }

    @Override
    public void tampil(DefaultTableModel model) throws DataException {
        model.setRowCount(0);
        String sql = "SELECT id, nama, username, password, saldo, status_akun FROM `player` ORDER BY id ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                Player p = new Player(
                    rs.getInt("id"),
                    rs.getString("nama"),
                    rs.getString("username"),
                    rs.getString("password"),
                    rs.getDouble("saldo"),
                    rs.getString("status_akun")
                );

                model.addRow(new Object[]{
                    p.getId(),
                    p.getNama(),
                    p.getUsername(),
                    p.getPassword(),
                    String.format("%.2f", p.getSaldo()),
                    p.getStatusAkun(),
                    p.getRole() // Pemanggilan polymorphic getRole()
                });
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menampilkan data player: " + e.getMessage(), e);
        }
    }

    private void validasiInput() throws DataException {
        if (nama == null || nama.trim().isEmpty()) {
            throw new DataException("Nama player tidak boleh kosong!");
        }
        if (username == null || username.trim().isEmpty()) {
            throw new DataException("Username tidak boleh kosong!");
        }
        if (password == null || password.trim().isEmpty()) {
            throw new DataException("Password tidak boleh kosong!");
        }
        if (saldo < 0) {
            throw new DataException("Saldo awal tidak boleh bernilai negatif!");
        }
        if (statusAkun == null || (!statusAkun.equals("Aktif") && !statusAkun.equals("Suspend"))) {
            statusAkun = "Aktif";
        }
    }
}
