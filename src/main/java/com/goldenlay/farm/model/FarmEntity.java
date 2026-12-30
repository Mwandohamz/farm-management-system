package com.goldenlay.farm.model;

import com.goldenlay.farm.actions.Action;
import com.goldenlay.farm.actions.ActionType;
import com.goldenlay.farm.exceptions.InvalidQuantityException;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * Base class for everything that can live on a farm: an animal or a
 * crop. Holds the identity (id/name), the shared selling mechanics, and
 * the action history every entity keeps - this is where the
 * abstraction + encapsulation requirements live.
 */
public abstract class FarmEntity {

    // Static counter -> every entity that is ever created gets its own
    // unique id, farm-wide, with no two entities ever colliding.
    private static int nextId = 1001;

    private final int id;
    private String name;
    private final double unitPrice;
    private int availableStock;
    private final List<Action> history = new ArrayList<>();

    protected FarmEntity(String name, double unitPrice) {
        setName(name);
        this.unitPrice = unitPrice;
        this.id = nextId++;
    }

    /** Returns the label of the product this entity yields, e.g. "Milk". */
    public abstract String produce();

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("Name cannot be blank.");
        }
        this.name = name.trim();
    }

    public int getAvailableStock() {
        return availableStock;
    }

    protected void addStock(int quantity) {
        this.availableStock += quantity;
    }

    /**
     * Shared selling logic used by both Animal and Crop: validates the
     * quantity, deducts it from stock, logs the sale, and returns the
     * profit earned.
     */
    protected double sellFromStock(int quantity) throws InvalidQuantityException {
        if (quantity <= 0) {
            throw new InvalidQuantityException(
                "Quantity to sell must be greater than 0 (got " + quantity + ").");
        }
        if (quantity > availableStock) {
            throw new InvalidQuantityException(
                "Cannot sell " + quantity + " unit(s) of " + name
                    + " - only " + availableStock + " in stock.");
        }
        availableStock -= quantity;
        double profit = quantity * unitPrice;
        logAction(ActionType.SELL, quantity);
        return profit;
    }

    protected void logAction(ActionType type, int quantity) {
        history.add(new Action(type, LocalDate.now(), quantity));
    }

    /** Read-only view of everything that has ever happened to this entity. */
    public List<Action> getHistory() {
        return Collections.unmodifiableList(history);
    }

    @Override
    public String toString() {
        return String.format("#%d %s (%s) - stock: %d",
            id, name, getClass().getSimpleName(), availableStock);
    }
}
