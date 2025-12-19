import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.text.SimpleDateFormat;
import java.util.*;
import java.util.List;
import java.util.concurrent.locks.*;

public class Simulator extends JFrame {
    private volatile static int highwayDistance = 0;
    private final Lock lock = new ReentrantLock();

    // UI 
    private JButton startBtn, pauseBtn, resumeBtn, stopBtn, refuelBtn, loadFleetBtn, resetBtn;
    private JCheckBox syncCheckBox;
    private JTextArea logArea;
    private JLabel counterLabel, statusLabel;
    private JPanel vehiclePanel, controlPanel, statsPanel;

    private List<SimulatedVehicle> vehicles;
    private FleetManager fleetManager;
    private boolean simulationRunning = false;
    private boolean paused = false;

    public Simulator() {
        setTitle("Fleet Highway Simulator");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1000, 700);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(10, 10));
 
        fleetManager = new FleetManager();

        initializeComponents();
        setupEventHandlers();

        }

    private void initializeComponents() {
        //main panels 
        createHeaderPanel();
        createStatsPanel(); 
        createControlPanel(); 
        createVehiclePanel();
        createLogPanel();

        
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.add(statsPanel, BorderLayout.NORTH);
        topPanel.add(controlPanel, BorderLayout.CENTER);

        add(topPanel, BorderLayout.NORTH);
        add(vehiclePanel, BorderLayout.CENTER);
        add(createLogPanel(), BorderLayout.SOUTH);
    }

    private void createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(Color.LIGHT_GRAY);
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));

        JLabel titleLabel = new JLabel("Fleet Highway Simulator");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(Color.BLACK);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        add(headerPanel, BorderLayout.NORTH);
    }

    private void createStatsPanel() {
        statsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        statsPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLACK), "Simulation Statistics"));

        counterLabel = new JLabel();
        counterLabel.setFont(new Font("Arial", Font.BOLD, 16));
        counterLabel.setForeground(Color.BLUE);
        updateCounterDisplay();

        JLabel infoLabel = new JLabel("<html><b>Race Condition Study:</b> Toggle synchronization to see the difference</html>");
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoLabel.setForeground(Color.BLACK);

        statsPanel.add(counterLabel);
        statsPanel.add(infoLabel);
    }

    private void createControlPanel() {
        controlPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        controlPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLACK), "Simulation Controls"));

        //buttons
        loadFleetBtn = createColoredButton("Load from CSV File", Color.LIGHT_GRAY, Color.BLACK);
        startBtn = createColoredButton("Start", new Color(173, 216, 230), Color.BLACK); // Light blue
        pauseBtn = createColoredButton("Pause", Color.YELLOW, Color.BLACK);
        resumeBtn = createColoredButton("Resume", new Color(0, 100, 0), Color.BLACK); // Dark green
        stopBtn = createColoredButton("Stop", Color.RED, Color.BLACK);
        resetBtn = createColoredButton("Reset", new Color(169, 169, 169), Color.BLACK); // Dark gray
        refuelBtn = createColoredButton("Refuel All", Color.ORANGE, Color.BLACK);

        syncCheckBox = new JCheckBox("Enable Synchronization");
        syncCheckBox.setSelected(true);
        syncCheckBox.setFont(new Font("Arial", Font.BOLD, 12));

        controlPanel.add(loadFleetBtn);
        controlPanel.add(startBtn);
        controlPanel.add(pauseBtn);
        controlPanel.add(resumeBtn);
        controlPanel.add(stopBtn);
        controlPanel.add(resetBtn);
        controlPanel.add(refuelBtn);
        controlPanel.add(syncCheckBox);

    }

    private JButton createColoredButton(String text, Color backgroundColor, Color textColor) {
        JButton button = new JButton(text);
        button.setBackground(backgroundColor);
        button.setForeground(textColor);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setOpaque(true);
        button.setBorderPainted(true);
        button.setFocusPainted(false);
        return button;
    }
    private void createVehiclePanel() {
        vehiclePanel = new JPanel(new GridLayout(1, 3, 15, 15));
        vehiclePanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLACK), "Vehicles"));
    }

    private JPanel createLogPanel() {
        JPanel logPanel = new JPanel(new BorderLayout());
        logPanel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.BLACK), "Simulation Log"));

        logArea = new JTextArea(8, 60);
        logArea.setEditable(false);
        logArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        logArea.setBackground(new Color(240, 240, 240));

        JScrollPane scrollPane = new JScrollPane(logArea);
        scrollPane.setPreferredSize(new Dimension(0, 150));

        
        JButton clearLogBtn = new JButton("Clear Log");
        clearLogBtn.addActionListener(e -> logArea.setText(""));

        JPanel logControlPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        logControlPanel.add(clearLogBtn);

        logPanel.add(scrollPane, BorderLayout.CENTER);
        logPanel.add(logControlPanel, BorderLayout.SOUTH);

        return logPanel;
    }

    private void loadFleetFromCSV() {
        try {
            // Load fleet.csv file 
            fleetManager.loadFromEnhancedFile("fleetdata.csv");

            vehicles = new ArrayList<>();
            vehiclePanel.removeAll();

            List<Vehicle> fleet = fleetManager.getFleet();

            if (fleet.isEmpty()) {
                log(" No vehicles loaded from CSV file");
                return;
            }


            int vehicleCount = Math.min(fleet.size(), 3);
            Color[] vehicleColors = {
                    Color.ORANGE,
                    Color.ORANGE,
                    Color.ORANGE
            };

            for (int i = 0; i < vehicleCount; i++) {
                Vehicle vehicle = fleet.get(i);
                String vehicleType = getVehicleType(vehicle);
                Color color = vehicleColors[i % vehicleColors.length];

                if (vehicle instanceof FuelConsumable) {
                    FuelConsumable fc = (FuelConsumable) vehicle;
                    if (fc.getFuelLevel() <= 0) {
                        fc.refuel(50); 
                    }
                }

                vehicles.add(new SimulatedVehicle(vehicle, vehicleType, color));
            }

            //vehicle display panels
            for (SimulatedVehicle v : vehicles) {
                JPanel vehicleCard = createVehicleCard(v);
                vehiclePanel.add(vehicleCard);
            }

            vehiclePanel.revalidate();
            vehiclePanel.repaint();

            log("Loaded " + vehicleCount + " vehicles from fleetdata.csv");
            updateStatus("Ready - " + vehicleCount + " vehicles loaded", Color.GREEN);

            // Enable simulation buttons
            startBtn.setEnabled(true);

        } catch (Exception e) {
            log("Error loading fleet from CSV: " + e.getMessage());
            
        }
    }

    private String getVehicleType(Vehicle vehicle) {
        if (vehicle instanceof Car) return "Car";
        if (vehicle instanceof Bus) return "Bus";
        if (vehicle instanceof Truck) return "Truck";
        if (vehicle instanceof Airplane) return "Airplane";
        if (vehicle instanceof CargoShip) return "CargoShip";
        return "Unknown";
    }


    private JPanel createVehicleCard(SimulatedVehicle vehicle) {
        JPanel card = new JPanel();
        card.setLayout(new BorderLayout(10, 10));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(vehicle.getColor().darker(), 2),
                BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setBackground(Color.GRAY);

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(vehicle.getColor());
        headerPanel.setBorder(BorderFactory.createEmptyBorder(8, 12, 8, 12));

        JLabel nameLabel = new JLabel(vehicle.getName() + " - " + vehicle.getVehicle().getId());
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setForeground(Color.BLACK);

        String emoji = vehicle.getName().equals("Car") ? "" :
                vehicle.getName().equals("Bus") ? "" :
                        vehicle.getName().equals("Truck") ? "" :
                                vehicle.getName().equals("Airplane") ? "️" : "";
        JLabel emojiLabel = new JLabel(emoji);
        emojiLabel.setFont(new Font("Arial", Font.PLAIN, 20));

        headerPanel.add(nameLabel, BorderLayout.WEST);
        headerPanel.add(emojiLabel, BorderLayout.EAST);

        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        infoPanel.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));

        JLabel infoLabel = new JLabel();
        vehicle.setDisplayLabel(infoLabel);
        infoLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        infoPanel.add(infoLabel);

        // Control panel
        JPanel controlPanel = new JPanel(new FlowLayout());
        controlPanel.setBackground(Color.LIGHT_GRAY);

        JButton refuelBtn = new JButton("Refuel");
        refuelBtn.setBackground(Color.RED);
        refuelBtn.setForeground(Color.BLACK);
        refuelBtn.setFont(new Font("Arial", Font.BOLD, 12));
        refuelBtn.setOpaque(true);
        refuelBtn.setBorderPainted(true);
        refuelBtn.setFocusPainted(false);
        refuelBtn.addActionListener((ActionEvent e) -> refuelVehicle(vehicle));

        controlPanel.add(refuelBtn);

        card.add(headerPanel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        card.add(controlPanel, BorderLayout.SOUTH);

        return card;
    }

    private void setupEventHandlers() {
        loadFleetBtn.addActionListener((ActionEvent e) -> loadFleetFromCSV());
        startBtn.addActionListener((ActionEvent e) -> startSimulation());
        pauseBtn.addActionListener((ActionEvent e) -> pauseSimulation());
        resumeBtn.addActionListener((ActionEvent e) -> resumeSimulation());
        stopBtn.addActionListener((ActionEvent e) -> stopSimulation());
        resetBtn.addActionListener((ActionEvent e) -> resetSimulation());
        refuelBtn.addActionListener((ActionEvent e) -> refuelAllVehicles());
    }
      // start 
    private void startSimulation() {
        if (simulationRunning || vehicles == null || vehicles.isEmpty()) return;

        simulationRunning = true;
        paused = false;
        highwayDistance = 0;
        updateCounterDisplay();

        String syncStatus = syncCheckBox.isSelected() ? "WITH SYNCHRONIZATION" : "WITHOUT SYNCHRONIZATION";
        log("Simulation STARTED - " + syncStatus);
        log("Running with " + vehicles.size() + " vehicles");
        updateStatus("Running - " + syncStatus, Color.GREEN);

        for (SimulatedVehicle vehicle : vehicles) {
            vehicle.start();
        }

        updateButtonStates();
    }
     // pause 
    private void pauseSimulation() {
        paused = true;
        log("Simulation PAUSED");
        updateStatus("Paused", Color.YELLOW);
        updateButtonStates();
    }
      //resume
    private void resumeSimulation() {
        paused = false;
        log("Simulation RESUMED");
        updateStatus("Running", Color.GREEN);
        updateButtonStates();
        synchronized (this) {
            notifyAll();
        }
    }
      //stop 
    private void stopSimulation() {
        simulationRunning = false;
        paused = false;

        if (vehicles != null) {
            for (SimulatedVehicle vehicle : vehicles) {
                if (vehicle != null) {
                    vehicle.stopVehicle();
                }
            }
        }

        log("Simulation STOPPED");
        log("Final Highway Distance: " + highwayDistance + " km");

        if (vehicles != null) {
            // Calculate expected total distance
            double expectedTotal = 0;
            for (SimulatedVehicle vehicle : vehicles) {
                if (vehicle != null) {
                    expectedTotal += vehicle.getDistanceTraveled();
                }
            }

            log("Expected Total Distance: " + expectedTotal + " km");
            log("Data Loss: " + (expectedTotal - highwayDistance) + " km (due to race condition)");
        }

        updateStatus("Stopped", Color.RED);
        updateButtonStates();
    }
     //reset 
    private void resetSimulation() {
        if (simulationRunning) {
            stopSimulation();
        }

        highwayDistance = 0;
        if (vehicles != null) {
            for (SimulatedVehicle vehicle : vehicles) {
                if (vehicle != null) {
                    vehicle.resetDistance();
                }
            }
        }

        log("Simulation RESET - All counters cleared");
        updateCounterDisplay();
        updateButtonStates();
    }

    private void refuelAllVehicles() {
        if (vehicles == null) return;

        int refueled = 0;
        for (SimulatedVehicle vehicle : vehicles) {
            if (vehicle != null) {
                try {
                    if (vehicle.getVehicle() instanceof FuelConsumable) {
                        double fuelAmount = getRefuelAmount(vehicle.getName());
                        ((FuelConsumable) vehicle.getVehicle()).refuel(fuelAmount);
                        vehicle.setOutOfFuel(false);
                        refueled++;
                    }
                } catch (InvalidOperationException ex) {
                    log("Error refueling " + vehicle.getName() + ": " + ex.getMessage());
                }
            }
        }
        if (refueled > 0) {
            log("Refueled " + refueled + " vehicles");
        }
    }

    private double getRefuelAmount(String vehicleType) {
        switch (vehicleType) {
            case "Car": return 50;
            case "Bus": return 200;
            case "Truck": return 80;
            case "Airplane": return 1000;
            case "CargoShip": return 500;
            default: return 50;
        }
    }

    private void refuelVehicle(SimulatedVehicle vehicle) {
        try {
            if (vehicle.getVehicle() instanceof FuelConsumable) {
                double fuelAmount = getRefuelAmount(vehicle.getName());
                ((FuelConsumable) vehicle.getVehicle()).refuel(fuelAmount);
                vehicle.setOutOfFuel(false);
                log("Refueled: " + vehicle.getName() + " with " + fuelAmount + " units");
            }
        } catch (InvalidOperationException ex) {
            log("Error refueling " + vehicle.getName() + ": " + ex.getMessage());
        }
    }

    private void updateButtonStates() {
        boolean hasVehicles = vehicles != null && !vehicles.isEmpty();
        startBtn.setEnabled(hasVehicles && !simulationRunning);
        pauseBtn.setEnabled(hasVehicles && simulationRunning && !paused);
        resumeBtn.setEnabled(hasVehicles && simulationRunning && paused);
        stopBtn.setEnabled(hasVehicles && simulationRunning);
        resetBtn.setEnabled(hasVehicles && !simulationRunning);
        refuelBtn.setEnabled(hasVehicles && simulationRunning);
        syncCheckBox.setEnabled(!simulationRunning);
    }

    private void updateCounterDisplay() {
        SwingUtilities.invokeLater(() -> {
            counterLabel.setText("<html><b>Highway Distance Counter:</b> <font color='" +
                    (syncCheckBox.isSelected() ? "green" : "red") + "'>" +
                    highwayDistance + " km</font></html>");
        });
    }

    private void updateStatus(String status, Color color) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Status: " + status);
            statusLabel.setForeground(color);
        });
    }

    private void log(String message) {
        SwingUtilities.invokeLater(() -> {
            logArea.append("[" + new SimpleDateFormat("HH:mm:ss").format(new Date()) + "] " + message + "\n");
            logArea.setCaretPosition(logArea.getDocument().getLength());
        });
    }

    private class SimulatedVehicle implements Runnable {
        private Vehicle vehicle;
        private String name;
        private Color color;
        private Thread thread;
        private volatile boolean running = false;
        private volatile boolean outOfFuel = false;
        private JLabel displayLabel;
        private double distanceTraveled = 0;

        public SimulatedVehicle(Vehicle vehicle, String name, Color color) {
            this.vehicle = vehicle;
            this.name = name;
            this.color = color;
        }

        public void start() {
            if (running) return;
            running = true;
            thread = new Thread(this, name + "-Thread");
            thread.start();
        }

        public void stopVehicle() {
            running = false;
            if (thread != null) {
                thread.interrupt();
            }
        }

        @Override
        public void run() {
            while (running && !Thread.currentThread().isInterrupted()) {
                try {
                    // Check if simulation is paused
                    while (paused && running) {
                        synchronized (Simulator.this) {
                            Simulator.this.wait(100);
                        }
                        if (!running) break;
                    }

                    if (!running) break;

                    // Check fuel level
                    if (vehicle instanceof FuelConsumable) {
                        FuelConsumable fc = (FuelConsumable) vehicle;
                        if (fc.getFuelLevel() <= 0.1) { // Small threshold for floating point
                            if (!outOfFuel) {
                                outOfFuel = true;
                                log("" + name + " is OUT OF FUEL - waiting for refuel");
                            }
                            Thread.sleep(1000);
                            continue;
                        }
                    }

                    outOfFuel = false;

                    // Simulate movement (1 km/sec)
                    Thread.sleep(1000); 

                    if (vehicle instanceof FuelConsumable) {
                        try {
                            ((FuelConsumable) vehicle).consumeFuel(1);
                        } catch (InsufficientFuelException e) {
                            outOfFuel = true;
                            continue;
                        }
                    }

                    distanceTraveled += 1;
                    if (syncCheckBox.isSelected()) {
                        // With synchronization - using ReentrantLock
                        lock.lock();
                        try {
                            int temp = highwayDistance;
                            Thread.yield(); 
                            highwayDistance = temp + 1;
                        } finally {
                            lock.unlock();
                        }
                    } else {
                        // Without synchronization - cause race condition
                        int temp = highwayDistance;
                        Thread.yield(); 
                        highwayDistance = temp + 1;
                    }

                    updateDisplay();
                    updateCounterDisplay();

                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    log("Error in " + name + ": " + e.getMessage());
                }
            }
        }

        private void updateDisplay() {
            SwingUtilities.invokeLater(() -> {
                if (displayLabel != null) {
                    displayLabel.setText(getDisplayInfo());
                }
            });
        }

        public String getDisplayInfo() {
            StringBuilder sb = new StringBuilder();
            sb.append("<html>");
            sb.append("<b>Model:</b> ").append(vehicle.getModel()).append("<br>");
            sb.append("<b>Distance:</b> ").append(String.format("%.0f", distanceTraveled)).append(" km<br>");
            sb.append("<b>Speed:</b> ").append(vehicle.getMaxSpeed()).append(" km/h<br>");

            if (vehicle instanceof FuelConsumable) {
                FuelConsumable fc = (FuelConsumable) vehicle;
                sb.append("<b>Fuel:</b> ").append(String.format("%.1f", fc.getFuelLevel())).append(" L<br>");
            }

            sb.append("<br><b>Status:</b> ");
            if (outOfFuel) {
                sb.append("<font color='red'><b>OUT OF FUEL</b></font>");
            } else if (paused) {
                sb.append("<font color='orange'><b>PAUSED</b></font>");
            } else {
                sb.append("<font color='green'><b>RUNNING</b></font>");
            }

            sb.append("</html>");
            return sb.toString();
        }

        // Getters and setters
        public Vehicle getVehicle() { return vehicle; }
        public String getName() { return name; }
        public Color getColor() { return color; }
        public void setDisplayLabel(JLabel label) { this.displayLabel = label; }
        public void setOutOfFuel(boolean outOfFuel) { this.outOfFuel = outOfFuel; }
        public double getDistanceTraveled() { return distanceTraveled; }
        public void resetDistance() { this.distanceTraveled = 0; }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new Simulator().setVisible(true);
        });
    }
}