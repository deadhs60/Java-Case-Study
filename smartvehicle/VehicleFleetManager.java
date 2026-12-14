package smartvehicle;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

public class VehicleFleetManager {
    private final List<Vehicle> fleet = new ArrayList<>();

    public VehicleFleetManager() {
        seedFleet();
    }

    private void seedFleet() {
        fleet.add(new ElectricVehicle("VEH101", "Nexon EV Max", "SUV", 14200, 15000, "Active", 78.0));
        fleet.add(new FuelVehicle("VEH102", "City Sedan", "Sedan", 28500, 30000, "Active", 64.0));
        fleet.add(new ElectricVehicle("VEH103", "E-Transit Van", "Commercial", 9800, 10000, "Active", 12.0));
        fleet.add(new FuelVehicle("VEH104", "Cargo Hauler", "Truck", 45200, 45000, "Maintenance", 42.0));
        fleet.add(new ElectricVehicle("VEH105", "Volt Roadster", "Hatchback", 6100, 12000, "Active", 91.0));
    }

    public boolean addVehicle(Vehicle vehicle) {
        if (vehicle == null) {
            throw new IllegalArgumentException("Vehicle object cannot be null.");
        }
        if (findById(vehicle.getVehicleId()) != null) {
            return false;
        }
        fleet.add(vehicle);
        return true;
    }

    public boolean updateVehicle(String id, String modelName, String vehicleType,
                                 double mileageKm, double serviceIntervalKm,
                                 String status, boolean isElectric, double energyPercent) {
        Vehicle existing = findById(id);
        if (existing == null) {
            return false;
        }

        int index = fleet.indexOf(existing);
        Vehicle replacement = isElectric
                ? new ElectricVehicle(existing.getVehicleId(), modelName, vehicleType, mileageKm, serviceIntervalKm, status, energyPercent)
                : new FuelVehicle(existing.getVehicleId(), modelName, vehicleType, mileageKm, serviceIntervalKm, status, energyPercent);

        fleet.set(index, replacement);
        return true;
    }

    public boolean deleteVehicle(String id) {
        Vehicle existing = findById(id);
        if (existing == null) {
            return false;
        }
        return fleet.remove(existing);
    }

    public boolean logTrip(String id, double distanceKm) {
        Vehicle v = findById(id);
        if (v == null) {
            return false;
        }
        v.recordTrip(distanceKm);
        return true;
    }

    public Vehicle findById(String id) {
        if (id == null) {
            return null;
        }
        String target = id.trim().toUpperCase(Locale.ROOT);
        for (Vehicle v : fleet) {
            if (v.getVehicleId().equalsIgnoreCase(target)) {
                return v;
            }
        }
        return null;
    }

    public List<Vehicle> search(String keyword) {
        if (keyword == null || keyword.isBlank()) {
            return Collections.unmodifiableList(fleet);
        }
        String q = keyword.trim().toLowerCase(Locale.ROOT);
        List<Vehicle> result = new ArrayList<>();
        for (Vehicle v : fleet) {
            if (v.getVehicleId().toLowerCase(Locale.ROOT).contains(q)
                    || v.getModelName().toLowerCase(Locale.ROOT).contains(q)
                    || v.getVehicleType().toLowerCase(Locale.ROOT).contains(q)
                    || v.getStatus().toLowerCase(Locale.ROOT).contains(q)
                    || v.getSmartAlert().toLowerCase(Locale.ROOT).contains(q)) {
                result.add(v);
            }
        }
        return result;
    }

    public List<Vehicle> getAllVehicles() {
        return Collections.unmodifiableList(fleet);
    }

    public int getTotalCount() {
        return fleet.size();
    }

    public int getActiveCount() {
        int count = 0;
        for (Vehicle v : fleet) {
            if ("Active".equalsIgnoreCase(v.getStatus())) {
                count++;
            }
        }
        return count;
    }

    public int getAlertCount() {
        int count = 0;
        for (Vehicle v : fleet) {
            if (!"HEALTHY".equalsIgnoreCase(v.getSmartAlert())) {
                count++;
            }
        }
        return count;
    }
}