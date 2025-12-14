package diabetease.ui;

import diabetease.model.GlucoseReading;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.plot.XYPlot;
import org.jfree.chart.renderer.xy.XYLineAndShapeRenderer;
import org.jfree.data.xy.XYSeries;
import org.jfree.data.xy.XYSeriesCollection;
import javax.swing.*;
import java.awt.*;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Fereastra cu graficul glicemiei

public class ChartFrame extends JFrame {
    private List<GlucoseReading> readings;
    private int days;

    // Constructor
    public ChartFrame(List<GlucoseReading> readings, int days) {
        this.readings = readings;
        this.days = days;

        setTitle("Grafic Glicemie - Ultimele " + days + " zile");
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        initChart();
    }

    // Init si afisare grafic
    private void initChart() {
        JFreeChart chart = createChart();

        // din JFreeChart
        ChartPanel chartPanel = new ChartPanel(chart);
        chartPanel.setPreferredSize(new Dimension(850, 550));

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(chartPanel, BorderLayout.CENTER);
        mainPanel.add(createStatsPanel(), BorderLayout.SOUTH);

        setContentPane(mainPanel);
    }

    // Create grafic JFreeChart
    private JFreeChart createChart() {
        XYSeries series = new XYSeries("Glicemie");

        // Timestamp curent
        LocalDateTime now = LocalDateTime.now();

        // Adauga date
        for (GlucoseReading reading : readings) {
            long hoursAgo = ChronoUnit.HOURS.between(reading.getReadingDate(), now);
            // Conversie in zile
            double daysAgo = hoursAgo / 24.0;
            series.add(-daysAgo, reading.getGlucoseValue());
        }

        XYSeriesCollection dataset = new XYSeriesCollection(series);

        JFreeChart chart = ChartFactory.createXYLineChart(
            "Evolutia Glicemiei",
            "Timp (zile in urma)",
            "Glicemie (mg/dL)",
            dataset,
            PlotOrientation.VERTICAL,
            true,
            true,
            false
        );

        // Personalizare grafic
        XYPlot plot = chart.getXYPlot();
        plot.setBackgroundPaint(Color.WHITE);
        plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
        plot.setRangeGridlinePaint(Color.LIGHT_GRAY);

        // Valori de referinta
        plot.addRangeMarker(new org.jfree.chart.plot.ValueMarker(70, 
            Color.RED, new BasicStroke(1.0f)));
        plot.addRangeMarker(new org.jfree.chart.plot.ValueMarker(140, 
            Color.ORANGE, new BasicStroke(1.0f)));

        // Randare grafic
        XYLineAndShapeRenderer renderer = new XYLineAndShapeRenderer();
        renderer.setSeriesPaint(0, new Color(0, 102, 204));
        renderer.setSeriesStroke(0, new BasicStroke(2.0f));
        renderer.setSeriesShapesVisible(0, true);
        plot.setRenderer(renderer);

        return chart;
    }

    // Panou statistici
    private JPanel createStatsPanel() {
        JPanel panel = new JPanel(new GridLayout(1, 4, 10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));

        // Calcule 
        double sum = 0;
        double min = Double.MAX_VALUE;
        double max = Double.MIN_VALUE;

        for (GlucoseReading reading : readings) {
            double value = reading.getGlucoseValue();
            sum += value;
            if (value < min) min = value;
            if (value > max) max = value;
        }

        double average = sum / readings.size();

        // Afisare
        panel.add(createStatLabel("Total citiri:", String.valueOf(readings.size())));
        panel.add(createStatLabel("Medie:", String.format("%.1f mg/dL", average)));
        panel.add(createStatLabel("Minim:", String.format("%.1f mg/dL", min)));
        panel.add(createStatLabel("Maxim:", String.format("%.1f mg/dL", max)));

        return panel;
    }

    // Label pentru statistici
    private JPanel createStatLabel(String title, String value) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 16));
        valueLabel.setForeground(new Color(0, 102, 204));
        
        panel.add(titleLabel, BorderLayout.NORTH);
        panel.add(valueLabel, BorderLayout.CENTER);
        
        return panel;
    }
}