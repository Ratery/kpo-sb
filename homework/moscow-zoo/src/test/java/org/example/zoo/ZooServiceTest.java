package org.example.zoo;

import org.example.zoo.domain.*;
import org.example.zoo.service.BasicHealthInspector;
import org.example.zoo.service.InventoryNumberGenerator;
import org.example.zoo.service.VetClinic;
import org.example.zoo.service.ZooService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ZooServiceTest {

    private ZooService zooService;

    @BeforeEach
    void setUp() {
        zooService = new ZooService(new VetClinic(new BasicHealthInspector()), new InventoryNumberGenerator());
    }

    @Test
    void admitsOnlyHealthyAnimals() {
        Animal healthyTiger = new Tiger("Амур", 8, true);
        Animal sickWolf = new Wolf("Грей", 5, false);

        assertTrue(zooService.admitAnimal(healthyTiger));
        assertFalse(zooService.admitAnimal(sickWolf));
        assertEquals(1, zooService.countAnimals());
    }

    @Test
    void calculatesTotalFoodRequirement() {
        zooService.admitAnimal(new Tiger("Амур", 8, true));
        zooService.admitAnimal(new Rabbit("Снежок", 2, true, 9));

        assertEquals(10, zooService.totalFoodRequirement());
    }

    @Test
    void selectsContactZooCandidatesByKindness() {
        Herbo friendlyMonkey = new Monkey("Чарли", 3, true, 7);
        Herbo shyRabbit = new Rabbit("Буся", 2, true, 3);

        zooService.admitAnimal(friendlyMonkey);
        zooService.admitAnimal(shyRabbit);

        List<Herbo> candidates = zooService.contactZooCandidates();
        assertEquals(1, candidates.size());
        assertEquals("Чарли", candidates.get(0).getName());
    }

    @Test
    void addsThingsToInventory() {
        zooService.addThing(new Table("Деревянный стол"));
        zooService.addThing(new Computer("ПК для кассы"));

        assertEquals(2, zooService.inventoryReport().size());
        assertTrue(zooService.inventoryReport().get(0).getInventoryNumber() > 0);
    }

    @Test
    void inventoryNumbersIncrement() {
        zooService.addThing(new Table("Стол"));
        zooService.admitAnimal(new Rabbit("Крош", 2, true, 6));

        List<Integer> numbers = zooService.inventoryReport().stream()
                .map(IInventory::getInventoryNumber)
                .sorted()
                .toList();

        assertEquals(List.of(1, 2), numbers);
    }
}
