package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FieldTest {

    private static Field newField() {
        return new Field(0, 0, 1, 1, 3, null);
    }

    private static Plant newPlant(float growthTimeSeconds, int waterConsumptionPerHour, int yield, ResourceType produce) {
        return new Plant(
                "Test",
                growthTimeSeconds,
                yield,
                produce,
                waterConsumptionPerHour,
                ResourceType.WHEAT_SEED,
                1,
                0);
    }

    @Test
    void canPlantRequiresWetFieldWithWater() {
        Field field = newField();
        Plant plant = newPlant(60f, 10, 1, ResourceType.WHEAT);

        assertFalse(field.canPlant(plant), "A dry or empty field without water should refuse planting");

        int filled = field.water();
        assertTrue(filled > 0, "Watering should add water to an empty field");
        assertEquals(filled, field.getWaterLevel());
        assertEquals(Field.FieldState.WET, field.getState());
        assertFalse(field.isThirsty());
        assertTrue(field.canPlant(plant));

        field.plant(plant);
        assertFalse(field.canPlant(newPlant(60f, 10, 1, ResourceType.WHEAT)),
                "Field already planted should refuse an additional plant");
    }

    @Test
    void updateGrowthConsumesWaterAndAdvancesPlant() {
        Field field = newField();
        field.water();
        Plant plant = newPlant(120f, 60, 3, ResourceType.WHEAT);
        field.plant(plant);

        field.updateGrowth(60f);

        assertEquals(0.5, field.getGrowthProgress(), 1e-3);
        assertEquals(40, field.getWaterLevel(),
                "Water consumption should match plant usage during growth");
        assertEquals(Field.FieldState.WET, field.getState());
    }

    @Test
    void harvestReturnsStackAndResetsField() {
        Field field = newField();
        field.water();
        Plant plant = newPlant(30f, 5, 4, ResourceType.CARROT);
        field.plant(plant);

        plant.setElapsedTime(999f); // force maturity
        assertTrue(field.canHarvest(), "Plant should be harvestable once mature");

        ResourceStack harvest = field.harvest();
        assertNotNull(harvest);
        assertEquals(ResourceType.CARROT, harvest.getType());
        assertEquals(4, harvest.getAmount());
        assertNull(field.getCurrentPlant());
        assertEquals(Field.CultivationState.EMPTY, field.getCultivationState());
        assertEquals(0.0, field.getGrowthProgress());
        assertFalse(field.isPlanted());
    }
}
