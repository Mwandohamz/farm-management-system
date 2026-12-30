package com.goldenlay.farm.actions;

import java.time.LocalDate;

/**
 * A single recorded event in a FarmEntity's life (it was fed, harvested,
 * or sold). This is the "composition" piece of the design: every
 * FarmEntity *has a* list of these rather than *being* one.
 */
public class Action {

    private final ActionType actionType;
    private final LocalDate date;
    private final int quantity;

    public Action(ActionType actionType, LocalDate date, int quantity) {
        this.actionType = actionType;
        this.date = date;
        this.quantity = quantity;
    }

    public ActionType getActionType() {
        return actionType;
    }

    public LocalDate getDate() {
        return date;
    }

    public int getQuantity() {
        return quantity;
    }

    @Override
    public String toString() {
        return String.format("[%s] %s - qty: %d", date, actionType, quantity);
    }
}
