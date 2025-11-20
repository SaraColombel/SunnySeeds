package com.valsara.sunnyseeds.entities;

import static org.junit.Assert.assertEquals;

import org.junit.Test;

public class CarrotTest {

    @Test
    public void carrotInitializesWithExpectedAttributes() {
        Carrot carrot = new Carrot();

        assertEquals("Carotte", carrot.getName());
        assertEquals(10, carrot.getYieldAmount());
        assertEquals(ResourceType.CARROT, carrot.getProduceType());
        assertEquals(Plant.PlantState.PLANTED, carrot.getStage());
        assertEquals(40, carrot.getWaterConsumptionPerHour());
        assertEquals(ResourceType.CARROT_SEED, carrot.getSeedType());
        assertEquals(1, carrot.getPlantingSeedCost());
        assertEquals(15, carrot.getPlantingMoneyCost());
    }
}
