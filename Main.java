package firedetector;

import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Timer;
import java.util.TimerTask;
import javax.swing.*;

public class Main {
    private static final DateTimeFormatter fmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FireDetectorFrame().setVisible(true));
    }

    static class FireDetectorFrame extends JFrame {
        private JSlider tempSlider;
        private JSlider smokeSlider;
        private JButton startBtn;
        private JButton stopBtn;
        private JLabel statusLabel;
        private JLabel tempLabel;
        private JLabel smokeLabel;
        private JSpinner tempThresholdSpinner;
        private JSpinner smokeThresholdSpinner;

        private Timer simTimer;
        private boolean running = false;

        public FireDetectorFrame() {
            setTitle("Fire Detection System - Demo");
            setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
            setSize(480, 360);
            setLocationRelativeTo(null);
            initUI();
        }

        private void initUI() {
            setLayout(new BorderLayout(10,10));

            // Controls panel
            JPanel control = new JPanel();
            control.setLayout(new GridLayout(6, 2, 8, 8));
            control.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

            tempLabel = new JLabel("Temperature (°C): 25");
            smokeLabel = new JLabel("Smoke Level (0-100): 10");

            tempSlider = new JSlider(0, 500, 25);
            tempSlider.setMajorTickSpacing(100);
            tempSlider.setPaintTicks(true);
            tempSlider.addChangeListener(e -> tempLabel.setText("Temperature (°C): " + tempSlider.getValue()));

            smokeSlider = new JSlider(0, 100, 10);
            smokeSlider.setMajorTickSpacing(20);
            smokeSlider.setPaintTicks(true);
            smokeSlider.addChangeListener(e -> smokeLabel.setText("Smoke Level (0-100): " + smokeSlider.getValue()));

            tempThresholdSpinner = new JSpinner(new SpinnerNumberModel(60, 10, 500, 1));
            smokeThresholdSpinner = new JSpinner(new SpinnerNumberModel(50, 0, 100, 1));

            control.add(new JLabel("Temperature"));
            control.add(tempLabel);
            control.add(tempSlider);
            control.add(new JLabel("Smoke"));
            control.add(smokeLabel);
            control.add(smokeSlider);
            control.add(new JLabel("Temp threshold (°C):"));
            control.add(tempThresholdSpinner);
            control.add(new JLabel("Smoke threshold:"));
            control.add(smokeThresholdSpinner);

            startBtn = new JButton("Start Simulation");
            stopBtn = new JButton("Stop");
            stopBtn.setEnabled(false);

            JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 0));
            btnPanel.add(startBtn);
            btnPanel.add(stopBtn);

            add(control, BorderLayout.CENTER);
            add(btnPanel, BorderLayout.SOUTH);

            statusLabel = new JLabel("System idle", SwingConstants.CENTER);
            statusLabel.setFont(statusLabel.getFont().deriveFont(Font.BOLD, 16f));
            statusLabel.setBorder(BorderFactory.createEmptyBorder(8,8,8,8));
            add(statusLabel, BorderLayout.NORTH);

            // actions
            startBtn.addActionListener(e -> startSimulation());
            stopBtn.addActionListener(e -> stopSimulation());
        }

        private void startSimulation() {
            if (running) return;
            running = true;
            startBtn.setEnabled(false);
            stopBtn.setEnabled(true);
            statusLabel.setText("Monitoring...");
            simTimer = new Timer();
            simTimer.scheduleAtFixedRate(new TimerTask() {
                @Override
                public void run() {
                    // simple random walk simulation
                    SwingUtilities.invokeLater(() -> {
                        int t = tempSlider.getValue();
                        int s = smokeSlider.getValue();

                        // small random changes
                        t = clamp(t + ((int)(Math.random()*11)-5), 0, 500);
                        s = clamp(s + ((int)(Math.random()*7)-3), 0, 100);

                        tempSlider.setValue(t);
                        smokeSlider.setValue(s);

                        checkForFire(t, s);
                    });
                }
            }, 0, 1000);
        }

        private void stopSimulation() {
            if (!running) return;
            running = false;
            startBtn.setEnabled(true);
            stopBtn.setEnabled(false);
            statusLabel.setText("System stopped");
            if (simTimer != null) {
                simTimer.cancel();
            }
        }

        private void checkForFire(int temperature, int smokeLevel) {
            int tempThreshold = (Integer) tempThresholdSpinner.getValue();
            int smokeThreshold = (Integer) smokeThresholdSpinner.getValue();

            boolean fire = temperature >= tempThreshold || smokeLevel >= smokeThreshold;

            if (fire) {
                statusLabel.setText("FIRE DETECTED! Take action!");
                statusLabel.setForeground(Color.WHITE);
                statusLabel.setOpaque(true);
                statusLabel.setBackground(Color.RED);
                logEvent(String.format("ALARM: temp=%d°C smoke=%d (thresholds t=%d s=%d)", temperature, smokeLevel, tempThreshold, smokeThreshold));
                Toolkit.getDefaultToolkit().beep();

                // ✅ Fixed multi-line message
                JOptionPane.showMessageDialog(this,
                        "Fire detected!\n" +
                        "Temperature: " + temperature + "°C\n" +
                        "Smoke level: " + smokeLevel,
                        "ALARM", JOptionPane.WARNING_MESSAGE);
            } else {
                statusLabel.setText("Monitoring...");
                statusLabel.setOpaque(false);
                statusLabel.setForeground(Color.BLACK);
            }
        }

        private void logEvent(String msg) {
            String ts = LocalDateTime.now().format(fmt);
            String line = ts + " - " + msg + "\n";
            try (FileWriter fw = new FileWriter("logs.txt", true)) {
                fw.write(line);
            } catch (IOException e) {
                System.err.println("Failed to write log: " + e.getMessage());
            }
        }

        private int clamp(int v, int a, int b) {
            if (v < a) return a;
            if (v > b) return b;
            return v;
        }
    }
}
