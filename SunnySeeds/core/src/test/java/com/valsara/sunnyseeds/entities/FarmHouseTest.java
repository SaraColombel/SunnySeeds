package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

class FarmHouseTest {

    private FarmHouse newHouse() {
        return new FarmHouse(0, 0, 3, 3, 3, null);
    }

    private Barn newBarn() {
        return new Barn(0, 0, 4, 3, 4);
    }

    private ResourceStack money(int amount) {
        return new ResourceStack(ResourceType.MONEY, amount);
    }

    @Test
    void priceLookupsFollowDefaultConfiguration() {
        FarmHouse house = newHouse();
        assertEquals(10, house.getBuyPrice(ResourceType.WHEAT_SEED));
        assertEquals(-1, house.getBuyPrice(ResourceType.CARROT));
        assertEquals(33, house.getSellPrice(ResourceType.FLOUR));
        assertEquals(0, house.getSellPrice(ResourceType.WATER));
    }

    @Test
    void purchaseCostAndRevenueAreDerivedFromUnitPrices() {
        FarmHouse house = newHouse();
        assertEquals(50, house.getPurchaseCost(ResourceType.WHEAT_SEED, 5));
        assertEquals(-1, house.getPurchaseCost(ResourceType.WHEAT_SEED, -1));
        assertEquals(66, house.getSaleRevenue(ResourceType.FLOUR, 2));
        assertEquals(0, house.getSaleRevenue(ResourceType.WATER, 5));
    }

    @Test
    void canBuyValidatesMoneyAmountAndStorageSpace() {
        FarmHouse house = newHouse();
        Barn barn = newBarn();

        assertTrue(house.canBuy(ResourceType.WHEAT_SEED, 5, money(100), barn));

        barn.setQuantity(ResourceType.WHEAT_SEED, barn.getMaxCapacity(ResourceType.WHEAT_SEED));
        assertFalse(house.canBuy(ResourceType.WHEAT_SEED, 5, money(100), barn));

        barn.setQuantity(ResourceType.WHEAT_SEED, 0);
        assertFalse(house.canBuy(ResourceType.WHEAT_SEED, 5, money(20), barn));
    }

    @Test
    void canSellRequiresEnoughStockAndSellableResource() {
        FarmHouse house = newHouse();
        Barn barn = newBarn();
        barn.setQuantity(ResourceType.WHEAT, 20);

        assertTrue(house.canSell(ResourceType.WHEAT, 10, barn));
        assertFalse(house.canSell(ResourceType.WHEAT, 25, barn));
        assertFalse(house.canSell(ResourceType.WATER, 5, barn));
    }

    @Test
    void buyStoresResourcesAndReturnsCost() {
        FarmHouse house = newHouse();
        Barn barn = newBarn();

        int cost = house.buy(ResourceType.WHEAT_SEED, 10, barn);
        assertEquals(100, cost);
        assertEquals(10, barn.getQuantity(ResourceType.WHEAT_SEED));

        barn.setQuantity(ResourceType.WHEAT_SEED, barn.getMaxCapacity(ResourceType.WHEAT_SEED));
        assertEquals(-1, house.buy(ResourceType.WHEAT_SEED, 1, barn));
    }

    @Test
    void sellRemovesResourcesAndReturnsRevenue() {
        FarmHouse house = newHouse();
        Barn barn = newBarn();
        barn.setQuantity(ResourceType.WHEAT, 15);

        int revenue = house.sell(ResourceType.WHEAT, 10, barn);
        assertEquals(150, revenue);
        assertEquals(5, barn.getQuantity(ResourceType.WHEAT));

        barn.setQuantity(ResourceType.WHEAT, 0);
        assertEquals(0, house.sell(ResourceType.WHEAT, 10, barn));
    }
}
