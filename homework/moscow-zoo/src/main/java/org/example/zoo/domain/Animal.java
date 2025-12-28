package org.example.zoo.domain;

import java.util.Objects;

public abstract class Animal implements IAlive, IInventory {
    private final String name;
    private final int foodKgPerDay;
    private boolean healthy;
    private int inventoryNumber;

    protected Animal(String name, int foodKgPerDay, boolean healthy) {
        this.name = Objects.requireNonNull(name, "name");
        if (foodKgPerDay <= 0) {
            throw new IllegalArgumentException("Food consumption must be positive");
        }
        this.foodKgPerDay = foodKgPerDay;
        this.healthy = healthy;
    }

    public String getName() {
        return name;
    }

    @Override
    public int getFoodKgPerDay() {
        return foodKgPerDay;
    }

    public boolean isHealthy() {
        return healthy;
    }

    public void markHealthy(boolean healthy) {
        this.healthy = healthy;
    }

    @Override
    public int getInventoryNumber() {
        return inventoryNumber;
    }

    public void setInventoryNumber(int inventoryNumber) {
        if (inventoryNumber <= 0) {
            throw new IllegalArgumentException("Inventory number must be positive");
        }
        this.inventoryNumber = inventoryNumber;
    }

    @Override
    public String toString() {
        return "%s (№%d, %d кг/день)".formatted(name, inventoryNumber, foodKgPerDay);
    }
}
