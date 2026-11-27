import java.io.IOException;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.logging.FileHandler;
import java.util.logging.Logger;
import java.util.logging.SimpleFormatter;

public class Main {
    private static final Logger LOGGER = Logger.getLogger(Fuel3.class.getName());

    public static void main(String[] args) {
        setupLogger("222Proj.Log");

        Scanner input = new Scanner(System.in);
        input.useLocale(Locale.US);
        Locale.setDefault(Locale.US);

        List<Fuel3> cars = new ArrayList<>();
        int numberOfCars = 3;

        for (int i = 1; i <= numberOfCars; i++) {
            System.out.println("\n--- Enter details for Car " + i + " ---");
            System.out.print("Enter car type: ");
            String carType = input.nextLine();

            System.out.print("Enter start kilometers: ");
            double startKms = input.nextDouble();

            System.out.print("Enter end kilometers: ");
            double endKms = input.nextDouble();

            System.out.print("Enter liters used: ");
            double litersUsed = input.nextDouble();

            System.out.print("Enter price per liter: ");
            double pricePerLiter = input.nextDouble();
            input.nextLine();

            cars.add(new Fuel3(carType, startKms, endKms, litersUsed, pricePerLiter));
        }

        FuelConsumptionStrategy mpgStrategy = new MPGStrategy();
        FuelConsumptionStrategy lp100KmStrategy = new LP100KmStrategy();
        FuelConsumptionStrategy kmPerLiterLambda = (distance, fuelUsed) -> fuelUsed == 0 ? 0 : distance / fuelUsed;

        StringBuilder report = new StringBuilder();
        report.append("\nGas Mileage Calculations\n");
        report.append("---------------------------------------------------------------------------------------------------\n");
        report.append(String.format("%-18s %-10s %-10s %-10s %-10s %-10s %-10s %-10s %-10s %-10s%n",
                "Car Type", "Start KM", "End KM", "Distance", "Liters", "Price", "Cost", "MPG", "L/100KM", "KM/L"));
        report.append("---------------------------------------------------------------------------------------------------\n");

        cars.forEach(car -> {
            double distance = car.calcDistance();
            double cost = car.totalCost();

            car.setReadingMethod(mpgStrategy);
            double mpg = car.calculate();

            car.setReadingMethod(lp100KmStrategy);
            double lPer100Km = car.calculate();

            car.setReadingMethod(kmPerLiterLambda);
            double kmPerLiter = car.calculate();

            report.append(String.format("%-18s %-10.1f %-10.1f %-10.1f %-10.1f %-10.1f %-10.1f %-10.1f %-10.1f %-10.1f%n",
                    car.getCarType(),
                    car.getStartKms(),
                    car.getEndKms(),
                    distance,
                    car.getLitersUsed(),
                    car.getPricePerLiter(),
                    cost,
                    mpg,
                    lPer100Km,
                    kmPerLiter));
        });

        report.append("---------------------------------------------------------------------------------------------------\n");

        String finalOutput = report.toString();
        System.out.println(finalOutput);
        LOGGER.info(finalOutput);

        input.close();
    }

    private static void setupLogger(String fileName) {
        try {
            FileHandler fileHandler = new FileHandler(fileName, true);
            fileHandler.setFormatter(new SimpleFormatter());
            LOGGER.addHandler(fileHandler);
            LOGGER.setUseParentHandlers(false);
        } catch (IOException e) {
            System.err.println("Error setting up log file: " + e.getMessage());
        }
    }
}
