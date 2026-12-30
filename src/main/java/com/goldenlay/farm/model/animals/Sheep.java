package com.goldenlay.farm.model.animals;

import com.goldenlay.farm.model.Animal;

/** A wool sheep - produces Wool. */
public class Sheep extends Animal {

    private static final double UNIT_PRICE = 80.0; // ZMW per kg of wool
    private static final int YIELD = 2;              // kg of wool per feeding

    public Sheep(String name) {
        super(name, UNIT_PRICE);
    }

    @Override
    public void makeSound() {
        System.out.println(getName() + " says: Baa!");
    }

    @Override
    protected int yieldPerProduction() {
        return YIELD;
    }

    @Override
    protected String productName() {
        return "Wool";
    }
}
