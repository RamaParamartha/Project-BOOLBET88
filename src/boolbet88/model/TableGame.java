package boolbet88.model;

import boolbet88.util.DataException;
import boolbet88.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Representasi Game kategori Table (Meja Kasino) pada BOOLBET88.
 */
public class TableGame extends Game {

    private String jenisMeja; // Contoh: Poker, Baccarat, Roulette, Blackjack

    public TableGame() {
        super();
    }

    public TableGame(int idGame, String namaGame, double minBet, String jenisMeja) {
        super(idGame, namaGame, minBet);
        this.jenisMeja = jenisMeja;
    }

    public String getJenisMeja() {
        return jenisMeja;
    }

    public void setJenisMeja(String jenisMeja) {
        this.jenisMeja = jenisMeja;
    }

    @Override
    public String getAturan() {
        return "Meja " + (jenisMeja != null ? jenisMeja : "-") + " | Min. Bet: Rp " + String.format("%,.0f", minBet);
    }

    @Override
    public void tambah() throws DataException {
        validasiInput();
        String sql = "INSERT INTO `game` (nama_game, kategori, min_bet, jumlah_reel, jenis_meja) VALUES (?, 'Table', ?, NULL, ?)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, this.namaGame.trim());
            ps.setDouble(2, this.minBet);
            ps.setString(3, this.jenisMeja.trim());

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    this.idGame = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menambahkan game table: " + e.getMessage(), e);
        }
    }

    @Override
    public void ubah() throws DataException {
        if (this.idGame <= 0) {
            throw new DataException("Pilih game table yang valid untuk diubah!");
        }
        validasiInput();

        String sql = "UPDATE `game` SET nama_game = ?, kategori = 'Table', min_bet = ?, jumlah_reel = NULL, jenis_meja = ? WHERE id_game = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, this.namaGame.trim());
            ps.setDouble(2, this.minBet);
            ps.setString(3, this.jenisMeja.trim());
            ps.setInt(4, this.idGame);

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataException("Game dengan ID " + this.idGame + " tidak ditemukan!");
            }
        } catch (SQLException e) {
            throw new DataException("Gagal mengubah game table: " + e.getMessage(), e);
        }
    }

    private void validasiInput() throws DataException {
        if (namaGame == null || namaGame.trim().isEmpty()) {
            throw new DataException("Nama game table tidak boleh kosong!");
        }
        if (minBet <= 0) {
            throw new DataException("Minimum bet harus lebih besar dari 0!");
        }
        if (jenisMeja == null || jenisMeja.trim().isEmpty()) {
            throw new DataException("Jenis meja tidak boleh kosong!");
        }
    }
}
