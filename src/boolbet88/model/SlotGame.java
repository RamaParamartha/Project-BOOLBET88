package boolbet88.model;

import boolbet88.util.DataException;
import boolbet88.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Representasi Game kategori Slot pada BOOLBET88.
 */
public class SlotGame extends Game {

    private int jumlahReel;

    public SlotGame() {
        super();
    }

    public SlotGame(int idGame, String namaGame, double minBet, int jumlahReel) {
        super(idGame, namaGame, minBet);
        this.jumlahReel = jumlahReel;
    }

    public int getJumlahReel() {
        return jumlahReel;
    }

    public void setJumlahReel(int jumlahReel) {
        this.jumlahReel = jumlahReel;
    }

    @Override
    public String getAturan() {
        return "Slot " + jumlahReel + " Reel | Min. Bet: Rp " + String.format("%,.0f", minBet);
    }

    @Override
    public void tambah() throws DataException {
        validasiInput();
        String sql = "INSERT INTO `game` (nama_game, kategori, min_bet, jumlah_reel, jenis_meja) VALUES (?, 'Slot', ?, ?, NULL)";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, this.namaGame.trim());
            ps.setDouble(2, this.minBet);
            ps.setInt(3, this.jumlahReel);

            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    this.idGame = keys.getInt(1);
                }
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menambahkan game slot: " + e.getMessage(), e);
        }
    }

    @Override
    public void ubah() throws DataException {
        if (this.idGame <= 0) {
            throw new DataException("Pilih game slot yang valid untuk diubah!");
        }
        validasiInput();

        String sql = "UPDATE `game` SET nama_game = ?, kategori = 'Slot', min_bet = ?, jumlah_reel = ?, jenis_meja = NULL WHERE id_game = ?";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, this.namaGame.trim());
            ps.setDouble(2, this.minBet);
            ps.setInt(3, this.jumlahReel);
            ps.setInt(4, this.idGame);

            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new DataException("Game dengan ID " + this.idGame + " tidak ditemukan!");
            }
        } catch (SQLException e) {
            throw new DataException("Gagal mengubah game slot: " + e.getMessage(), e);
        }
    }

    private void validasiInput() throws DataException {
        if (namaGame == null || namaGame.trim().isEmpty()) {
            throw new DataException("Nama game slot tidak boleh kosong!");
        }
        if (minBet <= 0) {
            throw new DataException("Minimum bet harus lebih besar dari 0!");
        }
        if (jumlahReel <= 0) {
            throw new DataException("Jumlah reel harus minimal 1!");
        }
    }
}
