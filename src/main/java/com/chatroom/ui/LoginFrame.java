package com.chatroom.ui;

import com.chatroom.models.User;
import com.chatroom.services.AuthService;
import com.chatroom.websocket.WebSocketManager;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import javax.swing.ImageIcon;
import java.awt.Image;


public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JTextField phoneField;
    private JButton loginButton;
    private JButton registerButton;
    private JLabel messageLabel;
    private JLabel phoneLabel;
    private JPanel mainPanel;
    private boolean isRegisterMode = false;

    // Palette de couleurs
    private static final Color COLOR_PURPLE_BG = new Color(125, 121, 154); // #7d799a
    private static final Color COLOR_PINK_ACCENT = new Color(255, 145, 145); // Rose corail
    private static final Color COLOR_WHITE = Color.WHITE;

    public LoginFrame() {
        setTitle("Chattie - Connexion");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(null);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(COLOR_PURPLE_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(30, 40, 30, 40));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JLabel titleLabel;

        try {
            ImageIcon originalIcon = new ImageIcon(getClass().getResource("/images/logo-removebg-preview.png"));
            Image scaledImage = originalIcon.getImage().getScaledInstance(150, 150, Image.SCALE_SMOOTH);
            titleLabel = new JLabel(new ImageIcon(scaledImage), SwingConstants.CENTER);
        } catch (Exception e) {
            titleLabel = new JLabel("Chattie", SwingConstants.CENTER);
            titleLabel.setFont(new Font("Brush Script MT", Font.ITALIC, 48));
            titleLabel.setForeground(Color.WHITE);
        }

        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(0, 10, 30, 10);
        mainPanel.add(titleLabel, gbc);


        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = 1;

        // Username
        JLabel usernameLabel = new JLabel("Nom d'utilisateur");
        usernameLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        usernameLabel.setForeground(COLOR_WHITE);
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(usernameLabel, gbc);

        usernameField = createStyledTextField();
        gbc.gridx = 1;
        mainPanel.add(usernameField, gbc);

        // Phone
        phoneLabel = new JLabel("Téléphone");
        phoneLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        phoneLabel.setForeground(COLOR_WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        phoneLabel.setVisible(false);
        mainPanel.add(phoneLabel, gbc);

        phoneField = createStyledTextField();
        gbc.gridx = 1;
        phoneField.setVisible(false);
        mainPanel.add(phoneField, gbc);

        // Password
        JLabel passwordLabel = new JLabel("Mot de passe");
        passwordLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        passwordLabel.setForeground(COLOR_WHITE);
        gbc.gridx = 0;
        gbc.gridy = 3;
        mainPanel.add(passwordLabel, gbc);

        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        passwordField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_WHITE, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        gbc.gridx = 1;
        mainPanel.add(passwordField, gbc);

        // Message Label
        messageLabel = new JLabel("", SwingConstants.CENTER);
        messageLabel.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        messageLabel.setForeground(new Color(255, 200, 200));
        gbc.gridx = 0;
        gbc.gridy = 4;
        gbc.gridwidth = 2;
        mainPanel.add(messageLabel, gbc);

        // Buttons Panel
        JPanel btnPanel = new JPanel(new GridLayout(1, 2, 15, 0));
        btnPanel.setOpaque(false);

        loginButton = createStyledButton("Connexion", COLOR_PINK_ACCENT);
        loginButton.addActionListener(e -> {
            if (isRegisterMode) {
                handleRegister();
            } else {
                handleLogin();
            }
        });
        btnPanel.add(loginButton);

        registerButton = createStyledButton("S'inscrire", new Color(255, 255, 255, 50));
        registerButton.addActionListener(e -> toggleRegisterMode());
        btnPanel.add(registerButton);

        gbc.gridy = 5;
        gbc.gridwidth = 2;
        gbc.insets = new Insets(20, 10, 10, 10);
        mainPanel.add(btnPanel, gbc);

        add(mainPanel);
    }

    private JTextField createStyledTextField() {
        JTextField field = new JTextField(15);
        field.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(COLOR_WHITE, 1),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));
        return field;
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(COLOR_WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        return btn;
    }

    private void toggleRegisterMode() {
        isRegisterMode = !isRegisterMode;
        if (isRegisterMode) {
            registerButton.setText("Retour");
            loginButton.setText("S'inscrire");
            phoneLabel.setVisible(true);
            phoneField.setVisible(true);
            messageLabel.setText("");
        } else {
            registerButton.setText("S'inscrire");
            loginButton.setText("Connexion");
            phoneLabel.setVisible(false);
            phoneField.setVisible(false);
            messageLabel.setText("");
        }
        mainPanel.revalidate();
        mainPanel.repaint();
    }

    private void handleLogin() {
        DatabaseConfigDialog dbConfigDialog = new DatabaseConfigDialog(this);
        dbConfigDialog.setVisible(true);
        if (!dbConfigDialog.isConfirmed()) return;

        ServerConfigDialog configDialog = new ServerConfigDialog(this);
        configDialog.setVisible(true);
        if (!configDialog.isConfirmed()) return;

        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs");
            return;
        }

        AuthService authService = new AuthService();
        User user = authService.login(username, password);

        if (user != null) {
            WebSocketManager wsManager = WebSocketManager.getInstance();
            wsManager.connect();

            int maxWait = 3000;
            int elapsed = 0;
            while (!wsManager.isConnected() && elapsed < maxWait) {
                try { Thread.sleep(100); elapsed += 100; } catch (InterruptedException e) {}
            }

            if (!wsManager.isConnected()) {
                messageLabel.setText("Impossible de se connecter au serveur");
                return;
            }

            wsManager.login(user.getId());
            try { Thread.sleep(1000); } catch (InterruptedException e) {}

            setVisible(false);
            MainFrame mainFrame = new MainFrame(user);
            mainFrame.setVisible(true);
            dispose();
        } else {
            messageLabel.setText("Nom d'utilisateur ou mot de passe incorrect");
        }
    }

    private void handleRegister() {
        String username = usernameField.getText().trim();
        String phone = phoneField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || phone.isEmpty() || password.isEmpty()) {
            messageLabel.setText("Veuillez remplir tous les champs");
            return;
        }

        AuthService authService = new AuthService();
        boolean registered = authService.register(username, phone, password);

        if (registered) {
            messageLabel.setText("Inscription réussie, connectez-vous!");
            toggleRegisterMode();
        } else {
            messageLabel.setText("L'utilisateur existe déjà ou erreur d'inscription");
        }
    }
}
