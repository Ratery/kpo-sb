package org.example.zoo.domain;

public abstract class Predator extends Animal {
    protected Predator(String name, int foodKgPerDay, boolean healthy) {
        super(name, foodKgPerDay, healthy);
    }
}
