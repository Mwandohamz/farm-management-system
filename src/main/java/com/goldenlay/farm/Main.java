package com.goldenlay.farm;

import com.goldenlay.farm.exceptions.CropNotMatureException;
import com.goldenlay.farm.exceptions.InsufficientFoodException;
import com.goldenlay.farm.exceptions.InvalidQuantityException;
import com.goldenlay.farm.manager.Farm;
import com.goldenlay.farm.manager.FarmManager;
import com.goldenlay.farm.model.Animal;
import com.goldenlay.farm.model.Crop;
import com.goldenlay.farm.model.animals.Chicken;
import com.goldenlay.farm.model.animals.Cow;
import com.goldenlay.farm.model.animals.Sheep;
import com.goldenlay.farm.model.crops.Corn;
import com.goldenlay.farm.model.crops.Vegetables;
import com.goldenlay.farm.model.crops.Wheat;

import java.util.Scanner;

/**
 * Console entry point. A thin menu loop - all the actual farm logic
 * lives in Farm/FarmManager and the model classes, this class just
 * reads input, calls the right method, and prints the result (or a
 * friendly message if an exception was thrown).
 */
public class Main {

    private static final Scanner SC = new Scanner(System.in);
    private static final FarmManager MANAGER = new FarmManager();
    private static Farm currentFarm;

    public static void main(String[] args) {
        System.out.println("=== Goldenlay Farm Management System ===");
        currentFarm = MANAGER.getOrCreateFarm("Main Farm");

        boolean running = true;
        while (running) {
            printMenu();
            String choice = SC.nextLine().trim();
            try {
                switch (choice) {
                    case "1" -> addAnimal();
                    case "2" -> addCrop();
                    case "3" -> restockFood();
                    case "4" -> feedAnimal();
                    case "5" -> growCrops();
                    case "6" -> harvestCrop();
                    case "7" -> sellProduct();
                    case "8" -> System.out.println(currentFarm.report());
                    case "9" -> simulateDays();
                    case "10" -> switchOrCreateFarm();
                    case "0" -> running = false;
                    default -> System.out.println("Not a valid option, try again.");
                }
            } catch (InvalidQuantityException | InsufficientFoodException | CropNotMatureException e) {
                // Exactly the three custom exceptions the brief asks us to handle,
                // in feeding, harvesting, and selling.
                System.out.println("Action failed: " + e.getMessage());
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number.");
            } catch (IllegalArgumentException e) {
                System.out.println(e.getMessage());
            }
        }
        System.out.println("Goodbye from " + currentFarm.getName() + "!");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("-- Farm: " + currentFarm.getName()
            + " | Food in storage: " + currentFarm.getFoodInventory() + "kg"
            + " | Total profit: ZMW " + String.format("%.2f", currentFarm.getTotalProfit()) + " --");
        System.out.println("1. Add animal");
        System.out.println("2. Add crop");
        System.out.println("3. Restock farm food");
        System.out.println("4. Feed animal");
        System.out.println("5. Grow crops (advance one day)");
        System.out.println("6. Harvest crop");
        System.out.println("7. Sell product");
        System.out.println("8. View farm report");
        System.out.println("9. Simulate multiple days (bonus)");
        System.out.println("10. Create / switch farm (bonus)");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    private static void addAnimal() {
        System.out.print("Animal type (cow/chicken/sheep): ");
        String type = SC.nextLine().trim().toLowerCase();
        System.out.print("Name: ");
        String name = SC.nextLine().trim();
        Animal animal = switch (type) {
            case "cow" -> new Cow(name);
            case "chicken" -> new Chicken(name);
            case "sheep" -> new Sheep(name);
            default -> null;
        };
        if (animal == null) {
            System.out.println("Unknown animal type: " + type);
            return;
        }
        currentFarm.addAnimal(animal);
        System.out.println("Added " + animal);
    }

    private static void addCrop() {
        System.out.print("Crop type (wheat/corn/vegetables): ");
        String type = SC.nextLine().trim().toLowerCase();
        System.out.print("Name: ");
        String name = SC.nextLine().trim();
        Crop crop = switch (type) {
            case "wheat" -> new Wheat(name);
            case "corn" -> new Corn(name);
            case "vegetables" -> new Vegetables(name);
            default -> null;
        };
        if (crop == null) {
            System.out.println("Unknown crop type: " + type);
            return;
        }
        currentFarm.addCrop(crop);
        System.out.println("Added " + crop);
    }

    private static void restockFood() throws InvalidQuantityException {
        System.out.print("Amount of food to add to storage (kg): ");
        double amount = Double.parseDouble(SC.nextLine().trim());
        currentFarm.restockFood(amount);
        System.out.println("Storage now holds " + currentFarm.getFoodInventory() + "kg of food.");
    }

    private static void feedAnimal() throws InvalidQuantityException, InsufficientFoodException {
        System.out.print("Animal id: ");
        int id = Integer.parseInt(SC.nextLine().trim());
        System.out.print("Feed amount (kg): ");
        double amount = Double.parseDouble(SC.nextLine().trim());
        String product = currentFarm.feedAnimal(id, amount);
        Animal animal = currentFarm.findAnimal(id).orElseThrow();
        animal.makeSound();
        System.out.println(animal.getName() + " was fed " + amount + "kg and produced more " + product + ".");
    }

    private static void growCrops() {
        currentFarm.growAllCrops();
        System.out.println("All crops on " + currentFarm.getName() + " advanced by one day.");
    }

    private static void harvestCrop() throws CropNotMatureException {
        System.out.print("Crop id: ");
        int id = Integer.parseInt(SC.nextLine().trim());
        String product = currentFarm.harvestCrop(id);
        System.out.println("Harvested! Product: " + product);
    }

    private static void sellProduct() throws InvalidQuantityException {
        System.out.print("Entity id (animal or crop): ");
        int id = Integer.parseInt(SC.nextLine().trim());
        System.out.print("Quantity to sell: ");
        int qty = Integer.parseInt(SC.nextLine().trim());
        double profit = currentFarm.sell(id, qty);
        System.out.printf("Sold %d unit(s). Profit: ZMW %.2f%n", qty, profit);
    }

    /** Bonus: simulate days passing - crops grow and animals get fed automatically. */
    private static void simulateDays() throws InvalidQuantityException {
        System.out.print("How many days to simulate? ");
        int days = Integer.parseInt(SC.nextLine().trim());
        System.out.print("Daily feed ration per animal (kg): ");
        double ration = Double.parseDouble(SC.nextLine().trim());

        for (int day = 1; day <= days; day++) {
            currentFarm.growAllCrops();
            for (Animal animal : currentFarm.getAnimals()) {
                try {
                    currentFarm.feedAnimal(animal.getId(), ration);
                } catch (InsufficientFoodException e) {
                    System.out.println("Day " + day + ": could not auto-feed "
                        + animal.getName() + " - " + e.getMessage());
                }
            }
            System.out.println("Day " + day + " complete: crops grew, animals fed their daily ration.");
        }
    }

    private static void switchOrCreateFarm() {
        System.out.print("Farm name to switch to or create: ");
        String name = SC.nextLine().trim();
        currentFarm = MANAGER.getOrCreateFarm(name);
        System.out.println("Now managing farm: " + name);
    }
}
