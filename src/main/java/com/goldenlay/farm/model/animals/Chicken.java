package com.goldenlay.farm.model.animals;

import com.goldenlay.farm.model.Animal;

/** A laying hen - produces Eggs. */
public class Chicken extends Animal {

    private static final double UNIT_PRICE = 3.0; // ZMW per egg
    private static final int YIELD = 5;            // eggs per feeding

    public Chicken(String name) {
        super(name, UNIT_PRICE);
    }

    @Override
    public void makeSound() {
        System.out.println(getName() + " says: Cluck cluck!");
    }

    @Override
    protected int yieldPerProduction() {
        return YIELD;
    }

    @Override
    protected String productName() {
        return "Eggs";
    }
}
