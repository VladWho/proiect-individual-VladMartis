package diabetease.dao;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

// conexiune la baza de date folosind Singleton pattern care asigura o singura instanta a conexiunii
public class DatabaseConnection {
    private static final String URL = "jdbc:mysql://sql7.freesqldatabase.com:3306/sql7811780";
    private static final String USER = "sql7811780";
    private static final String PASSWORD = "ZkDlBIpTNL"; // TODO: securizeaza parola in productie
    
    private static DatabaseConnection instance;
    private Connection connection;

    // constructor privat pentru a preveni instantierea externa)
    private DatabaseConnection() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            this.connection = DriverManager.getConnection(URL, USER, PASSWORD);
            System.out.println("Conexiune la baza de date realizata cu succes!");
        } catch (ClassNotFoundException e) {
            System.err.println("Driver MySQL nu a fost gasit!");
            e.printStackTrace();
        } catch (SQLException e) {
            System.err.println("Eroare la conectarea la baza de date!");
            e.printStackTrace();
        }
    }

    // metoda publica statica pentru a obtine instanta unica
    public static DatabaseConnection getInstance() {
        if (instance == null) {
            synchronized (DatabaseConnection.class) {
                if (instance == null) {
                    instance = new DatabaseConnection();
                }
            }
        }
        return instance;
    }

    // obtine conexiunea la baza de date
    public Connection getConnection() throws SQLException {
        if (connection == null || connection.isClosed()) {
            connection = DriverManager.getConnection(URL, USER, PASSWORD);
        }
        return connection;
    }

    // test conexiune baza de date
    public boolean testConnection() {
        try {
            return connection != null && !connection.isClosed();
        } catch (SQLException e) {
            return false;
        }
    }

    // inchide conexiunea la baza de date
    public void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("Conexiune inchisa cu succes!");
            }
        } catch (SQLException e) {
            System.err.println("Eroare la inchiderea conexiunii!");
            e.printStackTrace();
        }
    }
}