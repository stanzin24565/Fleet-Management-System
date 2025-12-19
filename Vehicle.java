// Vehicle.java
public abstract class Vehicle {
    private String id;
    private String model;
    private double maxSpeed;
    private double currentMileage;

    public Vehicle(String id, String model, double maxSpeed) throws InvalidOperationException {
        if (id == null || id.isEmpty()) {
            throw new InvalidOperationException("ID cannot be empty");
        }
        this.id = id;
        this.model = model;
        this.maxSpeed = maxSpeed;
        this.currentMileage = 0.0;
    }

    public abstract void move(double distance) throws InvalidOperationException, InsufficientFuelException;
    public abstract double calculateFuelEfficiency();
    public abstract double estimateJourneyTime(double distance);

    public void displayInfo() {
        System.out.printf("ID: %s, Model: %s, Max Speed: %.2f km/h, Current Mileage: %.2f km%n",
                id, model, maxSpeed, currentMileage);
    }

    public double getCurrentMileage() {
        return currentMileage;
    }

    public String getId() {
        return id;
    }

    // Add to Vehicle.java
    protected void addMileage(double distance) {
        this.currentMileage += distance;
    }

    public double getMaxSpeed() {
        return maxSpeed;
    }
    public String getModel() {
        return model;
    }

}