package org.example.zoo.service;

import org.example.zoo.domain.Animal;
import org.springframework.stereotype.Component;

@Component
public class BasicHealthInspector implements HealthInspector {
    @Override
    public boolean isHealthy(Animal animal) {
        return animal.isHealthy();
    }
}
