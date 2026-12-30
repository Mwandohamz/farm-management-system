package com.goldenlay.farm.model.crops;

import com.goldenlay.farm.model.Crop;

/**
 * Mixed vegetables - produces (unsurprisingly) Vegetables. Matures
 * fastest of the three crops, after 3 days of growth.
 */
public class Vegetables extends Crop {

    private static final double UNIT_PRICE = 10.0; // ZMW per unit
    private static final int DAYS_TO_MATURE = 3;
    private static final int YIELD = 30;             // units per harvest

    public Vegetables(String name) {
        super(name, UNIT_PRICE, DAYS_TO_MATURE);
    }

    @Override
    public String produce() {
        return "Vegetables";
    }

    @Override
    protected int harvestYield() {
        return YIELD;
    }
}
