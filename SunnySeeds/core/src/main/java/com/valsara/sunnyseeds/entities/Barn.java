package com.valsara.sunnyseeds.entities;

import java.util.EnumMap;
import java.util.Map;

public class Barn extends ABuilding {
    private final Map<ResourceType, Integer> storedResources;
    private final int maxCapacity;
    private int currentLoad;

    public Barn(int tileX, int tileY, int tileWidth, int tileHeight, int maxCapacity, int maxLevel) {
        super("Barn", tileX, tileY, tileWidth, tileHeight, maxLevel);
        this.maxCapacity = maxCapacity;
        this.currentLoad = 0;
        this.storedResources = new EnumMap<>(ResourceType.class);
        initStorage();
    }

    private void initStorage() {
        for (ResourceType type : ResourceType.values()) {
            storedResources.put(type, 0);
        }
    }

    public int getQuantity(ResourceType type) {
        return storedResources.getOrDefault(type, 0);
    }

    public boolean canStore(ResourceStack stack) {
        if (stack == null || stack.isEmpty())
            return false;
        int amount = stack.getAmount();
        return currentLoad + amount <= maxCapacity;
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
        currentLoad += amount;
    }

    public void remove(ResourceType type, int amount) {
        if (amount <= 0)
            return;

        int current = getQuantity(type);
        int removed = Math.min(current, amount);

        storedResources.put(type, current - removed);
        currentLoad -= removed;
    }

    // Infos générales
    public int getMaxCapacity() {
        return maxCapacity;
    }

    public int getCurrentLoad() {
        return currentLoad;
    }

    public boolean isFull() {
        return currentLoad >= maxCapacity;
    }

    // --------- IInspectable (hérité de ABuilding) ---------

    @Override
    public void onClick() {
        super.onClick();
    }

    @Override
    public void renderUI(com.badlogic.gdx.graphics.g2d.SpriteBatch batch,
            com.badlogic.gdx.graphics.g2d.BitmapFont font) {
        // Future interface
    }
}
