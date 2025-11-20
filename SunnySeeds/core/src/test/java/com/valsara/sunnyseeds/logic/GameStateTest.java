package com.valsara.sunnyseeds.logic;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

import com.valsara.sunnyseeds.entities.Barn;
import com.valsara.sunnyseeds.entities.Field;
import com.valsara.sunnyseeds.entities.Plant;
import com.valsara.sunnyseeds.entities.ResourceType;

class GameStateTest {

    private static Plant newPlant(int moneyCost, ResourceType produce, int yield) {
        return new Plant(
                "Test",
                60f,
                yield,
                produce,
                0,
                ResourceType.WHEAT_SEED,
                1,
                moneyCost);
    }

    private static Field firstField(GameState state) {
        return state.getFields()[0][0];
    }

    @Test
    void waterFieldConsumesBarnWaterAndWetsField() {
        GameState state = new GameState(null);
        Barn barn = state.getBarn();
        barn.setQuantity(ResourceType.WATER, 200);

        state.waterField(0, 0);

        assertEquals(100, firstField(state).getWaterLevel());
        assertEquals(100, barn.getQuantity(ResourceType.WATER));
        assertEquals(Field.FieldState.WET, firstField(state).getState());
    }

    @Test
    void plantOnFieldDeductsMoneyAndAssignsPlant() {
        GameState state = new GameState(null);
        Barn barn = state.getBarn();
        barn.setQuantity(ResourceType.WATER, 200);
        state.waterField(0, 0);
        int moneyBefore = barn.getQuantity(ResourceType.MONEY);
        Plant plant = newPlant(4, ResourceType.WHEAT, 5);

        state.plantOnField(0, 0, plant);

        assertSame(plant, firstField(state).getCurrentPlant());
        assertEquals(moneyBefore - 4, barn.getQuantity(ResourceType.MONEY));
    }

    @Test
    void harvestFieldStoresProduceAndResetsField() {
        GameState state = new GameState(null);
        Barn barn = state.getBarn();
        barn.setQuantity(ResourceType.WATER, 200);
        state.waterField(0, 0);
        Plant plant = newPlant(0, ResourceType.CARROT, 7);
        state.plantOnField(0, 0, plant);
        plant.setElapsedTime(999f);

        state.harvestField(0, 0);

        assertEquals(7, barn.getQuantity(ResourceType.CARROT));
        assertNull(firstField(state).getCurrentPlant());
        assertFalse(firstField(state).isPlanted());
    }

    @Test
    void setTimeScaleClampsToZero() {
        GameState state = new GameState(null);
        state.setTimeScale(-2f);
        assertEquals(0f, state.getTimeScale());
        state.setTimeScale(3f);
        assertEquals(3f, state.getTimeScale());
    }
}
