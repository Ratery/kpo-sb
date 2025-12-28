package org.example.zoo.domain;

import java.util.Objects;

public class Thing implements IInventory {
    private final String name;
    private int inventoryNumber;

    public Thing(String name) {
        this.name = Objects.requireNonNull(name, "name");
    }

    public String getName() {
        return name;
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
        return "%s (№%d)".formatted(name, inventoryNumber);
    }
}
