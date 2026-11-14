package boolbet88.view;

import boolbet88.model.Admin;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Dashboard Utama Back-Office BOOLBET88.
 * Menampilkan informasi identitas Admin serta navigasi ke modul CRUD Player, Game, dan Transaksi.
 */
public class MainMenu extends JFrame {

    private final Admin adminLogin;

    public MainMenu(Admin adminLogin) {
        this.adminLogin = adminLogin;
        initComponents();
    }

    private void initComponents() {
        setTitle("BOOLBET88 - Dashboard Database & Back-Office");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(780, 520);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(24, 28, 36));

        // Header Panel
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(17, 20, 26));
        headerPanel.setBorder(new EmptyBorder(20, 30, 20, 30));

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 0, 4));
        titlePanel.setBackground(new Color(17, 20, 26));

        JLabel lblTitle = new JLabel("BOOLBET88 DASHBOARD");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));
        lblTitle.setForeground(new Color(234, 179, 8)); // Gold

        // Pemanggilan polymorphic getRole() pada objek Admin
        String adminInfo = "Selamat datang, " + (adminLogin != null ? adminLogin.getNama() : "Admin")
                + " | Peran: " + (adminLogin != null ? adminLogin.getRole() : "Admin Database");
        JLabel lblAdminInfo = new JLabel(adminInfo);
        lblAdminInfo.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblAdminInfo.setForeground(new Color(148, 163, 184));

        titlePanel.add(lblTitle);
        titlePanel.add(lblAdminInfo);
        headerPanel.add(titlePanel, BorderLayout.WEST);

        JButton btnLogoutHeader = new JButton("Logout");
        btnLogoutHeader.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnLogoutHeader.setBackground(new Color(225, 29, 72)); // Rose / Red
        btnLogoutHeader.setForeground(Color.WHITE);
        btnLogoutHeader.setFocusPainted(false);
        btnLogoutHeader.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnLogoutHeader.addActionListener(e -> logout());
        headerPanel.add(btnLogoutHeader, BorderLayout.EAST);

        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Menu Cards Panel (Grid 1 row, 3 columns)
        JPanel menuPanel = new JPanel(new GridLayout(1, 3, 20, 0));
        menuPanel.setBackground(new Color(24, 28, 36));
        menuPanel.setBorder(new EmptyBorder(40, 30, 40, 30));

        // Card 1: Master Data Player
        menuPanel.add(createMenuCard(
                "Master Player",
                "Kelola data pemain, saldo akun, serta status akun (Aktif / Suspend).",
                new Color(14, 165, 233), // Sky Blue
                e -> {
                    new PlayerForm(adminLogin).setVisible(true);
                    this.dispose();
                }
        ));

        // Card 2: Master Data Game
        menuPanel.add(createMenuCard(
                "Master Game",
                "Kelola katalog game Slot & Table Casino, batas minimum bet, dan aturan main.",
                new Color(168, 85, 247), // Purple
                e -> {
                    new GameForm(adminLogin).setVisible(true);
                    this.dispose();
                }
        ));

        // Card 3: Master Data Transaksi
        menuPanel.add(createMenuCard(
                "Master Transaksi",
                "Kelola & audit transaksi Deposit/Withdraw dengan sinkronisasi saldo otomatis.",
                new Color(34, 197, 94), // Green
                e -> {
                    new TransactionForm(adminLogin).setVisible(true);
                    this.dispose();
                }
        ));

        mainPanel.add(menuPanel, BorderLayout.CENTER);

        // Footer Panel
        JPanel footerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        footerPanel.setBackground(new Color(17, 20, 26));
        footerPanel.setBorder(new EmptyBorder(10, 0, 10, 0));

        JLabel lblFooter = new JLabel("BOOLBET88 © Back-Office Database Management System (Java OOP + Swing + MySQL)");
        lblFooter.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblFooter.setForeground(new Color(100, 116, 139));
        footerPanel.add(lblFooter);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    private JPanel createMenuCard(String title, String desc, Color accentColor, java.awt.event.ActionListener action) {
        JPanel card = new JPanel(new BorderLayout(0, 15));
        card.setBackground(new Color(30, 41, 59));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(accentColor, 2, true),
                BorderFactory.createEmptyBorder(25, 20, 25, 20)
        ));

        JLabel lblCardTitle = new JLabel(title, SwingConstants.CENTER);
        lblCardTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        lblCardTitle.setForeground(accentColor);

        JTextArea txtDesc = new JTextArea(desc);
        txtDesc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        txtDesc.setForeground(new Color(226, 232, 240));
        txtDesc.setBackground(new Color(30, 41, 59));
        txtDesc.setWrapStyleWord(true);
        txtDesc.setLineWrap(true);
        txtDesc.setEditable(false);
        txtDesc.setFocusable(false);

        JButton btnOpen = new JButton("Buka Modul");
        btnOpen.setFont(new Font("Segoe UI", Font.BOLD, 12));
        btnOpen.setBackground(accentColor);
        btnOpen.setForeground(Color.WHITE);
        btnOpen.setFocusPainted(false);
        btnOpen.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btnOpen.setPreferredSize(new Dimension(100, 36));
        btnOpen.addActionListener(action);

        card.add(lblCardTitle, BorderLayout.NORTH);
        card.add(txtDesc, BorderLayout.CENTER);
        card.add(btnOpen, BorderLayout.SOUTH);

        return card;
    }

    private void logout() {
        int confirm = JOptionPane.showConfirmDialog(
                this,
                "Apakah Anda yakin ingin logout dari sistem BOOLBET88?",
                "Konfirmasi Logout",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE
        );

        if (confirm == JOptionPane.YES_OPTION) {
            new LoginForm().setVisible(true);
            this.dispose();
        }
    }
}
