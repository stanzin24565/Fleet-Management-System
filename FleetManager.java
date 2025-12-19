import java.util.*;
import java.io.*;
import java.util.stream.Collectors;

public class FleetManager {
    private List<Vehicle> fleet;          // List of all vehicles
    private Set<String> distinctModels;   // Set to store unique model names
    private TreeSet<String> sortedModels; // Sorted set for alphabetical order of models

    // Constructor initializes empty collections
    public FleetManager() {
        fleet = new ArrayList<>();
        distinctModels = new HashSet<>();
        sortedModels = new TreeSet<>();
    }

    public void addVehicle(Vehicle v) throws InvalidOperationException {
        // Check for duplicate vehicle IDs
        for (Vehicle vehicle : fleet) {
            if (vehicle.getId().equals(v.getId())) {
                throw new InvalidOperationException("Vehicle ID already exists: " + v.getId());
            }
        }
        // Add vehicle and update model sets
        fleet.add(v);
        distinctModels.add(v.getModel());
        sortedModels.add(v.getModel());
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        Iterator<Vehicle> iterator = fleet.iterator();
        while (iterator.hasNext()) {
            Vehicle v = iterator.next();
            if (v.getId().equals(id)) {
                iterator.remove();
                updateModelSets(); // Rebuild model lists after removal
                return;
            }
        }
        throw new InvalidOperationException("Vehicle not found: " + id);
    }

    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Fleet Report:\n");
        report.append("Total vehicles: ").append(fleet.size()).append("\n");

        // Count number of each type of vehicle
        int cars = 0, trucks = 0, buses = 0, airplanes = 0, ships = 0;
        for (Vehicle v : fleet) {
            if (v instanceof Car) cars++;
            else if (v instanceof Truck) trucks++;
            else if (v instanceof Bus) buses++;
            else if (v instanceof Airplane) airplanes++;
            else if (v instanceof CargoShip) ships++;
        }

        report.append("Cars: ").append(cars).append("\n");
        report.append("Trucks: ").append(trucks).append("\n");
        report.append("Buses: ").append(buses).append("\n");
        report.append("Airplanes: ").append(airplanes).append("\n");
        report.append("CargoShips: ").append(ships).append("\n");

        // Calculate total mileage and average efficiency
        double totalMileage = 0;
        double totalEfficiency = 0;
        int countEfficiency = 0;

        for (Vehicle v : fleet) {
            totalMileage += v.getCurrentMileage();
            totalEfficiency += v.calculateFuelEfficiency();
            countEfficiency++;
        }

        double avgEfficiency = countEfficiency > 0 ? totalEfficiency / countEfficiency : 0;
        report.append("Total mileage: ").append(totalMileage).append(" km\n");
        report.append("Average fuel efficiency: ").append(avgEfficiency).append(" km/l\n");

        // Count vehicles needing maintenance
        int needMaintenance = 0;
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable && ((Maintainable) v).needsMaintenance()) {
                needMaintenance++;
            }
        }
        report.append("Vehicles needing maintenance: ").append(needMaintenance).append("\n");

        return report.toString();
    }


    public void saveToFile(String filename) { saveToEnhancedFile(filename); }
    public void loadFromFile(String filename) { loadFromEnhancedFile(filename); }

    private void updateModelSets() {
        distinctModels.clear();
        sortedModels.clear();
        for (Vehicle v : fleet) {
            distinctModels.add(v.getModel());
            sortedModels.add(v.getModel());
        }
    }

    // Sorting methods

    //Sorts vehicles by fuel efficiency (ascending order)
    public void sortFleetByEfficiency() {
        Collections.sort(fleet, (v1, v2) ->
                Double.compare(v1.calculateFuelEfficiency(), v2.calculateFuelEfficiency()));
    }

    //Sorts vehicles by maximum speed (descending order)
    public void sortFleetByMaxSpeed() {
        Collections.sort(fleet, (v1, v2) ->
                Double.compare(v2.getMaxSpeed(), v1.getMaxSpeed()));
    }

    // vehicles alphabetically by model name
    public void sortFleetByModel() {
        Collections.sort(fleet, (v1, v2) ->
                v1.getModel().compareToIgnoreCase(v2.getModel()));
    }

    // Finding fastest and slowest vehicles
    public Vehicle getFastestVehicle() {
        if (fleet.isEmpty()) return null;
        return Collections.max(fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }

    public Vehicle getSlowestVehicle() {
        if (fleet.isEmpty()) return null;
        return Collections.min(fleet, Comparator.comparingDouble(Vehicle::getMaxSpeed));
    }


    public String generateEnhancedReport() {
        StringBuilder report = new StringBuilder();
        report.append(" ENHANCED FLEET REPORT \n");
        report.append("Total vehicles: ").append(fleet.size()).append("\n");
        report.append("Distinct models: ").append(distinctModels.size()).append("\n");

        // Count number of vehicles by type using streams
        Map<String, Long> typeCount = fleet.stream()
                .collect(Collectors.groupingBy(v -> {
                    if (v instanceof Car) return "Car";
                    else if (v instanceof Truck) return "Truck";
                    else if (v instanceof Bus) return "Bus";
                    else if (v instanceof Airplane) return "Airplane";
                    else if (v instanceof CargoShip) return "CargoShip";
                    else return "Unknown";
                }, Collectors.counting()));

        // Display counts by type
        for (Map.Entry<String, Long> entry : typeCount.entrySet()) {
            report.append(entry.getKey()).append("s: ").append(entry.getValue()).append("\n");
        }

        // Display sorted model info
        report.append("\n--- Model Information ---\n");
        report.append("Alphabetically sorted models: ").append(String.join(", ", sortedModels)).append("\n");

        // Speed summary
        if (!fleet.isEmpty()) {
            Vehicle fastest = getFastestVehicle();
            Vehicle slowest = getSlowestVehicle();
            report.append("\n--- Speed Analysis ---\n");
            report.append("Fastest: ").append(fastest.getModel()).append(" (")
                    .append(fastest.getMaxSpeed()).append(" km/h)\n");
            report.append("Slowest: ").append(slowest.getModel()).append(" (")
                    .append(slowest.getMaxSpeed()).append(" km/h)\n");
        }

        // Fuel efficiency summary
        double avgEfficiency = fleet.stream()
                .mapToDouble(Vehicle::calculateFuelEfficiency)
                .average()
                .orElse(0.0);
        report.append("\n--- Efficiency Analysis ---\n");
        report.append("Average fuel efficiency: ").append(String.format("%.2f", avgEfficiency)).append(" km/l\n");

        // Maintenance summary
        long needMaintenance = fleet.stream()
                .filter(v -> v instanceof Maintainable)
                .filter(v -> ((Maintainable) v).needsMaintenance())
                .count();
        report.append("Vehicles needing maintenance: ").append(needMaintenance).append("\n");

        return report.toString();
    }

    // File Operations

    public void saveToEnhancedFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new FileWriter(filename))) {
            writer.println("Type,ID,Model,MaxSpeed,FuelLevel,Efficiency,MaintenanceNeeded,AdditionalData");

            for (Vehicle veh : fleet) {
                String type = "";
                String additionalData = "";

                // Identify vehicle type and write specific attributes
                if (veh instanceof Car) {
                    Car car = (Car) veh;
                    type = "Car";
                    additionalData = String.format("%d,%d,%d",
                            car.getNumWheels(), car.getPassengerCapacity(), car.getCurrentPassengers());
                } else if (veh instanceof Truck) {
                    Truck truck = (Truck) veh;
                    type = "Truck";
                    additionalData = String.format("%d,%.2f,%.2f",
                            truck.getNumWheels(), truck.getCargoCapacity(), truck.getCurrentCargo());
                } else if (veh instanceof Bus) {
                    Bus bus = (Bus) veh;
                    type = "Bus";
                    additionalData = String.format("%d,%.2f,%.2f,%d,%d",
                            bus.getNumWheels(), bus.getCargoCapacity(), bus.getCurrentCargo(),
                            bus.getPassengerCapacity(), bus.getCurrentPassengers());
                } else if (veh instanceof Airplane) {
                    Airplane airplane = (Airplane) veh;
                    type = "Airplane";
                    additionalData = String.format("%.2f,%.2f,%.2f,%d,%d",
                            airplane.getMaxAltitude(), airplane.getCargoCapacity(), airplane.getCurrentCargo(),
                            airplane.getPassengerCapacity(), airplane.getCurrentPassengers());
                } else if (veh instanceof CargoShip) {
                    CargoShip ship = (CargoShip) veh;
                    type = "CargoShip";
                    additionalData = String.format("%b,%.2f,%.2f",
                            ship.hasSail(), ship.getCargoCapacity(), ship.getCurrentCargo());
                }

                String maintenanceStatus = (veh instanceof Maintainable)
                        ? String.valueOf(((Maintainable) veh).needsMaintenance())
                        : "false";

                String fuelLevel = (veh instanceof FuelConsumable)
                        ? String.format("%.2f", ((FuelConsumable) veh).getFuelLevel())
                        : "0";

                String line = String.format("%s,%s,%s,%.2f,%s,%.2f,%s,%s",
                        type, veh.getId(), veh.getModel(), veh.getMaxSpeed(),
                        fuelLevel, veh.calculateFuelEfficiency(), maintenanceStatus, additionalData);
                writer.println(line);
            }
            System.out.println("Fleet data successfully saved to: " + filename);
        } catch (IOException e) {
            System.out.println("Error saving to file: " + e.getMessage());
        }
    }


    public void loadFromEnhancedFile(String filename) {
        int loadedCount = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(filename))) {
            String line = reader.readLine(); // Skip header
            if (line == null || !line.contains("Type")) {
                System.out.println("Invalid file format: missing header");
                return;
            }

            while ((line = reader.readLine()) != null) {
                try {
                    String[] parts = line.split(",");
                    if (parts.length < 7) continue;

                    String type = parts[0];
                    String id = parts[1];
                    String model = parts[2];
                    double maxSpeed = Double.parseDouble(parts[3]);
                    double fuelLevel = Double.parseDouble(parts[4]);
                    boolean maintenanceNeeded = Boolean.parseBoolean(parts[6]);

                    // Recreate vehicle from CSV line
                    Vehicle vehicle = createVehicleFromCSV(type, parts, id, model, maxSpeed);
                    if (vehicle != null) {
                        if (vehicle instanceof FuelConsumable)
                            ((FuelConsumable) vehicle).refuel(fuelLevel);
                        if (maintenanceNeeded && vehicle instanceof Maintainable)
                            ((Maintainable) vehicle).scheduleMaintenance();

                        fleet.add(vehicle);
                        distinctModels.add(model);
                        sortedModels.add(model);
                        loadedCount++;
                    }
                } catch (Exception e) {
                    System.out.println("Error processing line: " + line);
                }
            }
            System.out.println("Successfully loaded " + loadedCount + " vehicles from: " + filename);
        } catch (IOException e) {
            System.out.println("Error loading from file: " + e.getMessage());
        }
    }

    private Vehicle createVehicleFromCSV(String type, String[] parts, String id, String model, double maxSpeed) {
        try {
            switch (type) {
                case "Car":
                    Car car = new Car(id, model, maxSpeed,
                            Integer.parseInt(parts[7]), 0, Integer.parseInt(parts[8]));
                    car.boardPassengers(Integer.parseInt(parts[9]));
                    return car;

                case "Truck":
                    Truck truck = new Truck(id, model, maxSpeed,
                            Integer.parseInt(parts[7]), 0, Double.parseDouble(parts[8]));
                    truck.loadCargo(Double.parseDouble(parts[9]));
                    return truck;

                case "Bus":
                    Bus bus = new Bus(id, model, maxSpeed,
                            Integer.parseInt(parts[7]), 0, Integer.parseInt(parts[10]),
                            Double.parseDouble(parts[8]));
                    bus.loadCargo(Double.parseDouble(parts[9]));
                    bus.boardPassengers(Integer.parseInt(parts[11]));
                    return bus;

                case "Airplane":
                    Airplane airplane = new Airplane(id, model, maxSpeed,
                            Double.parseDouble(parts[7]), Double.parseDouble(parts[8]), Integer.parseInt(parts[10]));
                    airplane.loadCargo(Double.parseDouble(parts[9]));
                    airplane.boardPassengers(Integer.parseInt(parts[11]));
                    return airplane;

                case "CargoShip":
                    return new CargoShip(id, model, maxSpeed,
                            Double.parseDouble(parts[8]), Boolean.parseBoolean(parts[7]));

                default:
                    System.out.println("Unknown vehicle type: " + type);
                    return null;
            }
        } catch (Exception e) {
            System.out.println("Error creating vehicle of type " + type + ": " + e.getMessage());
            return null;
        }
    }


    public Set<String> getDistinctModels() { return new HashSet<>(distinctModels); }
    public TreeSet<String> getSortedModels() { return new TreeSet<>(sortedModels); }
    public List<Vehicle> getFleet() { return new ArrayList<>(fleet); }


    public void startAllJourneys(double distance) {
        for (Vehicle v : fleet) {
            try {
                v.move(distance);
            } catch (InvalidOperationException | InsufficientFuelException e) {
                System.out.println("Error moving vehicle " + v.getId() + ": " + e.getMessage());
            }
        }
    }

    public double getTotalFuelConsumption(double distance) {
        double fuel = 0.0;
        for (Vehicle v : fleet) {
            if (v instanceof FuelConsumable) {
                try {
                    fuel += ((FuelConsumable) v).consumeFuel(distance);
                } catch (InsufficientFuelException e) {
                    System.out.println("Insufficient fuel for vehicle " + v.getId());
                }
            }
        }
        return fuel;
    }

    public void maintainAll() {
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable && ((Maintainable) v).needsMaintenance()) {
                ((Maintainable) v).performMaintenance();
            }
        }
    }


    public List<Vehicle> searchByType(Class<?> type) {
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (type.isInstance(v)) result.add(v);
        }
        return result;
    }

    public List<Vehicle> getVehiclesNeedingMaintenance() {
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (v instanceof Maintainable && ((Maintainable) v).needsMaintenance()) {
                result.add(v);
            }
        }
        return result;
    }
}
