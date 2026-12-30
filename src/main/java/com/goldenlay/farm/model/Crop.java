package com.goldenlay.farm.model;

import com.goldenlay.farm.actions.ActionType;
import com.goldenlay.farm.exceptions.CropNotMatureException;
import com.goldenlay.farm.exceptions.InvalidQuantityException;
import com.goldenlay.farm.interfaces.Sellable;

/**
 * Any plant grown on the farm. Concrete crops (Wheat, Corn, Vegetables)
 * each decide how long they take to mature and how much one harvest
 * yields.
 */
public abstract class Crop extends FarmEntity implements Sellable {

    private int growthDays;
    private final int daysToMature;
    private boolean mature;

    protected Crop(String name, double unitPrice, int daysToMature) {
        super(name, unitPrice);
        this.daysToMature = daysToMature;
    }

    /** How many product units one harvest yields for this crop. */
    protected abstract int harvestYield();

    /** Advances this crop by one day of growth. */
    public void grow() {
        if (mature) {
            return;
        }
        growthDays++;
        if (growthDays >= daysToMature) {
            mature = true;
        }
    }

    public boolean isMature() {
        return mature;
    }

    public int getGrowthDays() {
        return growthDays;
    }

    public int getDaysToMature() {
        return daysToMature;
    }

    /**
     * Harvests the crop. Validates maturity first (encapsulation
     * example straight from the brief: "crop cannot be harvested
     * before maturity"), then yields product into stock and resets the
     * crop so it can be grown again.
     */
    public String harvest() throws CropNotMatureException {
        if (!mature) {
            throw new CropNotMatureException(
                getName() + " is not ready to harvest yet (" + growthDays
                    + "/" + daysToMature + " days grown).");
        }
        int yield = harvestYield();
        addStock(yield);
        logAction(ActionType.HARVEST, yield);
        mature = false;
        growthDays = 0;
        return produce();
    }

    @Override
    public double sell(int quantity) throws InvalidQuantityException {
        return sellFromStock(quantity);
    }
}
