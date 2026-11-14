package boolbet88.view;

import boolbet88.model.Admin;
import boolbet88.model.Game;
import boolbet88.model.SlotGame;
import boolbet88.model.TableGame;
import boolbet88.util.DataException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Form CRUD Manajemen Master Data Game pada BOOLBET88.
 * Menampilkan katalog permainan Slot & Table dengan aturan permainan polimorfis.
 */
public class GameForm extends JFrame {

    private final Admin adminLogin;

    private JTextField txtIdGame;
    private JTextField txtNamaGame;
    private JComboBox<String> cmbKategori;
    private JTextField txtMinBet;
    private JTextField txtJumlahReel;
    private JTextField txtJenisMeja;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnKembali;

    private JTable tblGame;
    private DefaultTableModel tableModel;

    public GameForm(Admin adminLogin) {
        this.adminLogin = adminLogin;
        initComponents();
        syncKategoriInput();
        loadDataTabel();
    }

    private void initComponents() {
        setTitle("BOOLBET88 - Kelola Master Data Game");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1020, 640);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(24, 28, 36));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(17, 20, 26));
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("MANAJEMEN MASTER DATA PERMAINAN (GAME)");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(168, 85, 247)); // Purple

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

        // Center Content Split: Form Input (Kiri) dan JTable (Kanan)
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(new Color(24, 28, 36));

        // Panel Kiri: Form Input Game
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(340, 0));
        leftPanel.setBackground(new Color(30, 41, 59));
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                " Form Input Game ",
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

        // ID Game
        gbc.gridx = 0; gbc.gridy = 0;
        formFields.add(createLabel("ID Game (Auto):"), gbc);
        gbc.gridy = 1;
        txtIdGame = new JTextField();
        txtIdGame.setEditable(false);
        txtIdGame.setBackground(new Color(15, 23, 42));
        txtIdGame.setForeground(new Color(148, 163, 184));
        txtIdGame.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formFields.add(txtIdGame, gbc);

        // Nama Game
        gbc.gridy = 2;
        formFields.add(createLabel("Nama Game:"), gbc);
        gbc.gridy = 3;
        txtNamaGame = createTextField();
        formFields.add(txtNamaGame, gbc);

        // Kategori ComboBox (SlotGame / TableGame)
        gbc.gridy = 4;
        formFields.add(createLabel("Kategori Game:"), gbc);
        gbc.gridy = 5;
        cmbKategori = new JComboBox<>(new String[]{"SlotGame", "TableGame"});
        cmbKategori.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbKategori.setBackground(new Color(15, 23, 42));
        cmbKategori.setForeground(Color.WHITE);
        cmbKategori.addActionListener(e -> syncKategoriInput());
        formFields.add(cmbKategori, gbc);

        // Min Bet
        gbc.gridy = 6;
        formFields.add(createLabel("Minimum Bet (Rp):"), gbc);
        gbc.gridy = 7;
        txtMinBet = createTextField();
        txtMinBet.setText("1000");
        formFields.add(txtMinBet, gbc);

        // Jumlah Reel (Khusus Slot)
        gbc.gridy = 8;
        formFields.add(createLabel("Jumlah Reel (Khusus Slot):"), gbc);
        gbc.gridy = 9;
        txtJumlahReel = createTextField();
        txtJumlahReel.setText("5");
        formFields.add(txtJumlahReel, gbc);

        // Jenis Meja (Khusus Table)
        gbc.gridy = 10;
        formFields.add(createLabel("Jenis Meja (Khusus Table):"), gbc);
        gbc.gridy = 11;
        txtJenisMeja = createTextField();
        formFields.add(txtJenisMeja, gbc);

        leftPanel.add(formFields, BorderLayout.CENTER);

        // Panel Tombol Aksi
        JPanel actionPanel = new JPanel(new GridLayout(2, 2, 8, 8));
        actionPanel.setBackground(new Color(30, 41, 59));
        actionPanel.setBorder(new EmptyBorder(10, 5, 5, 5));

        btnTambah = createButton("Tambah", new Color(34, 197, 94));
        btnUbah = createButton("Ubah", new Color(234, 179, 8));
        btnHapus = createButton("Hapus", new Color(239, 68, 68));
        btnReset = createButton("Reset", new Color(100, 116, 139));

        actionPanel.add(btnTambah);
        actionPanel.add(btnUbah);
        actionPanel.add(btnHapus);
        actionPanel.add(btnReset);
        leftPanel.add(actionPanel, BorderLayout.SOUTH);

        contentPanel.add(leftPanel, BorderLayout.WEST);

        // Panel Kanan: Tabel Game
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(30, 41, 59));
        TitledBorder rightBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                " Katalog Permainan & Aturan Polimorfis ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(226, 232, 240)
        );
        rightPanel.setBorder(BorderFactory.createCompoundBorder(rightBorder, new EmptyBorder(10, 10, 10, 10)));

        String[] kolom = {"ID Game", "Nama Game", "Kategori", "Min Bet (Rp)", "Detail", "Aturan Permainan"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        tblGame = new JTable(tableModel);
        tblGame.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblGame.setRowHeight(26);
        tblGame.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblGame.getTableHeader().setBackground(new Color(15, 23, 42));
        tblGame.getTableHeader().setForeground(Color.WHITE);
        tblGame.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblGame.setBackground(new Color(30, 41, 59));
        tblGame.setForeground(Color.WHITE);
        tblGame.setGridColor(new Color(51, 65, 85));

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblGame.getColumnModel().getColumn(0).setPreferredWidth(50);
        tblGame.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblGame.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblGame);
        scrollPane.getViewport().setBackground(new Color(30, 41, 59));
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(51, 65, 85)));
        rightPanel.add(scrollPane, BorderLayout.CENTER);

        contentPanel.add(rightPanel, BorderLayout.CENTER);
        mainPanel.add(contentPanel, BorderLayout.CENTER);

        // Event Listener Aksi
        btnTambah.addActionListener(e -> aksiTambah());
        btnUbah.addActionListener(e -> aksiUbah());
        btnHapus.addActionListener(e -> aksiHapus());
        btnReset.addActionListener(e -> resetForm());

        tblGame.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                pilihBarisTabel();
            }
        });

        setContentPane(mainPanel);
    }

    private void syncKategoriInput() {
        String kategori = (String) cmbKategori.getSelectedItem();
        boolean isSlot = "SlotGame".equalsIgnoreCase(kategori);

        txtJumlahReel.setEnabled(isSlot);
        txtJumlahReel.setBackground(isSlot ? new Color(15, 23, 42) : new Color(51, 65, 85));
        if (!isSlot) {
            txtJumlahReel.setText("");
        }

        txtJenisMeja.setEnabled(!isSlot);
        txtJenisMeja.setBackground(!isSlot ? new Color(15, 23, 42) : new Color(51, 65, 85));
        if (isSlot) {
            txtJenisMeja.setText("");
        }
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

    private void loadDataTabel() {
        try {
            // Polymorphic loader melalui Game.tampil()
            Game dummy = new SlotGame();
            dummy.tampil(tableModel);
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error Load Game", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambah() {
        try {
            String nama = txtNamaGame.getText().trim();
            double minBet = parseDouble(txtMinBet.getText().trim(), "Minimum Bet");
            String kategori = (String) cmbKategori.getSelectedItem();

            if ("SlotGame".equalsIgnoreCase(kategori)) {
                int reel = parseInt(txtJumlahReel.getText().trim(), "Jumlah Reel");
                SlotGame slot = new SlotGame(0, nama, minBet, reel);
                slot.tambah();
            } else {
                String jenisMeja = txtJenisMeja.getText().trim();
                TableGame table = new TableGame(0, nama, minBet, jenisMeja);
                table.tambah();
            }

            JOptionPane.showMessageDialog(this, "Game berhasil ditambahkan ke database!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataTabel();
            resetForm();
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (txtIdGame.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih game dari tabel yang ingin diubah!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(txtIdGame.getText().trim());
            String nama = txtNamaGame.getText().trim();
            double minBet = parseDouble(txtMinBet.getText().trim(), "Minimum Bet");
            String kategori = (String) cmbKategori.getSelectedItem();

            if ("SlotGame".equalsIgnoreCase(kategori)) {
                int reel = parseInt(txtJumlahReel.getText().trim(), "Jumlah Reel");
                SlotGame slot = new SlotGame(id, nama, minBet, reel);
                slot.ubah();
            } else {
                String jenisMeja = txtJenisMeja.getText().trim();
                TableGame table = new TableGame(id, nama, minBet, jenisMeja);
                table.ubah();
            }

            JOptionPane.showMessageDialog(this, "Data game berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataTabel();
            resetForm();
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal Mengubah Game", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (txtIdGame.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Pilih game dari tabel yang ingin dihapus!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus game '" + txtNamaGame.getText().trim() + "' (ID: " + txtIdGame.getText().trim() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(txtIdGame.getText().trim());
                SlotGame g = new SlotGame();
                g.setIdGame(id);
                g.hapus(); // Memanggil Game.hapus()

                JOptionPane.showMessageDialog(this, "Game berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataTabel();
                resetForm();
            } catch (DataException e) {
                JOptionPane.showMessageDialog(this, e.getMessage(), "Penghapusan Gagal", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void pilihBarisTabel() {
        int row = tblGame.getSelectedRow();
        if (row != -1) {
            txtIdGame.setText(tableModel.getValueAt(row, 0).toString());
            txtNamaGame.setText(tableModel.getValueAt(row, 1).toString());

            String kat = tableModel.getValueAt(row, 2).toString();
            if ("Slot".equalsIgnoreCase(kat) || "SlotGame".equalsIgnoreCase(kat)) {
                cmbKategori.setSelectedItem("SlotGame");
            } else {
                cmbKategori.setSelectedItem("TableGame");
            }
            syncKategoriInput();

            txtMinBet.setText(tableModel.getValueAt(row, 3).toString());

            String detail = tableModel.getValueAt(row, 4).toString();
            if ("SlotGame".equalsIgnoreCase((String) cmbKategori.getSelectedItem())) {
                // contoh format: "6 Reel" -> ambil angka 6
                String reelStr = detail.replaceAll("[^0-9]", "");
                txtJumlahReel.setText(reelStr.isEmpty() ? "5" : reelStr);
                txtJenisMeja.setText("");
            } else {
                // contoh format: "Meja Poker" -> ambil Poker
                String mejaStr = detail.replace("Meja", "").trim();
                txtJenisMeja.setText(mejaStr);
                txtJumlahReel.setText("");
            }
        }
    }

    private void resetForm() {
        txtIdGame.setText("");
        txtNamaGame.setText("");
        cmbKategori.setSelectedIndex(0);
        txtMinBet.setText("1000");
        txtJumlahReel.setText("5");
        txtJenisMeja.setText("");
        syncKategoriInput();
        tblGame.clearSelection();
        txtNamaGame.requestFocusInWindow();
    }

    private double parseDouble(String str, String fieldName) throws DataException {
        try {
            return Double.parseDouble(str.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new DataException("Input " + fieldName + " harus berupa angka yang valid!");
        }
    }

    private int parseInt(String str, String fieldName) throws DataException {
        try {
            return Integer.parseInt(str);
        } catch (NumberFormatException e) {
            throw new DataException("Input " + fieldName + " harus berupa bilangan bulat!");
        }
    }

    private void kembaliKeMenu() {
        new MainMenu(adminLogin).setVisible(true);
        this.dispose();
    }
}
