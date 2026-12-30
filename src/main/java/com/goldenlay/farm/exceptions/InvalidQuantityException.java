package com.goldenlay.farm.exceptions;

/**
 * Thrown whenever a quantity supplied by the user doesn't make sense for
 * the operation being performed - for example a feed amount that isn't
 * greater than zero, or trying to sell more units than are in stock.
 */
public class InvalidQuantityException extends Exception {

    public InvalidQuantityException(String message) {
        super(message);
    }
}
