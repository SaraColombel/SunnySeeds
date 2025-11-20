package com.valsara.sunnyseeds.entities;

import static org.junit.jupiter.api.Assertions.*;

import java.lang.reflect.Field;

import org.junit.jupiter.api.Test;

class MillTest {

    private static final float SECONDS_PER_GAME_HOUR = 60f;

    private Mill newMill() {
        return new Mill(0, 0, 2, 2, 3, null);
    }

    private static void setField(Object target, String name, Object value) {
        try {
            Field field = Mill.class.getDeclaredField(name);
            field.setAccessible(true);
            field.set(target, value);
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    private static <T> T getField(Object target, String name, Class<T> type) {
        try {
            Field field = Mill.class.getDeclaredField(name);
            field.setAccessible(true);
            return type.cast(field.get(target));
        } catch (ReflectiveOperationException e) {
            throw new AssertionError(e);
        }
    }

    @Test
    void setMillingTimeRemainingStoresPositiveValue() {
        Mill mill = newMill();
        mill.setMillingTimeRemaining(5f);
        assertEquals(5f, getField(mill, "timeRemainingHours", Float.class));

        mill.setMillingTimeRemaining(-3f);
        assertEquals(0f, getField(mill, "timeRemainingHours", Float.class));
    }

    @Test
    void updateCompletesMillingWhenTimerExpires() {
        Mill mill = newMill();
        setField(mill, "millingInProgress", true);
        setField(mill, "timeRemainingHours", 0.5f);

        mill.update(0.5f * SECONDS_PER_GAME_HOUR);

        assertFalse(getField(mill, "millingInProgress", Boolean.class));
        assertTrue(getField(mill, "millingCompleted", Boolean.class));
        assertEquals(0f, getField(mill, "timeRemainingHours", Float.class));
    }

    @Test
    void hasCollectibleFlourDependsOnCompletionState() {
        Mill mill = newMill();
        assertFalse(mill.hasCollectibleFlour());

        setField(mill, "millingCompleted", true);
        setField(mill, "flourBatchPending", 0);
        assertFalse(mill.hasCollectibleFlour());

        setField(mill, "flourBatchPending", 2);
        assertTrue(mill.hasCollectibleFlour());
    }
}
