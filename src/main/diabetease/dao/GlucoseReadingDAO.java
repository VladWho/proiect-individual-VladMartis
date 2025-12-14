package diabetease.dao;

import diabetease.model.GlucoseReading;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

// DAO = Data Access Object care gestioneaza operatiile CRUD pentru citirile de glicemie
// CRUD = Create, Read, Update, Delete

public class GlucoseReadingDAO {
    private Connection connection;

    // constructor care initializeaza conexiunea la baza de date
    public GlucoseReadingDAO() throws SQLException {
        this.connection = DatabaseConnection.getInstance().getConnection();
    }

    // adauga o noua citire de glicemie in baza de date
    public boolean addReading(GlucoseReading reading) {
        String sql = "INSERT INTO glucose_readings (user_id, glucose_value, reading_date, notes) VALUES (?, ?, ?, ?)";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, reading.getUserId());
            stmt.setDouble(2, reading.getGlucoseValue());
            stmt.setTimestamp(3, Timestamp.valueOf(reading.getReadingDate()));
            stmt.setString(4, reading.getNotes());
            
            int rowsAffected = stmt.executeUpdate();
            
            if (rowsAffected > 0) {
                ResultSet generatedKeys = stmt.getGeneratedKeys();
                if (generatedKeys.next()) {
                    reading.setId(generatedKeys.getInt(1));
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Eroare la adaugarea citirii: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // return toate citirile pentru un utilizator
    public List<GlucoseReading> getAllReadingsByUser(int userId) {
        List<GlucoseReading> readings = new ArrayList<>();
        String sql = "SELECT * FROM glucose_readings WHERE user_id = ? ORDER BY reading_date DESC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                readings.add(extractReadingFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Eroare la obtinerea citirilor: " + e.getMessage());
            e.printStackTrace();
        }
        return readings;
    }

    // return citirile din ultimele X zile pentru un utilizator
    public List<GlucoseReading> getReadingsByDays(int userId, int days) {
        List<GlucoseReading> readings = new ArrayList<>();
        String sql = "SELECT * FROM glucose_readings WHERE user_id = ? AND reading_date >= ? ORDER BY reading_date ASC";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            LocalDateTime startDate = LocalDateTime.now().minusDays(days);
            stmt.setTimestamp(2, Timestamp.valueOf(startDate));
            
            ResultSet rs = stmt.executeQuery();
            
            while (rs.next()) {
                readings.add(extractReadingFromResultSet(rs));
            }
        } catch (SQLException e) {
            System.err.println("Eroare la obtinerea citirilor pe interval: " + e.getMessage());
            e.printStackTrace();
        }
        return readings;
    }

    // calculeaza media glicemiei pentru un utilizator pe ultimele X zile
    public double getAverageGlucose(int userId, int days) {
        String sql;
        if (days > 0) {
            sql = "SELECT AVG(glucose_value) as average FROM glucose_readings " +
                  "WHERE user_id = ? AND reading_date >= ?";
        } else {
            sql = "SELECT AVG(glucose_value) as average FROM glucose_readings WHERE user_id = ?";
        }
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            if (days > 0) {
                LocalDateTime startDate = LocalDateTime.now().minusDays(days);
                stmt.setTimestamp(2, Timestamp.valueOf(startDate));
            }
            
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                return rs.getDouble("average");
            }
        } catch (SQLException e) {
            System.err.println("Eroare la calcularea mediei: " + e.getMessage());
            e.printStackTrace();
        }
        return 0.0;
    }

    // sterge o citire dupa ID
    public boolean deleteReading(int readingId) {
        String sql = "DELETE FROM glucose_readings WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, readingId);
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Eroare la stergerea citirii: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // actualizeaza o citire existenta
    public boolean updateReading(GlucoseReading reading) {
        String sql = "UPDATE glucose_readings SET glucose_value = ?, reading_date = ?, notes = ? WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setDouble(1, reading.getGlucoseValue());
            stmt.setTimestamp(2, Timestamp.valueOf(reading.getReadingDate()));
            stmt.setString(3, reading.getNotes());
            stmt.setInt(4, reading.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Eroare la actualizarea citirii: " + e.getMessage());
            e.printStackTrace();
        }
        return false;
    }

    // gaseste o citire dupa ID
    public GlucoseReading findById(int readingId) {
        String sql = "SELECT * FROM glucose_readings WHERE id = ?";
        
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, readingId);
            ResultSet rs = stmt.executeQuery();
            
            if (rs.next()) {
                return extractReadingFromResultSet(rs);
            }
        } catch (SQLException e) {
            System.err.println("Eroare la gasirea citirii: " + e.getMessage());
            e.printStackTrace();
        }
        return null;
    }

    // extrage o citire din ResultSet
    private GlucoseReading extractReadingFromResultSet(ResultSet rs) throws SQLException {
        GlucoseReading reading = new GlucoseReading();
        reading.setId(rs.getInt("id"));
        reading.setUserId(rs.getInt("user_id"));
        reading.setGlucoseValue(rs.getDouble("glucose_value"));
        
        Timestamp readingTimestamp = rs.getTimestamp("reading_date");
        if (readingTimestamp != null) {
            reading.setReadingDate(readingTimestamp.toLocalDateTime());
        }
        
        reading.setNotes(rs.getString("notes"));
        
        Timestamp createdTimestamp = rs.getTimestamp("created_at");
        if (createdTimestamp != null) {
            reading.setCreatedAt(createdTimestamp.toLocalDateTime());
        }
        
        return reading;
    }
}