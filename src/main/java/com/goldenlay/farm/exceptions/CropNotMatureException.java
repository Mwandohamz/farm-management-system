package com.goldenlay.farm.exceptions;

/**
 * Thrown when someone tries to harvest a crop before it has finished
 * growing.
 */
public class CropNotMatureException extends Exception {

    public CropNotMatureException(String message) {
        super(message);
    }
}
