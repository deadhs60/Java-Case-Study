package smartvehicle;

public class FuelVehicle extends Vehicle {
    private double fuelPercent;

    public FuelVehicle(String vehicleId, String modelName, String vehicleType,
                       double mileageKm, double serviceIntervalKm, String status,
                       double fuelPercent) {
        super(vehicleId, modelName, vehicleType, mileageKm, serviceIntervalKm, status);
        setFuelPercent(fuelPercent);
    }

    public double getFuelPercent() {
        return fuelPercent;
    }

    public final void setFuelPercent(double fuelPercent) {
        if (fuelPercent < 0.0 || fuelPercent > 100.0) {
            throw new IllegalArgumentException("Fuel percentage must be between 0 and 100.");
        }
        this.fuelPercent = fuelPercent;
    }

    @Override
    public void recordTrip(double distanceKm) {
        super.recordTrip(distanceKm);
        double burn = distanceKm * 0.20; // Sample smart fuel usage: 0.20% tank per km
        this.fuelPercent = Math.max(0.0, this.fuelPercent - burn);
    }

    @Override
    public String getPowerSummary() {
        return String.format("Fuel Level: %.1f%%", fuelPercent);
    }

    @Override
    public String getSmartAlert() {
        if (fuelPercent <= 15.0) {
            return "LOW FUEL";
        }
        if (isServiceDue()) {
            return "SERVICE DUE";
        }
        return "HEALTHY";
    }
}