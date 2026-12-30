package com.goldenlay.farm.manager;

import com.goldenlay.farm.exceptions.CropNotMatureException;
import com.goldenlay.farm.exceptions.InsufficientFoodException;
import com.goldenlay.farm.exceptions.InvalidQuantityException;
import com.goldenlay.farm.model.Animal;
import com.goldenlay.farm.model.Crop;
import com.goldenlay.farm.model.FarmEntity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

/**
 * One farm's animals, crops, food storage, and running profit. A
 * FarmManager can hold several of these at once (see FarmManager) -
 * that is how this design satisfies the "manage multiple farms" bonus.
 */
public class Farm {

    private final String name;
    private final List<Animal> animals = new ArrayList<>();
    private final List<Crop> crops = new ArrayList<>();
    private double foodInventory = 0.0;
    private double totalProfit = 0.0;

    public Farm(String name) {
        this.name = name;
    }

    public String getName() {
        return name;
    }

    public void addAnimal(Animal animal) {
        animals.add(animal);
    }

    public void addCrop(Crop crop) {
        crops.add(crop);
    }

    public List<Animal> getAnimals() {
        return animals;
    }

    public List<Crop> getCrops() {
        return crops;
    }

    public Optional<Animal> findAnimal(int id) {
        return animals.stream().filter(a -> a.getId() == id).findFirst();
    }

    public Optional<Crop> findCrop(int id) {
        return crops.stream().filter(c -> c.getId() == id).findFirst();
    }

    private Optional<FarmEntity> findSellable(int id) {
        Optional<Animal> a = findAnimal(id);
        if (a.isPresent()) {
            return Optional.of(a.get());
        }
        return findCrop(id).map(c -> c);
    }

    public double getFoodInventory() {
        return foodInventory;
    }

    /** Adds food to the farm's shared storage. */
    public void restockFood(double amount) throws InvalidQuantityException {
        if (amount <= 0) {
            throw new InvalidQuantityException(
                "Restock amount must be greater than 0 (got " + amount + ").");
        }
        foodInventory += amount;
    }

    /**
     * Feeds an animal out of the farm's shared food storage, then has
     * it produce. This is where InsufficientFoodException fires if the
     * farm simply doesn't have enough food stocked.
     */
    public String feedAnimal(int animalId, double amount)
            throws InvalidQuantityException, InsufficientFoodException {
        Animal animal = findAnimal(animalId)
            .orElseThrow(() -> new IllegalArgumentException("No animal with id " + animalId));
        if (amount > foodInventory) {
            throw new InsufficientFoodException(
                "Not enough food in storage to feed " + animal.getName() + ": need "
                    + amount + "kg, only " + foodInventory + "kg in storage.");
        }
        animal.feed(amount);               // validates amount > 0, logs FEED
        foodInventory -= amount;
        return animal.produce();           // adds yield to stock, returns product name
    }

    public void growAllCrops() {
        crops.forEach(Crop::grow);
    }

    public String harvestCrop(int cropId) throws CropNotMatureException {
        Crop crop = findCrop(cropId)
            .orElseThrow(() -> new IllegalArgumentException("No crop with id " + cropId));
        return crop.harvest();
    }

    public double sell(int entityId, int quantity) throws InvalidQuantityException {
        FarmEntity entity = findSellable(entityId)
            .orElseThrow(() -> new IllegalArgumentException("No sellable entity with id " + entityId));
        double profit = (entity instanceof Animal animal) ? animal.sell(quantity)
            : ((Crop) entity).sell(quantity);
        totalProfit += profit;
        return profit;
    }

    public double getTotalProfit() {
        return totalProfit;
    }

    public String report() {
        StringBuilder sb = new StringBuilder();
        sb.append("===== Farm Report: ").append(name).append(" =====\n");
        sb.append(String.format("Food in storage: %.1fkg%n", foodInventory));

        sb.append("-- Animals --\n");
        if (animals.isEmpty()) {
            sb.append("  (none)\n");
        }
        for (Animal a : animals) {
            sb.append("  ").append(a).append("\n");
            for (var action : a.getHistory()) {
                sb.append("     ").append(action).append("\n");
            }
        }

        sb.append("-- Crops --\n");
        if (crops.isEmpty()) {
            sb.append("  (none)\n");
        }
        for (Crop c : crops) {
            sb.append("  ").append(c)
              .append(c.isMature() ? " [MATURE - ready to harvest]"
                                    : " [growing " + c.getGrowthDays() + "/" + c.getDaysToMature() + " days]")
              .append("\n");
            for (var action : c.getHistory()) {
                sb.append("     ").append(action).append("\n");
            }
        }

        sb.append(String.format("Total profit so far: ZMW %.2f%n", totalProfit));
        return sb.toString();
    }
}
