class CargoShip extends WaterVehicle implements CargoCarrier, Maintainable, FuelConsumable {
    private double cargoCapacity;
    private double currentCargo;
    private boolean maintenanceNeeded;
    private double fuelLevel;
    private boolean isFueled;

    public CargoShip(String id, String model, double maxSpeed , double cargoCapacity ,boolean hasSail) throws InvalidOperationException {
        super(id, model, maxSpeed, hasSail);
        this.cargoCapacity = 50000.0;
        this.currentCargo = 0.0;
        this.maintenanceNeeded = false;
        this.isFueled = !hasSail;
        this.fuelLevel = isFueled ? 0.0 : -1; // -1 indicates no fuel needed
    }
    @Override
    public void move(double distance) throws InvalidOperationException, InsufficientFuelException {
        if (distance < 0) {
            throw new InvalidOperationException("Distance cannot be negative");
        }
        System.out.println("Sailing with cargo...");
        if (isFueled) {
            double fuelRequired = distance / calculateFuelEfficiency();
            if (fuelLevel < fuelRequired) {
                throw new InsufficientFuelException("Not enough fuel to move the cargo ship");
            }
            fuelLevel -= fuelRequired;
        }
        addMileage(distance);
        if (getCurrentMileage() > 10000) {
            maintenanceNeeded = true;
        }
    }

    @Override
    public double calculateFuelEfficiency() {
        if (isFueled) {
            return 4.0; // 4 km/l
        } else {
            return 0; // No fuel consumption for sail-powered ships
        }
    }
    // CargoCarrier methods
    @Override
    public void loadCargo(double weight) throws OverloadException {
        if (currentCargo + weight > cargoCapacity) {
            throw new OverloadException("Cannot load cargo: capacity exceeded");
        }
        currentCargo += weight;
    }

    @Override
    public void unloadCargo(double weight) throws InvalidOperationException {
        if (weight > currentCargo) {
            throw new InvalidOperationException("Cannot unload more than current cargo");
        }
        currentCargo -= weight;
    }

    @Override
    public double getCargoCapacity() {
        return cargoCapacity;
    }

    @Override
    public double getCurrentCargo() {
        return currentCargo;
    }

    // Maintainable methods
    @Override
    public void scheduleMaintenance() {
        maintenanceNeeded = true;
    }
    @Override
    public boolean needsMaintenance() {
        return maintenanceNeeded;
    }

    @Override
    public void performMaintenance() {
        maintenanceNeeded = false;
        System.out.println("Cargo ship maintenance performed.");
    }

    // FuelConsumable methods (only if fueled)
    @Override
    public void refuel(double amount) throws InvalidOperationException {
        if (!isFueled) {
            throw new InvalidOperationException("This ship does not require fuel");
        }
        if (amount <= 0) {
            throw new InvalidOperationException("Fuel amount must be positive");
        }
        fuelLevel += amount;
    }

    @Override
    public double getFuelLevel() {
        return isFueled ? fuelLevel : 0;
    }
    @Override
    public double consumeFuel(double distance) throws InsufficientFuelException {
        if (!isFueled) {
            return 0;
        }
        double fuelNeeded = distance / calculateFuelEfficiency();
        if (fuelLevel < fuelNeeded) {
            throw new InsufficientFuelException("Not enough fuel");
        }
        fuelLevel -= fuelNeeded;
        return fuelNeeded;
    }
}