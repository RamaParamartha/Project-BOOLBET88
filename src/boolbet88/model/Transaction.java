package boolbet88.model;

import boolbet88.util.DataException;
import boolbet88.util.Koneksi;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.table.DefaultTableModel;

/**
 * Representasi transaksi keuangan (Deposit / Withdraw) pada BOOLBET88.
 * Mengimplementasikan kontrak Crud dengan transaksi ACID (setAutoCommit(false)).
 */
public class Transaction implements Crud {

    private int idTransaksi;
    private int idPlayer;
    private int idGame;
    private String jenisTransaksi; // "Deposit" atau "Withdraw"
    private double nominal;
    private String tanggal;

    public Transaction() {
    }

    public Transaction(int idTransaksi, int idPlayer, int idGame, String jenisTransaksi, double nominal, String tanggal) {
        this.idTransaksi = idTransaksi;
        this.idPlayer = idPlayer;
        this.idGame = idGame;
        this.jenisTransaksi = jenisTransaksi;
        this.nominal = nominal;
        this.tanggal = tanggal;
    }

    public int getIdTransaksi() {
        return idTransaksi;
    }

    public void setIdTransaksi(int idTransaksi) {
        this.idTransaksi = idTransaksi;
    }

    public int getIdPlayer() {
        return idPlayer;
    }

    public void setIdPlayer(int idPlayer) {
        this.idPlayer = idPlayer;
    }

    public int getIdGame() {
        return idGame;
    }

    public void setIdGame(int idGame) {
        this.idGame = idGame;
    }

    public String getJenisTransaksi() {
        return jenisTransaksi;
    }

    public void setJenisTransaksi(String jenisTransaksi) {
        this.jenisTransaksi = jenisTransaksi;
    }

    public double getNominal() {
        return nominal;
    }

    public void setNominal(double nominal) {
        this.nominal = nominal;
    }

    public String getTanggal() {
        return tanggal;
    }

    public void setTanggal(String tanggal) {
        this.tanggal = tanggal;
    }

    @Override
    public void tambah() throws DataException {
        validasiInput();

        if (this.tanggal == null || this.tanggal.trim().isEmpty()) {
            this.tanggal = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        }

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false); // Memulai transaksi database

            // 1. Ambil saldo player terkini
            double currentSaldo = 0;
            String checkPlayerSql = "SELECT saldo, status_akun FROM `player` WHERE id = ? FOR UPDATE";
            try (PreparedStatement psCheck = conn.prepareStatement(checkPlayerSql)) {
                psCheck.setInt(1, this.idPlayer);
                try (ResultSet rs = psCheck.executeQuery()) {
                    if (rs.next()) {
                        currentSaldo = rs.getDouble("saldo");
                        String status = rs.getString("status_akun");
                        if ("Suspend".equalsIgnoreCase(status)) {
                            conn.rollback();
                            throw new DataException("Transaksi ditolak! Akun player sedang dalam status Suspend.");
                        }
                    } else {
                        conn.rollback();
                        throw new DataException("Player dengan ID " + this.idPlayer + " tidak ditemukan!");
                    }
                }
            }

            // 2. Periksa kecukupan saldo jika Withdraw
            if ("Withdraw".equalsIgnoreCase(this.jenisTransaksi)) {
                if (currentSaldo < this.nominal) {
                    conn.rollback();
                    throw new DataException("Saldo player tidak mencukupi untuk withdraw! Saldo saat ini: Rp "
                            + String.format("%,.2f", currentSaldo) + ", nominal withdraw: Rp "
                            + String.format("%,.2f", this.nominal));
                }
            }

            // 3. Simpan transaksi ke tabel transaction
            String insertSql = "INSERT INTO `transaction` (id_player, id_game, jenis_transaksi, nominal, tanggal) VALUES (?, ?, ?, ?, ?)";
            try (PreparedStatement psInsert = conn.prepareStatement(insertSql, Statement.RETURN_GENERATED_KEYS)) {
                psInsert.setInt(1, this.idPlayer);
                psInsert.setInt(2, this.idGame);
                psInsert.setString(3, this.jenisTransaksi);
                psInsert.setDouble(4, this.nominal);
                psInsert.setString(5, this.tanggal);
                psInsert.executeUpdate();

                try (ResultSet keys = psInsert.getGeneratedKeys()) {
                    if (keys.next()) {
                        this.idTransaksi = keys.getInt(1);
                    }
                }
            }

            // 4. Update saldo player
            String updateSaldoSql;
            if ("Deposit".equalsIgnoreCase(this.jenisTransaksi)) {
                updateSaldoSql = "UPDATE `player` SET saldo = saldo + ? WHERE id = ?";
            } else {
                updateSaldoSql = "UPDATE `player` SET saldo = saldo - ? WHERE id = ?";
            }

            try (PreparedStatement psUpdate = conn.prepareStatement(updateSaldoSql)) {
                psUpdate.setDouble(1, this.nominal);
                psUpdate.setInt(2, this.idPlayer);
                psUpdate.executeUpdate();
            }

            conn.commit(); // Berhasil: Commit transaksi
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                    // ignore rollback exception
                }
            }
            throw new DataException("Gagal menambahkan transaksi: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                    // ignore close exception
                }
            }
        }
    }

    @Override
    public void ubah() throws DataException {
        if (this.idTransaksi <= 0) {
            throw new DataException("Pilih transaksi yang valid untuk diubah!");
        }
        validasiInput();

        if (this.tanggal == null || this.tanggal.trim().isEmpty()) {
            this.tanggal = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date());
        }

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            // 1. Ambil data transaksi lama
            int oldPlayerId = 0;
            String oldJenis = "";
            double oldNominal = 0;
            String selectOldSql = "SELECT id_player, jenis_transaksi, nominal FROM `transaction` WHERE id_transaksi = ? FOR UPDATE";
            try (PreparedStatement psOld = conn.prepareStatement(selectOldSql)) {
                psOld.setInt(1, this.idTransaksi);
                try (ResultSet rs = psOld.executeQuery()) {
                    if (rs.next()) {
                        oldPlayerId = rs.getInt("id_player");
                        oldJenis = rs.getString("jenis_transaksi");
                        oldNominal = rs.getDouble("nominal");
                    } else {
                        conn.rollback();
                        throw new DataException("Transaksi ID " + this.idTransaksi + " tidak ditemukan!");
                    }
                }
            }

            // 2. Kembalikan efek transaksi lama pada player lama
            String revertOldSql = "Deposit".equalsIgnoreCase(oldJenis)
                    ? "UPDATE `player` SET saldo = saldo - ? WHERE id = ?"
                    : "UPDATE `player` SET saldo = saldo + ? WHERE id = ?";
            try (PreparedStatement psRevert = conn.prepareStatement(revertOldSql)) {
                psRevert.setDouble(1, oldNominal);
                psRevert.setInt(2, oldPlayerId);
                psRevert.executeUpdate();
            }

            // 3. Cek saldo player target setelah revert
            double targetSaldo = 0;
            String checkPlayerSql = "SELECT saldo, status_akun FROM `player` WHERE id = ? FOR UPDATE";
            try (PreparedStatement psTarget = conn.prepareStatement(checkPlayerSql)) {
                psTarget.setInt(1, this.idPlayer);
                try (ResultSet rs = psTarget.executeQuery()) {
                    if (rs.next()) {
                        targetSaldo = rs.getDouble("saldo");
                        String status = rs.getString("status_akun");
                        if ("Suspend".equalsIgnoreCase(status)) {
                            conn.rollback();
                            throw new DataException("Transaksi ditolak! Akun player sedang dalam status Suspend.");
                        }
                    } else {
                        conn.rollback();
                        throw new DataException("Player ID " + this.idPlayer + " tidak ditemukan!");
                    }
                }
            }

            // 4. Jika jenis transaksi baru adalah Withdraw, pastikan saldo cukup
            if ("Withdraw".equalsIgnoreCase(this.jenisTransaksi) && targetSaldo < this.nominal) {
                conn.rollback();
                throw new DataException("Penyesuaian saldo gagal! Saldo player tidak mencukupi untuk withdraw sebesar Rp "
                        + String.format("%,.2f", this.nominal));
            }

            // 5. Terapkan efek baru pada saldo player
            String applyNewSql = "Deposit".equalsIgnoreCase(this.jenisTransaksi)
                    ? "UPDATE `player` SET saldo = saldo + ? WHERE id = ?"
                    : "UPDATE `player` SET saldo = saldo - ? WHERE id = ?";
            try (PreparedStatement psApply = conn.prepareStatement(applyNewSql)) {
                psApply.setDouble(1, this.nominal);
                psApply.setInt(2, this.idPlayer);
                psApply.executeUpdate();
            }

            // 6. Update data tabel transaction
            String updateTxSql = "UPDATE `transaction` SET id_player = ?, id_game = ?, jenis_transaksi = ?, nominal = ?, tanggal = ? WHERE id_transaksi = ?";
            try (PreparedStatement psTx = conn.prepareStatement(updateTxSql)) {
                psTx.setInt(1, this.idPlayer);
                psTx.setInt(2, this.idGame);
                psTx.setString(3, this.jenisTransaksi);
                psTx.setDouble(4, this.nominal);
                psTx.setString(5, this.tanggal);
                psTx.setInt(6, this.idTransaksi);
                psTx.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                }
            }
            throw new DataException("Gagal mengubah transaksi: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                }
            }
        }
    }

    @Override
    public void hapus() throws DataException {
        if (this.idTransaksi <= 0) {
            throw new DataException("Pilih transaksi yang valid untuk dihapus!");
        }

        Connection conn = null;
        try {
            conn = Koneksi.getConnection();
            conn.setAutoCommit(false);

            // 1. Ambil data transaksi yang akan dihapus
            int playerId = 0;
            String jenis = "";
            double nominalTx = 0;
            String selectSql = "SELECT id_player, jenis_transaksi, nominal FROM `transaction` WHERE id_transaksi = ? FOR UPDATE";
            try (PreparedStatement psSelect = conn.prepareStatement(selectSql)) {
                psSelect.setInt(1, this.idTransaksi);
                try (ResultSet rs = psSelect.executeQuery()) {
                    if (rs.next()) {
                        playerId = rs.getInt("id_player");
                        jenis = rs.getString("jenis_transaksi");
                        nominalTx = rs.getDouble("nominal");
                    } else {
                        conn.rollback();
                        throw new DataException("Transaksi ID " + this.idTransaksi + " tidak ditemukan!");
                    }
                }
            }

            // 2. Batalkan saldo player
            String revertSql = "Deposit".equalsIgnoreCase(jenis)
                    ? "UPDATE `player` SET saldo = saldo - ? WHERE id = ?"
                    : "UPDATE `player` SET saldo = saldo + ? WHERE id = ?";
            try (PreparedStatement psRevert = conn.prepareStatement(revertSql)) {
                psRevert.setDouble(1, nominalTx);
                psRevert.setInt(2, playerId);
                psRevert.executeUpdate();
            }

            // 3. Hapus data transaksi
            String deleteSql = "DELETE FROM `transaction` WHERE id_transaksi = ?";
            try (PreparedStatement psDelete = conn.prepareStatement(deleteSql)) {
                psDelete.setInt(1, this.idTransaksi);
                psDelete.executeUpdate();
            }

            conn.commit();
        } catch (SQLException e) {
            if (conn != null) {
                try {
                    conn.rollback();
                } catch (SQLException rollbackEx) {
                }
            }
            throw new DataException("Gagal menghapus transaksi: " + e.getMessage(), e);
        } finally {
            if (conn != null) {
                try {
                    conn.setAutoCommit(true);
                    conn.close();
                } catch (SQLException closeEx) {
                }
            }
        }
    }

    @Override
    public void tampil(DefaultTableModel model) throws DataException {
        model.setRowCount(0);
        String sql = "SELECT t.id_transaksi, t.id_player, p.nama AS nama_player, "
                   + "t.id_game, g.nama_game, t.jenis_transaksi, t.nominal, t.tanggal "
                   + "FROM `transaction` t "
                   + "JOIN `player` p ON t.id_player = p.id "
                   + "JOIN `game` g ON t.id_game = g.id_game "
                   + "ORDER BY t.id_transaksi DESC";

        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("id_transaksi"),
                    rs.getInt("id_player"),
                    rs.getString("nama_player"),
                    rs.getInt("id_game"),
                    rs.getString("nama_game"),
                    rs.getString("jenis_transaksi"),
                    String.format("%.2f", rs.getDouble("nominal")),
                    rs.getString("tanggal")
                });
            }
        } catch (SQLException e) {
            throw new DataException("Gagal menampilkan data transaksi: " + e.getMessage(), e);
        }
    }

    private void validasiInput() throws DataException {
        if (idPlayer <= 0) {
            throw new DataException("Silakan pilih Player terlebih dahulu!");
        }
        if (idGame <= 0) {
            throw new DataException("Silakan pilih Game terlebih dahulu!");
        }
        if (nominal <= 0) {
            throw new DataException("Nominal transaksi harus lebih dari 0!");
        }
        if (jenisTransaksi == null || (!jenisTransaksi.equalsIgnoreCase("Deposit") && !jenisTransaksi.equalsIgnoreCase("Withdraw"))) {
            throw new DataException("Jenis transaksi harus 'Deposit' atau 'Withdraw'!");
        }
    }
}
