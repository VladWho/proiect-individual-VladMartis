package diabetease.model;

import java.time.LocalDateTime;

// Model pentru utilizator
public class User {
    private int id;
    private String username;
    private String password;
    private String fullName;
    private String email;
    private LocalDateTime createdAt;

    // Constructor implicit fara parametri
    public User() {
    }

    // Constructor cu parametri esentiali
    public User(String username, String password, String fullName, String email) {
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
    }

    // Constructor complet cu toti parametrii
    public User(int id, String username, String password, String fullName, String email, LocalDateTime createdAt) {
        this.id = id;
        this.username = username;
        this.password = password;
        this.fullName = fullName;
        this.email = email;
        this.createdAt = createdAt;
    }

    // Getters si Setters

    // Returneaza ID-ul utilizatorului
    public int getId() {
        return id;
    }

    // Seteaza ID-ul utilizatorului
    public void setId(int id) {
        this.id = id;
    }

    // Returneaza numele de utilizator
    public String getUsername() {
        return username;
    }

    // Seteaza numele de utilizator
    public void setUsername(String username) {
        this.username = username;
    }

    // Returneaza parola utilizatorului
    public String getPassword() {
        return password;
    }

    // Seteaza parola utilizatorului
    public void setPassword(String password) {
        this.password = password;
    }

    // Returneaza numele complet
    public String getFullName() {
        return fullName;
    }

    // Seteaza numele complet
    public void setFullName(String fullName) {
        this.fullName = fullName;
    }

    // Returneaza email-ul
    public String getEmail() {
        return email;
    }

    // Seteaza email-ul
    public void setEmail(String email) {
        this.email = email;
    }

    // Returneaza data crearii contului
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Seteaza data crearii contului
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    @Override
    public String toString() {
        return "User{" +
                "id=" + id +
                ", username='" + username + '\'' +
                ", fullName='" + fullName + '\'' +
                ", email='" + email + '\'' +
                ", createdAt=" + createdAt +
                '}';
    }
}