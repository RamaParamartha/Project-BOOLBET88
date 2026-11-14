package boolbet88.view;

import boolbet88.model.Admin;
import boolbet88.util.DataException;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.ActionEvent;

/**
 * Form Autentikasi Admin Database BOOLBET88.
 * Berisi method main() sebagai entry point aplikasi desktop.
 */
public class LoginForm extends JFrame {

    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnBatal;

    public LoginForm() {
        initComponents();
    }

    private void initComponents() {
        setTitle("BOOLBET88 - Admin Database Authentication");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(460, 480);
        setLocationRelativeTo(null);
        setResizable(false);

        // Container Utama
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(24, 28, 36));

        // Header Panel (Branding)
        JPanel headerPanel = new JPanel(new GridLayout(3, 1, 0, 4));
        headerPanel.setBackground(new Color(17, 20, 26));
        headerPanel.setBorder(new EmptyBorder(25, 20, 20, 20));

        JLabel lblLogo = new JLabel("BOOLBET88", SwingConstants.CENTER);
        lblLogo.setFont(new Font("Segoe UI", Font.BOLD, 28));
        lblLogo.setForeground(new Color(234, 179, 8)); // Warna Emas / Gold

        JLabel lblSubtitle = new JLabel("Database & Back-Office Management", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        lblSubtitle.setForeground(new Color(203, 213, 225));

        JLabel lblDeskripsi = new JLabel("Simulasi Sistem Administrasi Gaming Terpadu", SwingConstants.CENTER);
        lblDeskripsi.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        lblDeskripsi.setForeground(new Color(148, 163, 184));

        headerPanel.add(lblLogo);
        headerPanel.add(lblSubtitle);
        headerPanel.add(lblDeskripsi);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Panel
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(new Color(24, 28, 36));
        formPanel.setBorder(new EmptyBorder(25, 35, 20, 35));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);

        // Label & Input Username
        gbc.gridx = 0;
        gbc.gridy = 0;
        JLabel lblUser = new JLabel("Username Admin:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblUser.setForeground(new Color(241, 245, 249));
        formPanel.add(lblUser, gbc);

        gbc.gridy = 1;
        txtUsername = new JTextField(18);
        txtUsername.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtUsername.setPreferredSize(new Dimension(320, 36));
        txtUsername.setBackground(new Color(30, 41, 59));
        txtUsername.setForeground(Color.WHITE);
        txtUsername.setCaretColor(Color.WHITE);
        txtUsername.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        formPanel.add(txtUsername, gbc);

        // Label & Input Password
        gbc.gridy = 2;
        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lblPass.setForeground(new Color(241, 245, 249));
        formPanel.add(lblPass, gbc);

        gbc.gridy = 3;
        txtPassword = new JPasswordField(18);
        txtPassword.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        txtPassword.setPreferredSize(new Dimension(320, 36));
        txtPassword.setBackground(new Color(30, 41, 59));
        txtPassword.setForeground(Color.WHITE);
        txtPassword.setCaretColor(Color.WHITE);
        txtPassword.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(71, 85, 105), 1),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));
        formPanel.add(txtPassword, gbc);

        // Petunjuk Login Default
        gbc.gridy = 4;
        JLabel lblHint = new JLabel("Akun Default: admin / admin123", SwingConstants.CENTER);
        lblHint.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblHint.setForeground(new Color(148, 163, 184));
        formPanel.add(lblHint, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Footer / Button Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 20));
        buttonPanel.setBackground(new Color(24, 28, 36));

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnLogin.setPreferredSize(new Dimension(130, 38));
        btnLogin.setBackground(new Color(234, 179, 8)); // Gold
        btnLogin.setForeground(new Color(15, 23, 42));
        btnLogin.setFocusPainted(false);
        btnLogin.setCursor(new Cursor(Cursor.HAND_CURSOR));

        btnBatal = new JButton("Batal");
        btnBatal.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btnBatal.setPreferredSize(new Dimension(130, 38));
        btnBatal.setBackground(new Color(71, 85, 105)); // Slate
        btnBatal.setForeground(Color.WHITE);
        btnBatal.setFocusPainted(false);
        btnBatal.setCursor(new Cursor(Cursor.HAND_CURSOR));

        buttonPanel.add(btnLogin);
        buttonPanel.add(btnBatal);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        // Event Listeners
        btnLogin.addActionListener(this::aksiLogin);
        btnBatal.addActionListener(e -> System.exit(0));

        // Submit form on Enter key in password field
        txtPassword.addActionListener(this::aksiLogin);
        txtUsername.addActionListener(e -> txtPassword.requestFocusInWindow());

        setContentPane(mainPanel);
    }

    private void aksiLogin(ActionEvent e) {
        String username = txtUsername.getText().trim();
        String password = new String(txtPassword.getPassword()).trim();

        Admin admin = new Admin();
        admin.setUsername(username);
        admin.setPassword(password);

        try {
            if (admin.login()) {
                JOptionPane.showMessageDialog(this,
                        "Autentikasi berhasil!\nSelamat datang, " + admin.getNama() + " (" + admin.getRole() + ")",
                        "Login Sukses",
                        JOptionPane.INFORMATION_MESSAGE);

                // Membuka MainMenu dengan admin yang sedang login
                new MainMenu(admin).setVisible(true);
                this.dispose();
            }
        } catch (DataException ex) {
            JOptionPane.showMessageDialog(this,
                    ex.getMessage(),
                    "Peringatan Login",
                    JOptionPane.WARNING_MESSAGE);
            txtPassword.setText("");
            txtPassword.requestFocusInWindow();
        }
    }

    public static void main(String[] args) {
        try {
            for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                if ("Nimbus".equals(info.getName())) {
                    UIManager.setLookAndFeel(info.getClassName());
                    break;
                }
            }
        } catch (Exception ignored) {
        }

        SwingUtilities.invokeLater(() -> {
            LoginForm form = new LoginForm();
            form.setVisible(true);
        });
    }
}
