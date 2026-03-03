package com.chatroom.ui;

import com.chatroom.database.DatabaseManager;
import com.chatroom.models.User;
import javax.swing.*;
import java.awt.*;
import java.util.List;

public class AddContactDialog extends JDialog {
    private JTextField searchField;
    private JButton searchButton;
    private JList<User> resultsList;
    private DefaultListModel<User> listModel;
    private JButton addButton;
    private JButton cancelButton;
    private User selectedUser;

    // Palette de couleurs
    private static final Color COLOR_PURPLE = new Color(125, 121, 154); // #7d799a
    private static final Color COLOR_PINK = new Color(255, 145, 145); // Rose corail
    private static final Color COLOR_BG = new Color(255, 237, 237); // #ffeded

    public AddContactDialog(JFrame parent, long currentUserId) {
        super(parent, "Ajouter un contact", true);
        this.selectedUser = null;
        initUI(currentUserId);
    }

    private void initUI(long currentUserId) {
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        setSize(450, 500);
        setLocationRelativeTo(getParent());

        JPanel mainPanel = new JPanel(new BorderLayout(15, 15));
        mainPanel.setBackground(COLOR_BG);
        mainPanel.setBorder(BorderFactory.createEmptyBorder(25, 25, 25, 25));

        // Header
        JLabel headerLabel = new JLabel("Trouver un contact");
        headerLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        headerLabel.setForeground(COLOR_PURPLE);
        mainPanel.add(headerLabel, BorderLayout.NORTH);

        // Center Panel
        JPanel centerPanel = new JPanel(new BorderLayout(10, 15));
        centerPanel.setOpaque(false);

        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 0));
        searchPanel.setOpaque(false);

        searchField = new JTextField();
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        searchField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                BorderFactory.createEmptyBorder(8, 10, 8, 10)
        ));

        searchButton = createStyledButton("Chercher", COLOR_PURPLE);

        searchPanel.add(new JLabel("Téléphone:"), BorderLayout.WEST);
        searchPanel.add(searchField, BorderLayout.CENTER);
        searchPanel.add(searchButton, BorderLayout.EAST);

        centerPanel.add(searchPanel, BorderLayout.NORTH);

        // Results list
        listModel = new DefaultListModel<>();
        resultsList = new JList<>(listModel);
        resultsList.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        resultsList.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        resultsList.setFixedCellHeight(40);
        resultsList.setBorder(BorderFactory.createEmptyBorder(5, 5, 5, 5));

        JScrollPane scrollPane = new JScrollPane(resultsList);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(230, 230, 230)));
        centerPanel.add(scrollPane, BorderLayout.CENTER);

        mainPanel.add(centerPanel, BorderLayout.CENTER);

        // Buttons panel
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        buttonsPanel.setOpaque(false);

        addButton = createStyledButton("Ajouter", COLOR_PINK);
        cancelButton = createStyledButton("Annuler", new Color(180, 180, 180));

        buttonsPanel.add(cancelButton);
        buttonsPanel.add(addButton);

        mainPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Event listeners
        searchButton.addActionListener(e -> performSearch(currentUserId));
        addButton.addActionListener(e -> handleAdd(currentUserId));
        cancelButton.addActionListener(e -> dispose());
        searchField.addActionListener(e -> performSearch(currentUserId));
    }

    private JButton createStyledButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setBackground(bg);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorderPainted(false);
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
        btn.setMargin(new Insets(8, 15, 8, 15));
        return btn;
    }

    private void performSearch(long currentUserId) {
        String searchTerm = searchField.getText().trim();
        if (searchTerm.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Veuillez entrer un numéro de téléphone", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        listModel.clear();
        User user = DatabaseManager.getUserByPhone(searchTerm);

        if (user != null) {
            if (user.getId() == currentUserId) {
                JOptionPane.showMessageDialog(this, "Vous ne pouvez pas vous ajouter vous-même", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else if (DatabaseManager.isContactExists(currentUserId, user.getId())) {
                JOptionPane.showMessageDialog(this, "Ce contact est déjà dans votre liste", "Info", JOptionPane.INFORMATION_MESSAGE);
            } else {
                listModel.addElement(user);
            }
        } else {
            JOptionPane.showMessageDialog(this, "Aucun utilisateur trouvé avec ce numéro", "Résultat", JOptionPane.INFORMATION_MESSAGE);
        }
    }

    private void handleAdd(long currentUserId) {
        User selected = resultsList.getSelectedValue();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Veuillez sélectionner un contact", "Erreur", JOptionPane.WARNING_MESSAGE);
            return;
        }

        boolean added = DatabaseManager.addContact(currentUserId, selected.getId());
        if (added) {
            JOptionPane.showMessageDialog(this, selected.getUsername() + " a été ajouté à vos contacts", "Succès", JOptionPane.INFORMATION_MESSAGE);
            this.selectedUser = selected;
            dispose();
        } else {
            JOptionPane.showMessageDialog(this, "Erreur lors de l'ajout du contact", "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }

    public User getSelectedUser() {
        return selectedUser;
    }
}
