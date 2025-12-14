package diabetease.service;

import diabetease.dao.UserDAO;
import diabetease.model.User;
import java.sql.SQLException;

// Business logic pentru gestionarea utilizatorilor
public class UserService {
    private UserDAO userDAO;

    // Constructor
    public UserService() throws SQLException {
        this.userDAO = new UserDAO();
    }

    // Inregistrare utilizator nou
    public String registerUser(String username, String password, String fullName, String email) {
        // Validari
        if (username == null || username.trim().isEmpty()) {
            return "Username-ul este obligatoriu!";
        }
        if (password == null || password.length() < 4) {
            return "Parola trebuie sa aiba minim 4 caractere!";
        }
        if (fullName == null || fullName.trim().isEmpty()) {
            return "Numele complet este obligatoriu!";
        }

        // Verifica username existent
        if (userDAO.usernameExists(username)) {
            return "Username-ul exista deja!";
        }

        // Creeaza utilizatorul
        User user = new User(username, password, fullName, email);
        boolean success = userDAO.createUser(user);

        if (success) {
            return "Cont creat cu succes!";
        } else {
            return "Eroare la crearea contului!";
        }
    }

    // Autentificare utilizator
    public User loginUser(String username, String password) {
        if (username == null || username.trim().isEmpty()) {
            return null;
        }
        if (password == null || password.trim().isEmpty()) {
            return null;
        }

        return userDAO.validateUser(username, password);
    }

    // Actualizare profil utilizator
    public boolean updateProfile(User user) {
        if (user == null || user.getId() <= 0) {
            return false;
        }
        return userDAO.updateUser(user);
    }

    // Cautare utilizator dupa ID
    public User getUserById(int userId) {
        return userDAO.findById(userId);
    }

    // Stergere cont utilizator
    public boolean deleteUser(int userId) {
        return userDAO.deleteUser(userId);
    }

    // Validare email
    public boolean isValidEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return true; // Email-ul este optional
        }
        String emailRegex = "^[A-Za-z0-9+_.-]+@(.+)$";
        return email.matches(emailRegex);
    }
}