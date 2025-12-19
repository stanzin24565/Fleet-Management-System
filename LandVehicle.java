public abstract class LandVehicle extends Vehicle {
    private int numWheels;

    public int getNumWheels() {
        return numWheels;
    }

    public LandVehicle(String id, String model, double maxSpeed, int numWheels) throws InvalidOperationException {
        super(id, model, maxSpeed);
        this.numWheels = numWheels;
    }

    @Override
    public double estimateJourneyTime(double distance) {
        double baseTime = distance / getMaxSpeed();
        return baseTime * 1.1; // 10% more time for traffic
    }
    @Override
    public abstract void move(double distance) throws InvalidOperationException , InsufficientFuelException;

    @Override
    public abstract double calculateFuelEfficiency();


}