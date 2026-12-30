package com.goldenlay.farm.model.crops;

import com.goldenlay.farm.model.Crop;

/** Corn - produces CornCobs, matures after 4 days of growth. */
public class Corn extends Crop {

    private static final double UNIT_PRICE = 8.0; // ZMW per cob
    private static final int DAYS_TO_MATURE = 4;
    private static final int YIELD = 40;            // cobs per harvest

    public Corn(String name) {
        super(name, UNIT_PRICE, DAYS_TO_MATURE);
    }

    @Override
    public String produce() {
        return "CornCobs";
    }

    @Override
    protected int harvestYield() {
        return YIELD;
    }
}
