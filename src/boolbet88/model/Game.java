package boolbet88.model;

import boolbet88.util.DataException;
import boolbet88.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javax.swing.table.DefaultTableModel;

/**
 * Superclass abstrak untuk entitas Game di BOOLBET88.
 * Mengimplementasikan antarmuka Crud dengan pemanggilan polimorfis pada getAturan().
 */
public abstract class Game implements Crud {

    protected int idGame;
    protected String namaGame;
    protected double minBet;

    public Game() {
    }

    public Game(int idGame, String namaGame, double minBet) {
        this.idGame = idGame;
        this.namaGame = namaGame;
        this.minBet = minBet;
    }

    public int getIdGame() {
        return idGame;
    }

    public void setIdGame(int idGame) {
        this.idGame = idGame;
    }

    public String getNamaGame() {
        return namaGame;
    }

    public void setNamaGame(String namaGame) {
        this.namaGame = namaGame;
    }

    public double getMinBet() {
        return minBet;
    }

    public void setMinBet(double minBet) {
        this.minBet = minBet;
    }

    /**
     * Method abstrak untuk aturan permainan secara polimorfis.
     * @return String deskripsi aturan permainan
     */
    public abstract String getAturan();

    @Override
    public abstract void tambah() throws DataException;

    @Override
    public abstract void ubah() throws DataException;

    @Override
    public void hapus() throws DataException {
        if (this.idGame <= 0) {
            throw new DataException("Pilih game yang valid untuk dihapus!");
        }

        // Cek relasi transaksi
        String cekRelasiSql = "SELECT COUNT(*) FROM `transaction` WHERE id_game = ?";
        String hapusSql = "DELETE FROM `game` WHERE id_game = ?";

        try (Connection conn = Koneksi.getConnection()) {
            try (PreparedStatement psCek = conn.prepareStatement(cekRelasiSql)) {
                psCek.setInt(1, this.idGame);
                try (ResultSet rs = psCek.executeQuery()) {
                    if (rs.next() && rs.getInt(1) > 0) {
                        throw new DataException("Game tidak dapat dihapus karena masih tercatat dalam riwayat transaksi!");
                    }
                }
            }

            try (PreparedStatement psHapus = conn.prepareStatement(hapusSql)) {
                psHapus.setInt(1, this.idGame);
                int rowsDeleted = psHapus.executeUpdate();
                if (rowsDeleted == 0) {
                    throw new DataException("Data game dengan ID " + this.idGame + " tidak ditemukan!");
                }
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menghapus data game: " + e.getMessage(), e);
        }
    }

    @Override
    public void tampil(DefaultTableModel model) throws DataException {
        model.setRowCount(0);
        String sql = "SELECT id_game, nama_game, kategori, min_bet, jumlah_reel, jenis_meja FROM `game` ORDER BY id_game ASC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_game");
                String nama = rs.getString("nama_game");
                String kategori = rs.getString("kategori");
                double bet = rs.getDouble("min_bet");

                Game game;
                String detailTambahan;

                if ("Slot".equalsIgnoreCase(kategori)) {
                    int reel = rs.getInt("jumlah_reel");
                    game = new SlotGame(id, nama, bet, reel);
                    detailTambahan = reel + " Reel";
                } else {
                    String meja = rs.getString("jenis_meja");
                    game = new TableGame(id, nama, bet, meja);
                    detailTambahan = "Meja " + meja;
                }

                model.addRow(new Object[]{
                    game.getIdGame(),
                    game.getNamaGame(),
                    kategori,
                    String.format("%.2f", game.getMinBet()),
                    detailTambahan,
                    game.getAturan() // Pemanggilan polymorphic getAturan()
                });
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menampilkan data game: " + e.getMessage(), e);
        }
    }
}
