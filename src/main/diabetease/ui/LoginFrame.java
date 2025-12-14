package diabetease.ui;

import diabetease.model.User;
import diabetease.service.UserService;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

// Ecran de login
public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JButton loginButton;
    private JButton registerButton;
    private JButton exitButton;
    private UserService userService;

    // Constructor Login
    public LoginFrame() {
        try {
            userService = new UserService();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, 
                "Eroare la conectarea la baza de date: " + e.getMessage(),
                "Eroare", JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }

        setTitle("DiabetEase - Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(500, 300);
        setLocationRelativeTo(null);
        setResizable(false);

        initComponents();
    }

    // Initializare componente UI
    private void initComponents() {
        JPanel mainPanel = new JPanel();
        mainPanel.setLayout(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(20, 40, 20, 40));

        // Titlu
        JLabel titleLabel = new JLabel("DiabetEase", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Panou formular
        JPanel formPanel = new JPanel(new GridLayout(2, 2, 10, 15));
        
        JLabel usernameLabel = new JLabel("Username:");
        usernameField = new JTextField();
        
        JLabel passwordLabel = new JLabel("Parola:");
        passwordField = new JPasswordField();

        formPanel.add(usernameLabel);
        formPanel.add(usernameField);
        formPanel.add(passwordLabel);
        formPanel.add(passwordField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Panou butoane
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));
        
        loginButton = new JButton("Login");
        loginButton.setPreferredSize(new Dimension(120, 35));
        loginButton.addActionListener(e -> handleLogin());

        registerButton = new JButton("Inregistrare");
        registerButton.setPreferredSize(new Dimension(120, 35));
        registerButton.addActionListener(e -> openRegisterFrame());

        exitButton = new JButton("Iesire");
        exitButton.setPreferredSize(new Dimension(120, 35));
        exitButton.setForeground(Color.RED);
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);
        buttonPanel.add(exitButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        // Enter pentru login
        getRootPane().setDefaultButton(loginButton);
    }

    // Procesare login
    private void handleLogin() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());

        if (username.isEmpty() || password.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Completati toate campurile!",
                "Eroare", JOptionPane.WARNING_MESSAGE);
            return;
        }

        User user = userService.loginUser(username, password);

        if (user != null) {
            // Open main screen
            SwingUtilities.invokeLater(() -> {
                new MainFrame(user).setVisible(true);
                dispose();
            });
        } else {
            JOptionPane.showMessageDialog(this,
                "Username sau parola incorecta!",
                "Eroare", JOptionPane.ERROR_MESSAGE);
            passwordField.setText("");
        }
    }

    // Deschidere fereastra inregistrare
    private void openRegisterFrame() {
        SwingUtilities.invokeLater(() -> {
            new RegisterFrame(this).setVisible(true);
            setVisible(false);
        });
    }

    // Starting point
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}