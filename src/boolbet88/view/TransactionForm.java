package boolbet88.view;

import boolbet88.model.Admin;
import boolbet88.model.Transaction;
import boolbet88.util.DataException;
import boolbet88.util.Koneksi;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.text.SimpleDateFormat;
import java.util.Date;

/**
 * Form CRUD Manajemen Transaksi Keuangan (Deposit / Withdraw) pada BOOLBET88.
 * Mengintegrasikan transaksi JDBC untuk sinkronisasi saldo pemain secara real-time.
 */
public class TransactionForm extends JFrame {

    private final Admin adminLogin;

    private JTextField txtIdTransaksi;
    private JComboBox<String> cmbPlayer;
    private JComboBox<String> cmbGame;
    private JComboBox<String> cmbJenisTransaksi;
    private JTextField txtNominal;
    private JTextField txtTanggal;

    private JButton btnSimpan;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnKembali;

    private JTable tblTransaksi;
    private DefaultTableModel tableModel;

    public TransactionForm(Admin adminLogin) {
        this.adminLogin = adminLogin;
        initComponents();
        loadComboData();
        loadDataTabel();
    }

    private void initComponents() {
        setTitle("BOOLBET88 - Kelola Master Data Transaksi");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1080, 680);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(24, 28, 36));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(17, 20, 26));
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("MANAJEMEN MASTER DATA TRANSAKSI (DEPOSIT & WITHDRAW)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(34, 197, 94)); // Emerald Green

        btnKembali = new JButton("Kembali ke Menu");
        btnKembali.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnKembali.setBackground(new Color(71, 85, 105));
        btnKembali.setForeground(Color.WHITE);
        btnKembali.setFocusPainted(false);
        btnKembali.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnKembali.addActionListener(e -> kembaliKeMenu());

        headerPanel.add(lblTitle, BorderLayout.WEST);
        headerPanel.add(btnKembali, BorderLayout.EAST);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Center Content
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(new Color(24, 28, 36));

        // Panel Kiri: Form Input Transaksi
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(380, 0));
        leftPanel.setBackground(new Color(30, 41, 59));
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                " Form Input Transaksi ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(226, 232, 240)
        );
        leftPanel.setBorder(BorderFactory.createCompoundBorder(titledBorder, new EmptyBorder(12, 12, 12, 12)));

        JPanel formFields = new JPanel(new GridBagLayout());
        formFields.setBackground(new Color(30, 41, 59));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.weightx = 1.0;

        // ID Transaksi
        gbc.gridx = 0; gbc.gridy = 0;
        formFields.add(createLabel("ID Transaksi (Auto):"), gbc);
        gbc.gridy = 1;
        txtIdTransaksi = new JTextField();
        txtIdTransaksi.setEditable(false);
        txtIdTransaksi.setBackground(new Color(15, 23, 42));
        txtIdTransaksi.setForeground(new Color(148, 163, 184));
        txtIdTransaksi.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formFields.add(txtIdTransaksi, gbc);

        // Player ComboBox
        gbc.gridy = 2;
        formFields.add(createLabel("Pilih Player:"), gbc);
        gbc.gridy = 3;
        cmbPlayer = new JComboBox<>();
        cmbPlayer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbPlayer.setBackground(new Color(15, 23, 42));
        cmbPlayer.setForeground(Color.WHITE);
        formFields.add(cmbPlayer, gbc);

        // Game ComboBox
        gbc.gridy = 4;
        formFields.add(createLabel("Pilih Game Terkait:"), gbc);
        gbc.gridy = 5;
        cmbGame = new JComboBox<>();
        cmbGame.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        cmbGame.setBackground(new Color(15, 23, 42));
        cmbGame.setForeground(Color.WHITE);
        formFields.add(cmbGame, gbc);

        // Jenis Transaksi
        gbc.gridy = 6;
        formFields.add(createLabel("Jenis Transaksi:"), gbc);
        gbc.gridy = 7;
        cmbJenisTransaksi = new JComboBox<>(new String[]{"Deposit", "Withdraw"});
        cmbJenisTransaksi.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbJenisTransaksi.setBackground(new Color(15, 23, 42));
        cmbJenisTransaksi.setForeground(Color.WHITE);
        formFields.add(cmbJenisTransaksi, gbc);

        // Nominal
        gbc.gridy = 8;
        formFields.add(createLabel("Nominal (Rp):"), gbc);
        gbc.gridy = 9;
        txtNominal = createTextField();
        txtNominal.setText("100000");
        formFields.add(txtNominal, gbc);

        // Tanggal
        gbc.gridy = 10;
        formFields.add(createLabel("Waktu Transaksi (YYYY-MM-DD HH:mm:ss):"), gbc);
        gbc.gridy = 11;
        txtTanggal = createTextField();
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        formFields.add(txtTanggal, gbc);

        leftPanel.add(formFields, BorderLayout.CENTER);

        // Action Buttons
        JPanel actionPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        actionPanel.setBackground(new Color(30, 41, 59));
        actionPanel.setBorder(new EmptyBorder(10, 5, 5, 5));

        btnSimpan = createButton("Simpan", new Color(34, 197, 94));
        btnUbah = createButton("Ubah", new Color(234, 179, 8));
        btnHapus = createButton("Hapus", new Color(239, 68, 68));
        btnReset = createButton("Reset", new Color(100, 116, 139));

        actionPanel.add(btnSimpan);
        actionPanel.add(btnUbah);
        actionPanel.add(btnHapus);
        actionPanel.add(btnReset);
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        contentPanel.add(leftPanel, BorderLayout.WEST);

        // Panel Kanan: Tabel Riwayat Transaksi
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(30, 41, 59));
        TitledBorder rightBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                " Riwayat Transaksi Database (JOIN Table) ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(226, 232, 240)
        );
        rightPanel.setBorder(BorderFactory.createCompoundBorder(rightBorder, new EmptyBorder(10, 10, 10, 10)));

        String[] kolom = {"ID", "ID Ply", "Nama Player", "ID Gm", "Nama Game", "Jenis", "Nominal (Rp)", "Tanggal"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblTransaksi = new JTable(tableModel);
        tblTransaksi.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblTransaksi.setRowHeight(26);
        tblTransaksi.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblTransaksi.getTableHeader().setBackground(new Color(15, 23, 42));
        tblTransaksi.getTableHeader().setForeground(Color.WHITE);
        tblTransaksi.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblTransaksi.setBackground(new Color(30, 41, 59));
        tblTransaksi.setForeground(Color.WHITE);
        tblTransaksi.setGridColor(new Color(51, 65, 85));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblTransaksi.getColumnModel().getColumn(0).setPreferredWidth(45);
        tblTransaksi.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblTransaksi.getColumnModel().getColumn(1).setPreferredWidth(45);
        tblTransaksi.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        tblTransaksi.getColumnModel().getColumn(3).setPreferredWidth(45);
        tblTransaksi.getColumnModel().getColumn(3).setCellRenderer(centerRenderer);
        tblTransaksi.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblTransaksi);
        scrollPane.getViewport().setBackground(new Color(30, 41, 59));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(rightPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Event Listener Aksi
        btnSimpan.addActionListener(e -> aksiSimpan());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());

        tblTransaksi.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihBarisTabel();
            }
        });

        setContentPane(mainPanel);
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 12));
        label.setForeground(new Color(226, 232, 240));
        return label;
    }

    private JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        tf.setBackground(new Color(15, 23, 42));
        tf.setForeground(Color.WHITE);
        tf.setCaretColor(Color.WHITE);
        tf.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        return tf;
    }

    private JButton createButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFocusPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    public void loadComboData() {
        // 1. Load Player ComboBox dengan Saldo Terkini
        cmbPlayer.removeAllItems();
        String sqlPlayer = "SELECT id, nama, saldo, status_akun FROM `player` ORDER BY id ASC";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlPlayer);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String nama = rs.getString("nama");
                double saldo = rs.getDouble("saldo");
                String status = rs.getString("status_akun");
                String item = id + " - " + nama + " (Saldo: Rp " + String.format("%,.0f", saldo) + ") [" + status + "]";
                cmbPlayer.addItem(item);
            }
        } catch (DataException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar player: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }

        // 2. Load Game ComboBox
        cmbGame.removeAllItems();
        String sqlGame = "SELECT id_game, nama_game, kategori FROM `game` ORDER BY id_game ASC";
        try (Connection conn = Koneksi.getConnection();
             PreparedStatement ps = conn.prepareStatement(sqlGame);
             ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                int id = rs.getInt("id_game");
                String nama = rs.getString("nama_game");
                String kategori = rs.getString("kategori");
                String item = id + " - " + nama + " [" + kategori + "]";
                cmbGame.addItem(item);
            }
        } catch (DataException | SQLException e) {
            JOptionPane.showMessageDialog(this, "Gagal memuat daftar game: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void loadDataTabel() {
        try {
            Transaction tx = new Transaction();
            tx.tampil(tableModel);
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error Load Transaksi", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int extractIdFromCombo(JComboBox<String> combo) throws DataException {
        String selected = (String) combo.getSelectedItem();
        if (selected == null || selected.trim().isEmpty()) {
            throw new DataException("Pilihan tidak valid!");
        }
        try {
            String[] parts = selected.split(" - ");
            return Integer.parseInt(parts[0].trim());
        } catch (Exception e) {
            throw new DataException("Gagal membaca ID dari pilihan dropdown!");
        }
    }

    private void aksiSimpan() {
        try {
            int idPly = extractIdFromCombo(cmbPlayer);
            int idGm = extractIdFromCombo(cmbGame);
            String jenis = (String) cmbJenisTransaksi.getSelectedItem();
            double nominal = parseNominal(txtNominal.getText().trim());
            String tgl = txtTanggal.getText().trim();

            Transaction tx = new Transaction(0, idPly, idGm, jenis, nominal, tgl);
            tx.tambah();

            JOptionPane.showMessageDialog(this, "Transaksi berhasil disimpan dan saldo player telah disinkronkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataTabel();
            loadComboData(); // Refresh saldo player pada ComboBox
            resetForm();
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal Menyimpan Transaksi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (txtIdTransaksi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel yang ingin diubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int idTx = Integer.parseInt(txtIdTransaksi.getText().trim());
            int idPly = extractIdFromCombo(cmbPlayer);
            int idGm = extractIdFromCombo(cmbGame);
            String jenis = (String) cmbJenisTransaksi.getSelectedItem();
            double nominal = parseNominal(txtNominal.getText().trim());
            String tgl = txtTanggal.getText().trim();

            Transaction tx = new Transaction(idTx, idPly, idGm, jenis, nominal, tgl);
            tx.ubah();

            JOptionPane.showMessageDialog(this, "Data transaksi berhasil diperbarui dan saldo disesuaikan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataTabel();
            loadComboData();
            resetForm();
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal Mengubah Transaksi", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (txtIdTransaksi.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih transaksi dari tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus transaksi ID " + txtIdTransaksi.getText().trim() + "?\n"
                        + "Saldo player terkait akan dikembalikan secara otomatis.",
                "Konfirmasi Hapus Transaksi",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int idTx = Integer.parseInt(txtIdTransaksi.getText().trim());
                Transaction tx = new Transaction();
                tx.setIdTransaksi(idTx);
                tx.hapus();

                JOptionPane.showMessageDialog(this, "Transaksi berhasil dihapus dan saldo telah dipulihkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataTabel();
                loadComboData();
                resetForm();
            } catch (DataException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal Menghapus Transaksi", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void pilihBarisTabel() {
        int row = tblTransaksi.getSelectedRow();
        if (row != -1) {
            txtIdTransaksi.setText(tableModel.getValueAt(row, 0).toString());

            String idPly = tableModel.getValueAt(row, 1).toString();
            selectComboById(cmbPlayer, idPly);

            String idGm = tableModel.getValueAt(row, 3).toString();
            selectComboById(cmbGame, idGm);

            cmbJenisTransaksi.setSelectedItem(tableModel.getValueAt(row, 5).toString());
            txtNominal.setText(tableModel.getValueAt(row, 6).toString());
            txtTanggal.setText(tableModel.getValueAt(row, 7).toString());
        }
    }

    private void selectComboById(JComboBox<String> combo, String id) {
        for (int i = 0; i < combo.getItemCount(); i++) {
            String item = combo.getItemAt(i);
            if (item.startsWith(id + " - ")) {
                combo.setSelectedIndex(i);
                return;
            }
        }
    }

    private void resetForm() {
        txtIdTransaksi.setText("");
        if (cmbPlayer.getItemCount() > 0) cmbPlayer.setSelectedIndex(0);
        if (cmbGame.getItemCount() > 0) cmbGame.setSelectedIndex(0);
        cmbJenisTransaksi.setSelectedIndex(0);
        txtNominal.setText("100000");
        txtTanggal.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()));
        tblTransaksi.clearSelection();
    }

    private double parseNominal(String str) throws DataException {
        try {
            return Double.parseDouble(str.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new DataException("Nominal harus berupa angka yang valid!");
        }
    }

    private void kembaliKeMenu() {
        new MainMenu(adminLogin).setVisible(true);
        this.dispose();
    }
}
