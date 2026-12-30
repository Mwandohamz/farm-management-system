package com.goldenlay.farm.model.crops;

import com.goldenlay.farm.model.Crop;

/** Wheat - produces Grain, matures after 5 days of growth. */
public class Wheat extends Crop {

    private static final double UNIT_PRICE = 12.0; // ZMW per unit of grain
    private static final int DAYS_TO_MATURE = 5;
    private static final int YIELD = 50;             // units of grain per harvest

    public Wheat(String name) {
        super(name, UNIT_PRICE, DAYS_TO_MATURE);
    }

    @Override
    public String produce() {
        return "Grain";
    }

    @Override
    protected int harvestYield() {
        return YIELD;
    }
}
