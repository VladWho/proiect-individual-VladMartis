package diabetease.ui;

import diabetease.model.GlucoseReading;
import diabetease.model.User;
import diabetease.service.GlucoseService;
import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.format.DateTimeFormatter;
import java.util.List;

// Main screen
public class MainFrame extends JFrame {
    private User currentUser;
    private GlucoseService glucoseService;
    
    private JTextField glucoseValueField;
    private JTextArea notesArea;
    private JTable readingsTable;
    private DefaultTableModel tableModel;
    private JLabel averageLabel;
    private JSpinner daysSpinner;
    
    private static final DateTimeFormatter DATE_FORMATTER = 
        DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    // Constructor
    public MainFrame(User user) {
        this.currentUser = user;
        
        try {
            glucoseService = new GlucoseService();
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this,
                "Eroare la initializare: " + e.getMessage(),
                "Eroare", JOptionPane.ERROR_MESSAGE);
        }

        setTitle("DiabetEase - " + user.getFullName());

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 650);
        setLocationRelativeTo(null);

        initComponents();
        loadReadings();
    }

    // Initializare componente UI
    private void initComponents() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Panou adaugare citire
        mainPanel.add(createAddPanel(), BorderLayout.NORTH);

        // Panoul tabel citiri
        mainPanel.add(createTablePanel(), BorderLayout.CENTER);

        // Panou statistici si grafic
        mainPanel.add(createBottomPanel(), BorderLayout.SOUTH);

        add(mainPanel);
    }

    // Create panel pentru adaugare glicemie
    private JPanel createAddPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Adauga Citire Noua"));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        inputPanel.add(new JLabel("Glicemie (mg/dL):"));
        glucoseValueField = new JTextField(10);
        inputPanel.add(glucoseValueField);

        inputPanel.add(new JLabel("Notite:"));
        notesArea = new JTextArea(1, 20);
        notesArea.setLineWrap(true);
        JScrollPane notesScroll = new JScrollPane(notesArea);
        notesScroll.setPreferredSize(new Dimension(200, 30));
        inputPanel.add(notesScroll);

        JButton addButton = new JButton("Adauga");
        addButton.addActionListener(e -> addReading());
        inputPanel.add(addButton);

        panel.add(inputPanel, BorderLayout.CENTER);

        return panel;
    }

    // Creare panel cu tabel valori
    private JPanel createTablePanel() {
        JPanel panel = new JPanel(new BorderLayout(5, 5));
        panel.setBorder(BorderFactory.createTitledBorder("Istoric Citiri"));

        String[] columns = {"ID", "Valoare (mg/dL)", "Data/Ora", "Categorie", "Notite"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };

        readingsTable = new JTable(tableModel);
        readingsTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        readingsTable.getColumnModel().getColumn(0).setMaxWidth(50);
        readingsTable.getColumnModel().getColumn(1).setPreferredWidth(120);
        readingsTable.getColumnModel().getColumn(2).setPreferredWidth(150);
        readingsTable.getColumnModel().getColumn(3).setPreferredWidth(100);

        JScrollPane scrollPane = new JScrollPane(readingsTable);
        panel.add(scrollPane, BorderLayout.CENTER);

        // Panou butoane
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        
        JButton deleteButton = new JButton("Sterge Selectat");
        deleteButton.addActionListener(e -> deleteSelectedReading());
        buttonPanel.add(deleteButton);

        JButton refreshButton = new JButton("Reimprospatare");
        refreshButton.addActionListener(e -> loadReadings());
        buttonPanel.add(refreshButton);

        JButton logoutButton = new JButton("Log Out");
        logoutButton.addActionListener(e -> logout());
        buttonPanel.add(logoutButton);
        
        JButton exitButton = new JButton("Iesire");
        exitButton.setForeground(Color.RED);
        exitButton.addActionListener(e -> System.exit(0));

        buttonPanel.add(exitButton);

        panel.add(buttonPanel, BorderLayout.SOUTH);

        return panel;
    }

    // Logout
    private void logout() {
        dispose(); // Inchide fereastra curenta
        SwingUtilities.invokeLater(() -> { // Deschide fereastra de login
            LoginFrame loginFrame = new LoginFrame(); // Creeaza o noua instanta a ferestrei de login
            loginFrame.setVisible(true); 
        });
    }

    // Creare panel cu satistici
    private JPanel createBottomPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Statistici
        JPanel statsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statsPanel.setBorder(BorderFactory.createTitledBorder("Statistici"));

        statsPanel.add(new JLabel("Ultimele:"));
        daysSpinner = new JSpinner(new SpinnerNumberModel(7, 1, 365, 1));
        daysSpinner.addChangeListener(e -> updateStatistics());
        statsPanel.add(daysSpinner);
        statsPanel.add(new JLabel("zile"));

        averageLabel = new JLabel("Medie: - mg/dL");
        averageLabel.setFont(new Font("Arial", Font.BOLD, 14));
        statsPanel.add(averageLabel);

        JButton chartButton = new JButton("Genereaza Grafic");
        chartButton.addActionListener(e -> showChart());
        statsPanel.add(chartButton);

        panel.add(statsPanel, BorderLayout.CENTER);

        return panel;
    }

    // Adauga citire noua
    private void addReading() {
        try {
            String valueStr = glucoseValueField.getText().trim();
            if (valueStr.isEmpty()) {
                JOptionPane.showMessageDialog(this,
                    "Introduceti valoarea glicemiei!",
                    "Eroare", JOptionPane.WARNING_MESSAGE);
                return;
            }

            double value = Double.parseDouble(valueStr);
            String notes = notesArea.getText().trim();

            String result = glucoseService.addReading(currentUser.getId(), value, notes);

            if (result.equals("Citire adaugata cu succes!")) {
                JOptionPane.showMessageDialog(this, result, "Succes", 
                    JOptionPane.INFORMATION_MESSAGE);
                
                glucoseValueField.setText("");
                notesArea.setText("");
                loadReadings();
                
                // Afiseaza analiza
                String analysis = glucoseService.analyzeGlucoseValue(value);
                JOptionPane.showMessageDialog(this, analysis, "Analiza", 
                    JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(this, result, "Eroare", 
                    JOptionPane.ERROR_MESSAGE);
            }
        } catch (NumberFormatException e) {
            JOptionPane.showMessageDialog(this,
                "Valoarea trebuie sa fie un numar!",
                "Eroare", JOptionPane.ERROR_MESSAGE);
        }
    }

    // Load citiri din baza de date
    private void loadReadings() {
        tableModel.setRowCount(0);
        List<GlucoseReading> readings = glucoseService.getAllReadings(currentUser.getId());

        for (GlucoseReading reading : readings) {
            Object[] row = {
                reading.getId(),
                String.format("%.1f", reading.getGlucoseValue()),
                reading.getReadingDate().format(DATE_FORMATTER),
                reading.getCategory(),
                reading.getNotes() != null ? reading.getNotes() : ""
            };
            tableModel.addRow(row);
        }

        updateStatistics();
    }

    // Update statistici
    private void updateStatistics() {
        int days = (Integer) daysSpinner.getValue();
        double average = glucoseService.getAverageGlucose(currentUser.getId(), days);
        
        if (average > 0) {
            averageLabel.setText(String.format("Medie: %.1f mg/dL", average));
        } else {
            averageLabel.setText("Medie: - mg/dL");
        }
    }

    // Stergere citire selectata
    private void deleteSelectedReading() {
        int selectedRow = readingsTable.getSelectedRow();
        
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this,
                "Selectati o citire pentru stergere!",
                "Avertisment", JOptionPane.WARNING_MESSAGE);
            return;
        }

        int confirm = JOptionPane.showConfirmDialog(this,
            "Sigur doriti sa stergeti aceasta citire?",
            "Confirmare", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            int readingId = (Integer) tableModel.getValueAt(selectedRow, 0);
            boolean success = glucoseService.deleteReading(readingId);

            if (success) {
                JOptionPane.showMessageDialog(this,
                    "Citire stearsa cu succes!",
                    "Succes", JOptionPane.INFORMATION_MESSAGE);
                loadReadings();
            } else {
                JOptionPane.showMessageDialog(this,
                    "Eroare la stergerea citirii!",
                    "Eroare", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    // Afisare grafic
    private void showChart() {
        int days = (Integer) daysSpinner.getValue();
        List<GlucoseReading> readings = glucoseService.getReadingsByDays(currentUser.getId(), days);

        if (readings.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                "Nu exista citiri in aceasta perioada!",
                "Info", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        SwingUtilities.invokeLater(() -> {
            ChartFrame chartFrame = new ChartFrame(readings, days);
            chartFrame.setVisible(true);
        });
    }
}