package com.chatroom.ui;

import com.chatroom.utils.Config;
import javax.swing.*;
import java.awt.*;

public class ServerConfigDialog extends JDialog {
    private JTextField hostField;
    private JTextField portField;
    private boolean confirmed = false;

    public ServerConfigDialog(JFrame parent) {
        super(parent, "Configuration du Serveur WebSocket", true);
        setDefaultCloseOperation(JDialog.DISPOSE_ON_CLOSE);
        setSize(400, 200);
        setLocationRelativeTo(parent);
        setResizable(false);

        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        mainPanel.setBackground(new Color(139, 127, 168));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Title
        JLabel titleLabel = new JLabel("Adresse du Serveur WebSocket");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        mainPanel.add(titleLabel, gbc);

        // Host Label
        JLabel hostLabel = new JLabel("Hôte:");
        hostLabel.setForeground(Color.WHITE);
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        gbc.gridx = 0;
        mainPanel.add(hostLabel, gbc);

        // Host Field
        hostField = new JTextField(Config.getWebSocketHost(), 15);
        hostField.setBackground(Color.WHITE);
        gbc.gridx = 1;
        mainPanel.add(hostField, gbc);

        // Port Label
        JLabel portLabel = new JLabel("Port:");
        portLabel.setForeground(Color.WHITE);
        gbc.gridx = 0;
        gbc.gridy = 2;
        mainPanel.add(portLabel, gbc);

        // Port Field
        portField = new JTextField(String.valueOf(Config.getWebSocketPort()), 15);
        portField.setBackground(Color.WHITE);
        gbc.gridx = 1;
        mainPanel.add(portField, gbc);

        // Buttons Panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        buttonPanel.setBackground(new Color(139, 127, 168));

        JButton okButton = new JButton("Confirmer");
        okButton.setBackground(new Color(232, 180, 208));
        okButton.setForeground(Color.WHITE);
        okButton.addActionListener(e -> handleOK());
        buttonPanel.add(okButton);

        JButton cancelButton = new JButton("Annuler");
        cancelButton.setBackground(new Color(100, 100, 120));
        cancelButton.setForeground(Color.WHITE);
        cancelButton.addActionListener(e -> dispose());
        buttonPanel.add(cancelButton);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);

        add(mainPanel);
    }

    private void handleOK() {
        String host = hostField.getText().trim();
        String portStr = portField.getText().trim();

        if (host.isEmpty() || portStr.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez remplir tous les champs", "Erreur", JOptionPane.ERROR_MESSAGE);
            return;
        }

        try {
            int port = Integer.parseInt(portStr);
            if (port < 1 || port > 65535) {
                JOptionPane.showMessageDialog(this, "Le port doit être entre 1 et 65535", "Erreur", JOptionPane.ERROR_MESSAGE);
                return;
            }

            Config.setWebSocketHost(host);
            confirmed = true;
            dispose();
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this, "Le port doit être un nombre", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public boolean isConfirmed() {
        return confirmed;
    }
}
