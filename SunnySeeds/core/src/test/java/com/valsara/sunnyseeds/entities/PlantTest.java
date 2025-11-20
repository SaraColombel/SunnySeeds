package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class PlantTest {

    private Plant newPlant() {
        return new Plant(
                "Test",
                120f,
                5,
                ResourceType.WHEAT,
                20,
                ResourceType.WHEAT_SEED,
                1,
                4);
    }

    @Test
    void updateAdvancesGrowthAndStages() {
        Plant plant = newPlant();
        plant.update(60f);
        assertEquals(0.5f, plant.getGrowthProgressRatio(), 1e-3);
        assertEquals(Plant.PlantState.GROWING, plant.getStage());

        plant.update(120f);
        assertTrue(plant.isMature());
        assertEquals(Plant.PlantState.READY, plant.getStage());
    }

    @Test
    void growthProgressReflectsElapsedTime() {
        Plant plant = newPlant();
        plant.update(30f);
        assertEquals(0.25f, plant.getGrowthProgressRatio(), 1e-3);
    }

    @Test
    void setElapsedTimeClampsWithinBounds() {
        Plant plant = newPlant();
        plant.setElapsedTime(999f);
        assertTrue(plant.isMature());
        assertEquals(1f, plant.getGrowthProgressRatio(), 1e-3);

        plant.setElapsedTime(-50f);
        assertFalse(plant.isMature());
        assertEquals(0f, plant.getGrowthProgressRatio(), 1e-3);
        assertEquals(Plant.PlantState.PLANTED, plant.getStage());
    }

    @Test
    void gettersExposeConstructorValues() {
        Plant plant = newPlant();
        assertEquals(5, plant.getYieldAmount());
        assertEquals(ResourceType.WHEAT, plant.getProduceType());
        assertEquals(ResourceType.WHEAT_SEED, plant.getSeedType());
        assertEquals(1, plant.getPlantingSeedCost());
        assertEquals(4, plant.getPlantingMoneyCost());
        assertEquals(20, plant.getWaterConsumptionPerHour());
    }
}
