package org.example.zoo.service;

import org.example.zoo.domain.Animal;

public interface HealthInspector {
    boolean isHealthy(Animal animal);
}
