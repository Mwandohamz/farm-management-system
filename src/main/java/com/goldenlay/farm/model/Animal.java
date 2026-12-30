package com.goldenlay.farm.model;

import com.goldenlay.farm.actions.ActionType;
import com.goldenlay.farm.exceptions.InvalidQuantityException;
import com.goldenlay.farm.interfaces.Sellable;

/**
 * Any living creature on the farm. Concrete animals (Cow, Chicken,
 * Sheep) each decide what sound they make and how much product one
 * feeding yields.
 */
public abstract class Animal extends FarmEntity implements Sellable {

    protected Animal(String name, double unitPrice) {
        super(name, unitPrice);
    }

    /** Each animal makes its own sound - this is the polymorphism hook. */
    public abstract void makeSound();

    /** How many product units one feeding cycle yields for this animal. */
    protected abstract int yieldPerProduction();

    /** The label of the product this animal yields, e.g. "Milk". */
    protected abstract String productName();

    /**
     * Feeds the animal. The actual check for whether the farm has
     * enough food in storage happens one level up, in Farm - this
     * method only validates that the amount itself makes sense.
     */
    public void feed(double amount) throws InvalidQuantityException {
        if (amount <= 0) {
            throw new InvalidQuantityException(
                "Feed amount must be greater than 0 (got " + amount + ").");
        }
        logAction(ActionType.FEED, (int) Math.round(amount));
    }

    @Override
    public String produce() {
        addStock(yieldPerProduction());
        return productName();
    }

    @Override
    public double sell(int quantity) throws InvalidQuantityException {
        return sellFromStock(quantity);
    }
}
