package diabetease.model;

import java.time.LocalDateTime;

// Model pentru citirea glicemiei
public class GlucoseReading {
    private int id;
    private int userId;
    private double glucoseValue;
    private LocalDateTime readingDate;
    private String notes;
    private LocalDateTime createdAt;

    // Constructor implicit fara parametri
    public GlucoseReading() {
    }

    // Constructor cu parametri esentiali
    public GlucoseReading(int userId, double glucoseValue, LocalDateTime readingDate) {
        this.userId = userId;
        this.glucoseValue = glucoseValue;
        this.readingDate = readingDate;
    }

    // Constructor cu parametri esentiali si notite
    public GlucoseReading(int userId, double glucoseValue, LocalDateTime readingDate, String notes) {
        this.userId = userId;
        this.glucoseValue = glucoseValue;
        this.readingDate = readingDate;
        this.notes = notes;
    }

    // Constructor complet cu toti parametrii
    public GlucoseReading(int id, int userId, double glucoseValue, LocalDateTime readingDate, 
                         String notes, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.glucoseValue = glucoseValue;
        this.readingDate = readingDate;
        this.notes = notes;
        this.createdAt = createdAt;
    }

    // Getters si Setters

    // returneaza ID-ul citirii
    public int getId() {
        return id;
    }

    // seteaza ID-ul citirii
    public void setId(int id) {
        this.id = id;
    }

    // returneaza ID-ul utilizatorului
    public int getUserId() {
        return userId;
    }

    // seteaza ID-ul utilizatorului
    public void setUserId(int userId) {
        this.userId = userId;
    }

    // returneaza valoarea glicemiei
    public double getGlucoseValue() {
        return glucoseValue;
    }

    // seteaza valoarea glicemiei
    public void setGlucoseValue(double glucoseValue) {
        this.glucoseValue = glucoseValue;
    }

    // returneaza data citirii
    public LocalDateTime getReadingDate() {
        return readingDate;
    }

    // seteaza data citirii
    public void setReadingDate(LocalDateTime readingDate) {
        this.readingDate = readingDate;
    }

    // returneaza notitele
    public String getNotes() {
        return notes;
    }

    // seteaza notitele
    public void setNotes(String notes) {
        this.notes = notes;
    }

    // returneaza data crearii citirii
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // seteaza data crearii citirii
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    // Verifica daca glicemia este normala
    public boolean isNormal() {
        return glucoseValue >= 70 && glucoseValue <= 140;
    }

    // Returneaza categoria glicemiei
    public String getCategory() {
        if (glucoseValue < 70) return "Scazuta";
        if (glucoseValue <= 140) return "Normala";
        return "Crescuta";
    }

    @Override
    public String toString() {
        return "GlucoseReading{" +
                "id=" + id +
                ", userId=" + userId +
                ", glucoseValue=" + glucoseValue +
                ", readingDate=" + readingDate +
                ", notes='" + notes + '\'' +
                '}';
    }
}