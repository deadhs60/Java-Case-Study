package smartvehicle;

public class ElectricVehicle extends Vehicle {
    private double batteryPercent;

    public ElectricVehicle(String vehicleId, String modelName, String vehicleType,
                           double mileageKm, double serviceIntervalKm, String status,
                           double batteryPercent) {
        super(vehicleId, modelName, vehicleType, mileageKm, serviceIntervalKm, status);
        setBatteryPercent(batteryPercent);
    }

    public double getBatteryPercent() {
        return batteryPercent;
    }

    public final void setBatteryPercent(double batteryPercent) {
        if (batteryPercent < 0.0 || batteryPercent > 100.0) {
            throw new IllegalArgumentException("Battery percentage must be between 0 and 100.");
        }
        this.batteryPercent = batteryPercent;
    }

    @Override
    public void recordTrip(double distanceKm) {
        super.recordTrip(distanceKm);
        double drain = distanceKm * 0.25; // Sample smart drain rate: 0.25% per km
        this.batteryPercent = Math.max(0.0, this.batteryPercent - drain);
    }

    @Override
    public String getPowerSummary() {
        return String.format("EV Battery: %.1f%%", batteryPercent);
    }

    @Override
    public String getSmartAlert() {
        if (batteryPercent <= 15.0) {
            return "LOW BATTERY";
        }
        if (isServiceDue()) {
            return "SERVICE DUE";
        }
        return "HEALTHY";
    }
}