package boolbet88.view;

import boolbet88.model.Admin;
import boolbet88.model.Player;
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
 * Form CRUD Manajemen Master Data Player pada BOOLBET88.
 */
public class PlayerForm extends JFrame {

    private final Admin adminLogin;

    private JTextField txtId;
    private JTextField txtNama;
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JTextField txtSaldo;
    private JComboBox<String> cmbStatusAkun;

    private JButton btnTambah;
    private JButton btnUbah;
    private JButton btnHapus;
    private JButton btnReset;
    private JButton btnKembali;

    private JTable tblPlayer;
    private DefaultTableModel tableModel;

    public PlayerForm(Admin adminLogin) {
        this.adminLogin = adminLogin;
        initComponents();
        loadDataTabel();
    }

    private void initComponents() {
        setTitle("BOOLBET88 - Kelola Master Data Player");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(980, 640);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(new Color(24, 28, 36));
        mainPanel.setBorder(new EmptyBorder(15, 20, 15, 20));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(17, 20, 26));
        headerPanel.setBorder(new EmptyBorder(12, 20, 12, 20));

        JLabel lblTitle = new JLabel("MANAJEMEN MASTER DATA PLAYER");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblTitle.setForeground(new Color(14, 165, 233)); // Sky Blue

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

        // Center Content Split: Kiri Form Input, Kanan JTable
        JPanel contentPanel = new JPanel(new BorderLayout(15, 15));
        contentPanel.setBackground(new Color(24, 28, 36));

        // Panel Kiri: Form Input
        JPanel leftPanel = new JPanel(new BorderLayout());
        leftPanel.setPreferredSize(new Dimension(340, 0));
        leftPanel.setBackground(new Color(30, 41, 59));
        TitledBorder titledBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                " Form Input Player ",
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

        // ID Player
        gbc.gridx = 0; gbc.gridy = 0;
        formFields.add(createLabel("ID Player (Auto):"), gbc);
        gbc.gridy = 1;
        txtId = new JTextField();
        txtId.setEditable(false);
        txtId.setBackground(new Color(15, 23, 42));
        txtId.setForeground(new Color(148, 163, 184));
        txtId.setFont(new Font("Segoe UI", Font.BOLD, 12));
        formFields.add(txtId, gbc);

        // Nama Lengkap
        gbc.gridy = 2;
        formFields.add(createLabel("Nama Lengkap:"), gbc);
        gbc.gridy = 3;
        txtNama = createTextField();
        formFields.add(txtNama, gbc);

        // Username
        gbc.gridy = 4;
        formFields.add(createLabel("Username Akun:"), gbc);
        gbc.gridy = 5;
        txtUsername = createTextField();
        formFields.add(txtUsername, gbc);

        // Password
        gbc.gridy = 6;
        formFields.add(createLabel("Password:"), gbc);
        gbc.gridy = 7;
        txtPassword = new JPasswordField();
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        txtPassword.setBackground(new Color(15, 23, 42));
        txtPassword.setForeground(Color.WHITE);
        txtPassword.setCaretColor(Color.WHITE);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                BorderFactory.createEmptyBorder(5, 8, 5, 8)
        ));
        formFields.add(txtPassword, gbc);

        // Saldo
        gbc.gridy = 8;
        formFields.add(createLabel("Saldo Awal (Rp):"), gbc);
        gbc.gridy = 9;
        txtSaldo = createTextField();
        txtSaldo.setText("0");
        formFields.add(txtSaldo, gbc);

        // Status Akun
        gbc.gridy = 10;
        formFields.add(createLabel("Status Akun:"), gbc);
        gbc.gridy = 11;
        cmbStatusAkun = new JComboBox<>(new String[]{"Aktif", "Suspend"});
        cmbStatusAkun.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        cmbStatusAkun.setBackground(new Color(15, 23, 42));
        cmbStatusAkun.setForeground(Color.WHITE);
        formFields.add(cmbStatusAkun, gbc);

        leftPanel.add(formFields, BorderLayout.CENTER);

        // Tombol Aksi CRUD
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

        // Panel Kanan: Tabel Player
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setBackground(new Color(30, 41, 59));
        TitledBorder rightBorder = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(51, 65, 85), 1),
                " Data Player Terdaftar ",
                TitledBorder.LEFT,
                TitledBorder.TOP,
                new Font("Segoe UI", Font.BOLD, 13),
                new Color(226, 232, 240)
        );
        rightPanel.setBorder(BorderFactory.createCompoundBorder(rightBorder, new EmptyBorder(10, 10, 10, 10)));

        String[] kolom = {"ID", "Nama", "Username", "Password", "Saldo (Rp)", "Status", "Role / Status"};
        tableModel = new DefaultTableModel(kolom, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Cell read-only di JTable
            }
        };

        tblPlayer = new JTable(tableModel);
        tblPlayer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        tblPlayer.setRowHeight(26);
        tblPlayer.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 12));
        tblPlayer.getTableHeader().setBackground(new Color(15, 23, 42));
        tblPlayer.getTableHeader().setForeground(Color.WHITE);
        tblPlayer.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tblPlayer.setBackground(new Color(30, 41, 59));
        tblPlayer.setForeground(Color.WHITE);
        tblPlayer.setGridColor(new Color(51, 65, 85));

        // Format perataan kolom
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        tblPlayer.getColumnModel().getColumn(0).setPreferredWidth(40);
        tblPlayer.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        tblPlayer.getColumnModel().getColumn(5).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(tblPlayer);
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

        tblPlayer.addMouseListener(new MouseAdapter() {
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

    private void loadDataTabel() {
        try {
            Player p = new Player();
            p.tampil(tableModel);
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Error Load Data", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void aksiTambah() {
        try {
            double saldo = parseSaldo(txtSaldo.getText().trim());
            Player player = new Player(
                    0,
                    txtNama.getText().trim(),
                    txtUsername.getText().trim(),
                    new String(txtPassword.getPassword()).trim(),
                    saldo,
                    (String) cmbStatusAkun.getSelectedItem()
            );

            player.tambah();
            JOptionPane.showMessageDialog(this, "Data player berhasil ditambahkan!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataTabel();
            resetForm();
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Validasi Gagal", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiUbah() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih data player dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        try {
            int id = Integer.parseInt(txtId.getText().trim());
            double saldo = parseSaldo(txtSaldo.getText().trim());

            Player player = new Player(
                    id,
                    txtNama.getText().trim(),
                    txtUsername.getText().trim(),
                    new String(txtPassword.getPassword()).trim(),
                    saldo,
                    (String) cmbStatusAkun.getSelectedItem()
            );

            player.ubah();
            JOptionPane.showMessageDialog(this, "Data player berhasil diperbarui!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
            loadDataTabel();
            resetForm();
        } catch (DataException e) {
            JOptionPane.showMessageDialog(this, e.getMessage(), "Gagal Mengubah", JOptionPane.WARNING_MESSAGE);
        }
    }

    private void aksiHapus() {
        if (txtId.getText().trim().isEmpty()) {
            JOptionPane.showMessageDialog(this, "Silakan pilih data player dari tabel terlebih dahulu!", "Peringatan", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int konfirmasi = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin menghapus data player '" + txtNama.getText().trim() + "' (ID: " + txtId.getText().trim() + ")?",
                "Konfirmasi Hapus",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE
        );

        if (konfirmasi == JOptionPane.YES_OPTION) {
            try {
                int id = Integer.parseInt(txtId.getText().trim());
                Player player = new Player();
                player.setId(id);
                player.hapus();

                JOptionPane.showMessageDialog(this, "Data player berhasil dihapus!", "Sukses", JOptionPane.INFORMATION_MESSAGE);
                loadDataTabel();
                resetForm();
            } catch (DataException e) {
                // Menangani penolakan penghapusan jika player memiliki riwayat transaksi
                JOptionPane.showMessageDialog(this, e.getMessage(), "Penghapusan Ditolak", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void pilihBarisTabel() {
        int row = tblPlayer.getSelectedRow();
        if (row != -1) {
            txtId.setText(tableModel.getValueAt(row, 0).toString());
            txtNama.setText(tableModel.getValueAt(row, 1).toString());
            txtUsername.setText(tableModel.getValueAt(row, 2).toString());
            txtPassword.setText(tableModel.getValueAt(row, 3).toString());
            txtSaldo.setText(tableModel.getValueAt(row, 4).toString());
            cmbStatusAkun.setSelectedItem(tableModel.getValueAt(row, 5).toString());
        }
    }

    private void resetForm() {
        txtId.setText("");
        txtNama.setText("");
        txtUsername.setText("");
        txtPassword.setText("");
        txtSaldo.setText("0");
        cmbStatusAkun.setSelectedIndex(0);
        tblPlayer.clearSelection();
        txtNama.requestFocusInWindow();
    }

    private double parseSaldo(String str) throws DataException {
        try {
            return Double.parseDouble(str.replace(",", "."));
        } catch (NumberFormatException e) {
            throw new DataException("Format saldo tidak valid! Masukkan angka riil yang benar.");
        }
    }

    private void kembaliKeMenu() {
        new MainMenu(adminLogin).setVisible(true);
        this.dispose();
    }
}
