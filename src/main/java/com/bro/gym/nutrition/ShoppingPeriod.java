package com.bro.gym.nutrition;

public enum ShoppingPeriod {
    DAY(1),
    WEEK(7),
    MONTH(30);

    private final int days;

    ShoppingPeriod(int days) {
        this.days = days;
    }

    public int days() {
        return days;
    }
}