package com.valsara.sunnyseeds.entities;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.scenes.scene2d.Stage;

public class Barn extends ABuilding {
    private final Map<ResourceType, Integer> storedResources;
    private final Map<ResourceType, Integer> maxCapacities;

    public Barn(int tileX, int tileY, int tileWidth, int tileHeight, int maxCapacity, int maxLevel) {
        super("Barn", tileX, tileY, tileWidth, tileHeight, maxLevel, 150);
        this.storedResources = new EnumMap<>(ResourceType.class);
        this.maxCapacities = new EnumMap<>(ResourceType.class);
        initStorage(maxCapacity);
    }

    private void initStorage(int baseMaxCapacity) {
        for (ResourceType type : ResourceType.values()) {
            storedResources.put(type, 0);

            int maxForType = switch (type) {
                case WATER -> baseMaxCapacity;
                case WHEAT -> baseMaxCapacity * 2;
                case CARROT -> baseMaxCapacity * 2;
                case MONEY -> 999999;
                default -> baseMaxCapacity;
            };

            maxCapacities.put(type, maxForType);
        }
    }

    public int getQuantity(ResourceType type) {
        return storedResources.getOrDefault(type, 0);
    }

    public boolean canStore(ResourceStack stack) {
        if (stack == null || stack.isEmpty())
            return false;

        ResourceType type = stack.getType();
        int amount = stack.getAmount();

        int current = getQuantity(type);
        int max = getMaxCapacity(type);

        return current + amount <= max;
    }

    public void store(ResourceStack stack) {
        if (stack == null || stack.isEmpty())
            return;

        int amount = stack.getAmount();
        if (!canStore(stack)) {
            System.out.println("Barn: Not enough space for " + amount + " of " + stack.getType());
            return;
        }

        ResourceType type = stack.getType();
        int current = getQuantity(type);
        storedResources.put(type, current + amount);
    }

    public void remove(ResourceType type, int amount) {
        if (amount <= 0)
            return;

        int current = getQuantity(type);
        int removed = Math.min(current, amount);

        storedResources.put(type, current - removed);
    }

    // Infos générales
    public int getMaxCapacity(ResourceType type) {
        return maxCapacities.getOrDefault(type, 0);
    }

    public boolean isFull(ResourceType type) {
        return getQuantity(type) >= getMaxCapacity(type);
    }

    // --------- IInspectable (hérité de ABuilding) ---------

    @Override
    public void onClick() {
        super.onClick();
    }

    @Override
    public void renderUI(Stage uiStage) {
        // Future interface
    }
}
