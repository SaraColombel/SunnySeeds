package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class BuildingTest {

    private static final class TestBuilding extends ABuilding {
        TestBuilding(int x, int y, int width, int height, int maxLevel, int upgradeCost) {
            super("Test", x, y, width, height, maxLevel, upgradeCost);
        }
    }

    private TestBuilding newBuilding() {
        return new TestBuilding(10, 5, 3, 2, 4, 100);
    }

    @Test
    void containsTileChecksBounds() {
        TestBuilding building = newBuilding();

        assertTrue(building.containsTile(10, 5));
        assertTrue(building.containsTile(12, 6));
        assertFalse(building.containsTile(13, 5));
        assertFalse(building.containsTile(9, 5));
    }

    @Test
    void setLevelAndUpgradeCostClampsValues() {
        TestBuilding building = newBuilding();

        building.setLevelAndUpgradeCost(3, 250);
        assertEquals(3, building.getLevel());
        assertEquals(250, building.getUpgradeCost());

        building.setLevelAndUpgradeCost(5, -10);
        assertEquals(4, building.getLevel(), "Level should clamp to maxLevel");
        assertEquals(0, building.getUpgradeCost(), "Upgrade cost should not be negative");

        building.setLevelAndUpgradeCost(0, 10);
        assertEquals(1, building.getLevel(), "Level should clamp to minimum 1");
    }

    @Test
    void selectAndOnClickToggleSelection() {
        TestBuilding building = newBuilding();

        assertFalse(building.isSelected());
        building.select();
        assertTrue(building.isSelected());
        building.select();
        assertFalse(building.isSelected());

        building.onClick();
        assertTrue(building.isSelected());
        building.onClick();
        assertFalse(building.isSelected());
    }

    @Test
    void upgradeIncreasesLevelUntilMax() {
        TestBuilding building = newBuilding();

        assertTrue(building.upgrade());
        assertEquals(2, building.getLevel());
        assertEquals(200, building.getUpgradeCost());

        building.setLevelAndUpgradeCost(building.getMaxLevel(), building.getUpgradeCost());
        assertFalse(building.upgrade());
        assertEquals(building.getMaxLevel(), building.getLevel());
    }

    @Test
    void gettersExposeConstructionData() {
        TestBuilding building = newBuilding();

        assertEquals("Test", building.getName());
        assertEquals(10, building.getTileX());
        assertEquals(5, building.getTileY());
        assertEquals(3, building.getTileWidth());
        assertEquals(2, building.getTileHeight());
        assertEquals(4, building.getMaxLevel());
        assertEquals(100, building.getUpgradeCost());
        assertEquals(1, building.getLevel());
        assertEquals(building.getId(), building.getId());
    }
}
