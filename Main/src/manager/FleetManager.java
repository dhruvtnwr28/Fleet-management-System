package manager;

import interfaces.CargoCarrier;
import interfaces.PassengerCarrier;
import vehicles.*;
import interfaces.FuelConsumable;
import interfaces.Maintainable;
import exceptions.InvalidOperationException;
import exceptions.InsufficientFuelException;
import java.io.*;
import java.util.*;

public class FleetManager {
    private List<Vehicle> fleet = new ArrayList<>();

    public void addVehicle(Vehicle v) throws InvalidOperationException {
        for (Vehicle veh : fleet) {
            if (veh.getId().equals(v.getId())) {
                throw new InvalidOperationException("Duplicate ID");
            }
        }
        fleet.add(v);
    }

    public void removeVehicle(String id) throws InvalidOperationException {
        Vehicle toRemove = null;
        for (Vehicle v : fleet) {
            if (v.getId().equals(id)) {
                toRemove = v;
                break;
            }
        }
        if (toRemove == null) {
            throw new InvalidOperationException("Vehicle not found");
        }
        fleet.remove(toRemove);
    }

    public void startAllJourneys(double distance) {
        for (Vehicle v : fleet) {
            try {
                v.move(distance);
            } catch (Exception e) {
                System.out.println("Error for " + v.getId() + ": " + e.getMessage());
            }
        }
    }

    public double getTotalFuelConsumption(double distance) {
        double total = 0;
        for (Vehicle v : fleet) {
            if (v instanceof FuelConsumable) {
                try {
                    total += ((FuelConsumable) v).consumeFuel(distance);
                } catch (InsufficientFuelException e) {
                    System.out.println("Insufficient fuel for " + v.getId());
                }
            }
        }
        return total;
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
            if (type.isInstance(v)) {
                result.add(v);
            }
        }
        return result;
    }

    public void sortFleetByEfficiency() {
        Collections.sort(fleet);
    }

    public String generateReport() {
        StringBuilder report = new StringBuilder();
        report.append("Total vehicles: ").append(fleet.size()).append("\n");
        report.append("Cars: ").append(searchByType(Car.class).size()).append("\n");
        report.append("Trucks: ").append(searchByType(Truck.class).size()).append("\n");
        report.append("Buses: ").append(searchByType(Bus.class).size()).append("\n");
        report.append("Airplanes: ").append(searchByType(Airplane.class).size()).append("\n");
        report.append("CargoShips: ").append(searchByType(CargoShip.class).size()).append("\n");

        double totalEfficiency = 0;
        double totalMileage = 0;
        int needingMaintenance = 0;
        for (Vehicle v : fleet) {
            totalEfficiency += v.calculateFuelEfficiency();
            totalMileage += v.getCurrentMileage();
            if (v instanceof Maintainable && ((Maintainable) v).needsMaintenance()) {
                needingMaintenance++;
            }
        }
        double avgEfficiency = fleet.isEmpty() ? 0 : totalEfficiency / fleet.size();
        report.append("Average efficiency: ").append(avgEfficiency).append(" km/l\n");
        report.append("Total mileage: ").append(totalMileage).append(" km\n");
        report.append("Vehicles needing maintenance: ").append(needingMaintenance).append("\n");
        return report.toString();
    }

    public void saveToFile(String filename) {
        try (PrintWriter writer = new PrintWriter(new File(filename))) {
            for (Vehicle v : fleet) {
                String type = v.getClass().getSimpleName();
                writer.print(type + "," + v.getId() + "," + v.getModel() + "," + v.getMaxSpeed() + ",");
                if (v instanceof LandVehicle) {
                    writer.print(((LandVehicle) v).getNumWheels() + ",");
                } else if (v instanceof AirVehicle) {
                    writer.print(((AirVehicle) v).getMaxAltitude() + ",");
                } else if (v instanceof WaterVehicle) {
                    writer.print(((WaterVehicle) v).hasSail() + ",");
                }
                if (v instanceof FuelConsumable) {
                    writer.print(((FuelConsumable) v).getFuelLevel() + ",");
                } else {
                    writer.print("0,");
                }
                if (v instanceof PassengerCarrier) {
                    writer.print(((PassengerCarrier) v).getPassengerCapacity() + "," + ((PassengerCarrier) v).getCurrentPassengers() + ",");
                } else {
                    writer.print("0,0,");
                }
                if (v instanceof CargoCarrier) {
                    writer.print(((CargoCarrier) v).getCargoCapacity() + "," + ((CargoCarrier) v).getCurrentCargo() + ",");
                } else {
                    writer.print("0,0,");
                }
                writer.print(v.getCurrentMileage() + ",");
                if (v instanceof Maintainable) {
                    if (v instanceof Car) {
                        writer.print(((Car) v).getLastMaintenanceMileage() + "," + ((Car) v).isMaintenanceNeeded());
                    } else if (v instanceof Truck) {
                        writer.print(((Truck) v).getLastMaintenanceMileage() + "," + ((Truck) v).isMaintenanceNeeded());
                    } else if (v instanceof Bus) {
                        writer.print(((Bus) v).getLastMaintenanceMileage() + "," + ((Bus) v).isMaintenanceNeeded());
                    } else if (v instanceof Airplane) {
                        writer.print(((Airplane) v).getLastMaintenanceMileage() + "," + ((Airplane) v).isMaintenanceNeeded());
                    } else if (v instanceof CargoShip) {
                        writer.print(((CargoShip) v).getLastMaintenanceMileage() + "," + ((CargoShip) v).isMaintenanceNeeded());
                    }
                } else {
                    writer.print("0,false");
                }
                writer.println();
            }
        } catch (IOException e) {
            System.out.println("Error saving file: " + e.getMessage());
        }
    }
}


