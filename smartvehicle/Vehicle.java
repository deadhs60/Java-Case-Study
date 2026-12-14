package smartvehicle;

public abstract class Vehicle {
    private final String vehicleId;
    private String modelName;
    private String vehicleType;
    private double mileageKm;
    private double serviceIntervalKm;
    private String status;

    public Vehicle(String vehicleId, String modelName, String vehicleType,
                   double mileageKm, double serviceIntervalKm, String status) {
        if (vehicleId == null || vehicleId.isBlank()) {
            throw new IllegalArgumentException("Vehicle ID cannot be blank.");
        }
        this.vehicleId = vehicleId.trim().toUpperCase();
        updateCommonDetails(modelName, vehicleType, mileageKm, serviceIntervalKm, status);
    }

    public final void updateCommonDetails(String modelName, String vehicleType,
                                              double mileageKm, double serviceIntervalKm, String status) {
        if (modelName == null || modelName.isBlank()) {
            throw new IllegalArgumentException("Model name cannot be blank.");
        }
        if (vehicleType == null || vehicleType.isBlank()) {
            throw new IllegalArgumentException("Vehicle type cannot be blank.");
        }
        if (mileageKm < 0) {
            throw new IllegalArgumentException("Mileage cannot be negative.");
        }
        if (serviceIntervalKm <= 0) {
            throw new IllegalArgumentException("Service interval must be greater than 0 km.");
        }
        if (status == null || status.isBlank()) {
            throw new IllegalArgumentException("Status cannot be blank.");
        }
        this.modelName = modelName.trim();
        this.vehicleType = vehicleType.trim();
        this.mileageKm = mileageKm;
        this.serviceIntervalKm = serviceIntervalKm;
        this.status = status.trim();
    }

    public void recordTrip(double distanceKm) {
        if (distanceKm <= 0) {
            throw new IllegalArgumentException("Trip distance must be positive.");
        }
        this.mileageKm += distanceKm;
    }

    public boolean isServiceDue() {
        return (mileageKm % serviceIntervalKm) >= (serviceIntervalKm * 0.9) || mileageKm >= serviceIntervalKm;
    }

    public abstract String getPowerSummary();

    public abstract String getSmartAlert();

    public String getVehicleId() {
        return vehicleId;
    }

    public String getModelName() {
        return modelName;
    }

    public String getVehicleType() {
        return vehicleType;
    }

    public double getMileageKm() {
        return mileageKm;
    }

    public double getServiceIntervalKm() {
        return serviceIntervalKm;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        if (status != null && !status.isBlank()) {
            this.status = status.trim();
        }
    }
}