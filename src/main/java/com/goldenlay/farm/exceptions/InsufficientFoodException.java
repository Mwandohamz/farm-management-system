package com.goldenlay.farm.exceptions;

/**
 * Thrown when an operation needs more food in a farm's storage than is
 * currently available (e.g. trying to feed an animal more food than the
 * farm has stocked).
 */
public class InsufficientFoodException extends Exception {

    public InsufficientFoodException(String message) {
        super(message);
    }
}
