package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BarnTest {

    private Barn newBarn() {
        return new Barn(0, 0, 4, 3, 4);
    }

    @Test
    void canStoreHonorsCapacityAndValidatesStacks() {
        Barn barn = newBarn();

        assertFalse(barn.canStore(null));
        assertFalse(barn.canStore(new ResourceStack(ResourceType.WHEAT, 0)));

        assertTrue(barn.canStore(new ResourceStack(ResourceType.WHEAT, 100)));
        assertFalse(barn.canStore(new ResourceStack(ResourceType.WHEAT, 101)));

        barn.store(new ResourceStack(ResourceType.WHEAT, 60));
        assertFalse(barn.canStore(new ResourceStack(ResourceType.WHEAT, 50)),
                "Adding 50 on top of 60 would exceed the capacity (100)");
    }

    @Test
    void storeAddsResourcesOnlyWhenSpaceAvailable() {
        Barn barn = newBarn();

        barn.store(new ResourceStack(ResourceType.WHEAT, 60));
        assertEquals(60, barn.getQuantity(ResourceType.WHEAT));

        barn.store(new ResourceStack(ResourceType.WHEAT, 50));
        assertEquals(60, barn.getQuantity(ResourceType.WHEAT),
                "Store should ignore stacks that would exceed capacity");
    }

    @Test
    void removeClampsToZero() {
        Barn barn = newBarn();
        barn.setQuantity(ResourceType.WHEAT, 80);

        barn.remove(ResourceType.WHEAT, 30);
        assertEquals(50, barn.getQuantity(ResourceType.WHEAT));

        barn.remove(ResourceType.WHEAT, 999);
        assertEquals(0, barn.getQuantity(ResourceType.WHEAT));

        barn.remove(ResourceType.WHEAT, 0);
        assertEquals(0, barn.getQuantity(ResourceType.WHEAT));
    }

    @Test
    void setQuantityClampsBetweenZeroAndCapacity() {
        Barn barn = newBarn();
        barn.setQuantity(ResourceType.WATER, 999);
        assertEquals(barn.getMaxCapacity(ResourceType.WATER), barn.getQuantity(ResourceType.WATER));

        barn.setQuantity(ResourceType.WATER, -50);
        assertEquals(0, barn.getQuantity(ResourceType.WATER));
    }

    @Test
    void isFullReflectsCurrentCapacity() {
        Barn barn = newBarn();
        barn.setQuantity(ResourceType.WATER, barn.getMaxCapacity(ResourceType.WATER));
        assertTrue(barn.isFull(ResourceType.WATER));

        barn.remove(ResourceType.WATER, 10);
        assertFalse(barn.isFull(ResourceType.WATER));
    }

    @Test
    void upgradeIncreasesLevelAndCapacities() {
        Barn barn = newBarn();
        int initialWaterCapacity = barn.getMaxCapacity(ResourceType.WATER);
        int initialWheatCapacity = barn.getMaxCapacity(ResourceType.WHEAT);

        assertTrue(barn.upgrade());
        assertEquals(2, barn.getLevel());
        assertEquals(initialWaterCapacity + 300, barn.getMaxCapacity(ResourceType.WATER));
        assertEquals(initialWheatCapacity + 100, barn.getMaxCapacity(ResourceType.WHEAT));

        barn.setLevelAndUpgradeCost(barn.getMaxLevel(), barn.getUpgradeCost());
        assertFalse(barn.upgrade());
    }
}
