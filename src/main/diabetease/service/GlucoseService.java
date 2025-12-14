package diabetease.service;

import diabetease.dao.GlucoseReadingDAO;
import diabetease.model.GlucoseReading;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

// business logic pentru gestionarea citirilor de glicemie
// validare date inainte de a se insera in baza de date

public class GlucoseService {
    private GlucoseReadingDAO readingDAO;

    // Constructor
    public GlucoseService() throws SQLException {
        this.readingDAO = new GlucoseReadingDAO();
    }

    // Adauga o citire noua
    public String addReading(int userId, double glucoseValue, String notes) {
        // Validare valoare glicemie
        if (glucoseValue < 20 || glucoseValue > 600) {
            return "Valoarea glicemiei trebuie sa fie intre 20 si 600 mg/dL!";
        }

        GlucoseReading reading = new GlucoseReading(
            userId, 
            glucoseValue, 
            LocalDateTime.now(),
            notes
        );

        boolean success = readingDAO.addReading(reading);
        
        if (success) {
            return "Citire adaugata cu succes!";
        } else {
            return "Eroare la adaugarea citirii!";
        }
    }

    // Adauga o citire noua cu data specificata
    public String addReadingWithDate(int userId, double glucoseValue, LocalDateTime readingDate, String notes) {
        if (glucoseValue < 20 || glucoseValue > 600) {
            return "Valoarea glicemiei trebuie sa fie intre 20 si 600 mg/dL!";
        }

        if (readingDate.isAfter(LocalDateTime.now())) {
            return "Data citirii nu poate fi in viitor!";
        }

        GlucoseReading reading = new GlucoseReading(userId, glucoseValue, readingDate, notes);
        boolean success = readingDAO.addReading(reading);
        
        return success ? "Citire adaugata cu succes!" : "Eroare la adaugarea citirii!";
    }

    // Returneaza toate citirile pentru un utilizator
    public List<GlucoseReading> getAllReadings(int userId) {
        return readingDAO.getAllReadingsByUser(userId);
    }

    // Returneaza citirile din ultimele X zile
    public List<GlucoseReading> getReadingsByDays(int userId, int days) {
        if (days <= 0) {
            return getAllReadings(userId);
        }
        return readingDAO.getReadingsByDays(userId, days);
    }

    // Calculeaza media glicemiilor pentru ultimele X zile
    public double getAverageGlucose(int userId, int days) {
        return readingDAO.getAverageGlucose(userId, days);
    }

    // Stergere citire dupa ID
    public boolean deleteReading(int readingId) {
        return readingDAO.deleteReading(readingId);
    }

    // Actualizare citire
    public boolean updateReading(GlucoseReading reading) {
        if (reading.getGlucoseValue() < 20 || reading.getGlucoseValue() > 600) {
            return false;
        }
        return readingDAO.updateReading(reading);
    }

    // Cauta o citire dupa ID
    public GlucoseReading getReadingById(int readingId) {
        return readingDAO.findById(readingId);
    }

    // Recomandari bazate pe valoarea glicemiei
    public String analyzeGlucoseValue(double glucoseValue) {
        if (glucoseValue < 70) {
            return "HIPOGLICEMIE! Valoare scazuta, consumati zahar!";
        } else if (glucoseValue <= 100) {
            return "Valoare normala (fasting).";
        } else if (glucoseValue <= 140) {
            return "Valoare normala (dupa masa).";
        } else if (glucoseValue <= 200) {
            return "Valoare usor crescuta. Consultati medicul.";
        } else {
            return "HIPERGLICEMIE! Valoare crescuta. Consultati medicul sau administrati insulina!";
        }
    }

    // Statistici pentru ultimele X zile
    public String getStatistics(int userId, int days) {
        List<GlucoseReading> readings = getReadingsByDays(userId, days);
        
        if (readings.isEmpty()) {
            return "Nu exista citiri in aceasta perioada.";
        }

        double min = readings.stream().mapToDouble(GlucoseReading::getGlucoseValue).min().orElse(0);
        double max = readings.stream().mapToDouble(GlucoseReading::getGlucoseValue).max().orElse(0);
        double avg = getAverageGlucose(userId, days);
        
        long normalCount = readings.stream().filter(GlucoseReading::isNormal).count();
        double normalPercentage = (normalCount * 100.0) / readings.size();

        return String.format(
            "Statistici pentru ultimele %d zile:\n" +
            "Total citiri: %d\n" +
            "Minim: %.1f mg/dL\n" +
            "Maxim: %.1f mg/dL\n" +
            "Medie: %.1f mg/dL\n" +
            "Citiri normale: %d (%.1f%%)",
            days, readings.size(), min, max, avg, normalCount, normalPercentage
        );
    }
}