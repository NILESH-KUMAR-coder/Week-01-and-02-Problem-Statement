import java.util.*;
import java.text.SimpleDateFormat;

public class ParkingLotManagement {

    static final int PARKING_SIZE = 500;
    static final double LOAD_FACTOR = 0.7;

    enum SpotStatus {
        EMPTY, OCCUPIED, DELETED
    }

    class ParkingSpot {
        String licensePlate;
        SpotStatus status;
        long entryTime;
        long exitTime;

        public ParkingSpot() {
            this.status = SpotStatus.EMPTY;
        }
    }

    private ParkingSpot[] parkingSpots;
    private int vehicleCount;
    private double totalProbes;
    private int totalEntries;
    private long peakHourStart;
    private long peakHourEnd;

    public ParkingLotManagement() {
        parkingSpots = new ParkingSpot[PARKING_SIZE];
        for (int i = 0; i < PARKING_SIZE; i++) {
            parkingSpots[i] = new ParkingSpot();
        }
        vehicleCount = 0;
        totalProbes = 0;
        totalEntries = 0;
        peakHourStart = 0;
        peakHourEnd = 0;
    }

    // Hash function to map license plate to a parking spot
    private int hash(String licensePlate) {
        return Math.abs(licensePlate.hashCode()) % PARKING_SIZE;
    }

    // Park a vehicle
    public String parkVehicle(String licensePlate) {
        int preferredSpot = hash(licensePlate);
        int probes = 0;
        int spot = preferredSpot;

        while (parkingSpots[spot].status == SpotStatus.OCCUPIED) {
            probes++;
            spot = (spot + 1) % PARKING_SIZE; // Linear probing
            if (probes >= PARKING_SIZE) {
                return "Parking lot is full!";
            }
        }

        parkingSpots[spot].licensePlate = licensePlate;
        parkingSpots[spot].status = SpotStatus.OCCUPIED;
        parkingSpots[spot].entryTime = System.currentTimeMillis();
        vehicleCount++;
        totalProbes += probes;
        totalEntries++;

        return "Assigned spot #" + spot + " (" + probes + " probes)";
    }

    // Exit a vehicle
    public String exitVehicle(String licensePlate) {
        for (int i = 0; i < PARKING_SIZE; i++) {
            if (parkingSpots[i].status == SpotStatus.OCCUPIED && parkingSpots[i].licensePlate.equals(licensePlate)) {
                long exitTime = System.currentTimeMillis();
                long duration = exitTime - parkingSpots[i].entryTime;
                double fee = calculateFee(duration);

                parkingSpots[i].status = SpotStatus.DELETED;
                vehicleCount--;
                peakHourStart = Math.max(peakHourStart, exitTime); // Update peak hour end
                peakHourEnd = Math.max(peakHourEnd, exitTime);

                return "Spot #" + i + " freed, Duration: " + formatDuration(duration) + ", Fee: $" + fee;
            }
        }
        return "Vehicle not found!";
    }

    // Calculate parking fee based on duration (simple example)
    private double calculateFee(long duration) {
        double ratePerHour = 5.0; // $5 per hour
        return (duration / (1000 * 60 * 60)) * ratePerHour;
    }

    // Format duration in hours and minutes
    private String formatDuration(long duration) {
        long hours = duration / (1000 * 60 * 60);
        long minutes = (duration % (1000 * 60 * 60)) / (1000 * 60);
        return hours + "h " + minutes + "m";
    }

    // Get parking statistics
    public String getStatistics() {
        double occupancy = (double) vehicleCount / PARKING_SIZE * 100;
        double avgProbes = totalEntries == 0 ? 0 : totalProbes / totalEntries;
        SimpleDateFormat sdf = new SimpleDateFormat("h:mm a");

        return String.format("Occupancy: %.2f%%, Avg Probes: %.2f, Peak Hour: %s - %s",
                occupancy, avgProbes, sdf.format(new Date(peakHourStart)), sdf.format(new Date(peakHourEnd)));
    }

    // Main method to simulate the parking system
    public static void main(String[] args) {
        ParkingLotManagement parkingLot = new ParkingLotManagement();

        System.out.println(parkingLot.parkVehicle("ABC-1234"));  // Assign a parking spot
        System.out.println(parkingLot.parkVehicle("ABC-1235"));
        System.out.println(parkingLot.parkVehicle("XYZ-9999"));
        System.out.println(parkingLot.exitVehicle("ABC-1234"));  // Exit vehicle and calculate fee
        System.out.println(parkingLot.getStatistics());  // Show parking statistics
    }
}