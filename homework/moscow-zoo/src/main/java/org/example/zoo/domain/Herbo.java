package org.example.zoo.domain;

public abstract class Herbo extends Animal {
    private final int kindnessLevel; // 0..10

    protected Herbo(String name, int foodKgPerDay, boolean healthy, int kindnessLevel) {
        super(name, foodKgPerDay, healthy);
        if (kindnessLevel < 0 || kindnessLevel > 10) {
            throw new IllegalArgumentException("Kindness level must be between 0 and 10");
        }
        this.kindnessLevel = kindnessLevel;
    }

    public int getKindnessLevel() {
        return kindnessLevel;
    }

    public boolean isSuitableForContact() {
        return kindnessLevel > 5;
    }
}
