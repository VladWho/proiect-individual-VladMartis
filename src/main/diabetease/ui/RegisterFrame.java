package diabetease.ui;

import diabetease.service.UserService;
import javax.swing.*;
import java.awt.*;
import java.sql.SQLException;

// Screen pentru inregistrare utilizatori noi 

public class RegisterFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private JPasswordField confirmPasswordField;
    private JTextField fullNameField;
    private JTextField emailField;
    private JButton registerButton;
    private JButton backButton;
    private UserService userService;
    private LoginFrame loginFrame;

    // Constructor
    public RegisterFrame(LoginFrame loginFrame) {
        this.loginFrame = loginFrame;
        
        try {
            userService = new UserService();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Eroare la conectarea la baza de date!",
                "Eroare", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("DiabetEase - Inregistrare");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(450, 400);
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
        JLabel titleLabel = new JLabel("Creare Cont Nou", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 20));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 15, 0));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Panou formular
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 12));

        formPanel.add(new JLabel("Username:"));
        usernameField = new JTextField();
        formPanel.add(usernameField);

        formPanel.add(new JLabel("Parola:"));
        passwordField = new JPasswordField();
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Confirma Parola:"));
        confirmPasswordField = new JPasswordField();
        formPanel.add(confirmPasswordField);

        formPanel.add(new JLabel("Nume Complet:"));
        fullNameField = new JTextField();
        formPanel.add(fullNameField);

        formPanel.add(new JLabel("Email (optional):"));
        emailField = new JTextField();
        formPanel.add(emailField);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Panou butoane
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 10));

        registerButton = new JButton("Inregistrare");
        registerButton.setPreferredSize(new Dimension(130, 35));
        registerButton.addActionListener(e -> handleRegister());

        backButton = new JButton("Inapoi");
        backButton.setPreferredSize(new Dimension(130, 35));
        backButton.addActionListener(e -> goBack());

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        mainPanel.add(buttonPanel, BorderLayout.SOUTH);

        add(mainPanel);

        getRootPane().setDefaultButton(registerButton);
    }

    // Gestionare inregistrare
    private void handleRegister() {
        String username = usernameField.getText().trim();
        String password = new String(passwordField.getPassword());
        String confirmPassword = new String(confirmPasswordField.getPassword());
        String fullName = fullNameField.getText().trim();
        String email = emailField.getText().trim();

        // Validari
        if (username.isEmpty() || password.isEmpty() || fullName.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Completati toate campurile obligatorii!",
                "Eroare", JOptionPane.WARNING_MESSAGE);
            return;
        }

        if (!password.equals(confirmPassword)) {
            JOptionPane.showMessageDialog(this,
                "Parolele nu coincid!",
                "Eroare", JOptionPane.ERROR_MESSAGE);
            confirmPasswordField.setText("");
            return;
        }

        if (!email.isEmpty() && !userService.isValidEmail(email)) {
            JOptionPane.showMessageDialog(this,
                "Adresa de email nu este valida!",
                "Eroare", JOptionPane.WARNING_MESSAGE);
            return;
        }

        // Inregistrare utilizator
        String result = userService.registerUser(username, password, fullName, email);

        if (result.equals("Cont creat cu succes!")) {
            JOptionPane.showMessageDialog(this,
                result + "\nVa puteti autentifica acum.",
                "Succes", JOptionPane.INFORMATION_MESSAGE);
            goBack();
        } else {
            JOptionPane.showMessageDialog(this,
                result,
                "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Revenire la fereastra de login
    private void goBack() {
        loginFrame.setVisible(true);
        dispose();
    }
}