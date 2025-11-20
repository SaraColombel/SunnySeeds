package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class WellTest {

    private Well newWell() {
        return new Well(0, 0, 2, 2, 120, 2.5, 3, null);
    }

    private Barn newBarn() {
        return new Barn(0, 0, 4, 3, 4);
    }

    @Test
    void setCurrentWaterClampsWithinBounds() {
        Well well = newWell();
        well.setCurrentWater(150);
        assertEquals(120, well.getCurrentWater());
        assertEquals(1.0, well.getFillRatio(), 1e-6);

        well.setCurrentWater(-50);
        assertEquals(0, well.getCurrentWater());
        assertEquals(0.0, well.getFillRatio(), 1e-6);
    }

    @Test
    void drawWaterAndCollectWaterBehaveWithCapacities() {
        Well well = newWell();
        well.setCurrentWater(80);
        assertEquals(30, well.drawWater(30));
        assertEquals(50, well.getCurrentWater());
        assertEquals(50, well.drawWater(999));
        assertEquals(0, well.getCurrentWater());

        well.setCurrentWater(120);
        Barn barn = newBarn();
        int stored = well.collectWater(barn, 150);
        assertEquals(120, stored);
        assertEquals(120, barn.getQuantity(ResourceType.WATER));
        assertEquals(0, well.getCurrentWater());

        well.setCurrentWater(50);
        barn.setQuantity(ResourceType.WATER, barn.getMaxCapacity(ResourceType.WATER));
        assertEquals(0, well.collectWater(barn, 10));
        assertEquals(50, well.getCurrentWater());
    }

    @Test
    void refillAccumulatesOverTimeWithoutExceedingMax() {
        Well well = newWell();
        well.setCurrentWater(0);
        well.refill(1f);
        assertEquals(2, well.getCurrentWater());
        well.refill(100f);
        assertEquals(120, well.getCurrentWater());
        well.refill(10f);
        assertEquals(120, well.getCurrentWater());
    }
}
