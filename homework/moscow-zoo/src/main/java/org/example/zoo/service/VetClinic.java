package org.example.zoo.service;

import org.example.zoo.domain.Animal;
import org.springframework.stereotype.Component;

@Component
public class VetClinic {
    private final HealthInspector healthInspector;

    public VetClinic(HealthInspector healthInspector) {
        this.healthInspector = healthInspector;
    }

    public boolean canAdmit(Animal animal) {
        return healthInspector.isHealthy(animal);
    }
}
