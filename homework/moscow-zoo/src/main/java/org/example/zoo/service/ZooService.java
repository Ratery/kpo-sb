package org.example.zoo.service;

import org.example.zoo.domain.Animal;
import org.example.zoo.domain.Herbo;
import org.example.zoo.domain.IInventory;
import org.example.zoo.domain.Thing;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class ZooService {
    private final VetClinic vetClinic;
    private final InventoryNumberGenerator numberGenerator;
    private final List<Animal> animals = new ArrayList<>();
    private final List<IInventory> inventoryItems = new ArrayList<>();

    public ZooService(VetClinic vetClinic, InventoryNumberGenerator numberGenerator) {
        this.vetClinic = vetClinic;
        this.numberGenerator = numberGenerator;
    }

    public boolean admitAnimal(Animal animal) {
        if (!vetClinic.canAdmit(animal)) {
            return false;
        }
        animal.setInventoryNumber(numberGenerator.next());
        animals.add(animal);
        inventoryItems.add(animal);
        return true;
    }

    public void addThing(Thing thing) {
        thing.setInventoryNumber(numberGenerator.next());
        inventoryItems.add(thing);
    }

    public int countAnimals() {
        return animals.size();
    }

    public int totalFoodRequirement() {
        return animals.stream().mapToInt(Animal::getFoodKgPerDay).sum();
    }

    public List<Herbo> contactZooCandidates() {
        return animals.stream()
                .filter(a -> a instanceof Herbo)
                .map(a -> (Herbo) a)
                .filter(Herbo::isSuitableForContact)
                .collect(Collectors.toList());
    }

    public List<IInventory> inventoryReport() {
        return Collections.unmodifiableList(new ArrayList<>(inventoryItems));
    }

    public List<Animal> animalsSnapshot() {
        return Collections.unmodifiableList(new ArrayList<>(animals));
    }
}
