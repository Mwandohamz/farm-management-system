package com.goldenlay.farm.manager;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Top-level entry point that can own several Farms at once (bonus
 * requirement: "Implement a FarmManager class to manage multiple
 * farms"), and can total profit across every farm it manages.
 */
public class FarmManager {

    private final Map<String, Farm> farms = new LinkedHashMap<>();

    /** Returns the named farm, creating it on first use. */
    public Farm getOrCreateFarm(String name) {
        return farms.computeIfAbsent(name, Farm::new);
    }

    public Farm getFarm(String name) {
        return farms.get(name);
    }

    public Map<String, Farm> getFarms() {
        return farms;
    }

    /** Bonus requirement: calculate total farm profit from selling products. */
    public double totalProfitAcrossFarms() {
        return farms.values().stream().mapToDouble(Farm::getTotalProfit).sum();
    }
}
