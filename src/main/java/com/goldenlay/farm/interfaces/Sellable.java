package com.goldenlay.farm.interfaces;

import com.goldenlay.farm.exceptions.InvalidQuantityException;

/**
 * Anything on the farm that can be sold for a profit implements this -
 * every Animal (selling its product) and every Crop (selling its harvest)
 * does.
 */
public interface Sellable {

    /**
     * Sells {@code quantity} units of whatever this entity produces.
     *
     * @param quantity how many units to sell; must be greater than zero
     *                 and no more than what's currently in stock
     * @return the profit earned from the sale
     * @throws InvalidQuantityException if quantity is not positive, or
     *         exceeds the available stock
     */
    double sell(int quantity) throws InvalidQuantityException;
}
