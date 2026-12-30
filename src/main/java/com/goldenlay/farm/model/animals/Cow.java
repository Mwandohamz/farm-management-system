package com.goldenlay.farm.model.animals;

import com.goldenlay.farm.model.Animal;

/** A dairy cow - produces Milk. */
public class Cow extends Animal {

    private static final double UNIT_PRICE = 15.0; // ZMW per litre of milk
    private static final int YIELD = 10;            // litres of milk per feeding

    public Cow(String name) {
        super(name, UNIT_PRICE);
    }

    @Override
    public void makeSound() {
        System.out.println(getName() + " says: Moo!");
    }

    @Override
    protected int yieldPerProduction() {
        return YIELD;
    }

    @Override
    protected String productName() {
        return "Milk";
    }
}
