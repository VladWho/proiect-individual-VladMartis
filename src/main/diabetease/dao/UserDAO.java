package diabetease.dao;

import diabetease.model.User;
import java.sql.*;
import java.time.LocalDateTime;

// DAO = Data Access Object care gestioneaza operatiile CRUD pentru utilizatori
// CRUD = Create, Read, Update, Delete

public class UserDAO {
    private Connection connection;

    // constructor care initializeaza conexiunea la baza de date
    public UserDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // creeaza un nou utilizator in baza de date
    public boolean createUser(User user) {
        String sql = "INSERT INTO users (username, password, full_name, email) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword()); // TODO: parola ar trebui hashuita inainte de stocare
            stmt.setString(3, user.getFullName());
            stmt.setString(4, user.getEmail());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    user.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Eroare la crearea utilizatorului: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // cauta un utilizator dupa username
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Eroare la cautarea utilizatorului: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // cauta un utilizator dupa ID
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractUserFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Eroare la gasirea utilizatorului: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // valideaza un utilizator la login
    public User validateUser(String username, String password) {
        User user = findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }

    // actualizeaza datele unui utilizator existent
    public boolean updateUser(User user) {
        String sql = "UPDATE users SET full_name = ?, email = ?, password = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, user.getFullName());
            stmt.setString(2, user.getEmail());
            stmt.setString(3, user.getPassword());
            stmt.setInt(4, user.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Eroare la actualizarea utilizatorului: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // sterge un utilizator dupa ID
    public boolean deleteUser(int userId) {
        String sql = "DELETE FROM users WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Eroare la stergerea utilizatorului: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // verifica daca un username exista deja
    public boolean usernameExists(String username) {
        return findByUsername(username) != null;
    }

    // extrage un utilizator din ResultSet
    private User extractUserFromResultSet(ResultSet rs) throws SQLException {
        User user = new User();
        user.setId(rs.getInt("id"));
        user.setUsername(rs.getString("username"));
        user.setPassword(rs.getString("password"));
        user.setFullName(rs.getString("full_name"));
        user.setEmail(rs.getString("email"));
        
        Timestamp timestamp = rs.getTimestamp("created_at");
        if (timestamp != null) {
            user.setCreatedAt(timestamp.toLocalDateTime());
        }
        
        return user;
    }
}