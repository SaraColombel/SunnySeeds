package com.valsara.sunnyseeds.entities;

public class PlantingOption {
    private final ResourceType seedType;
    private final ResourceType resultType;
    private final int waterCost;
    private final int seedCost;
    private final int moneyCost;
    private boolean available;

    public PlantingOption(ResourceType seedType, ResourceType resultType,
            int waterCost, int seedCost, int moneyCost, boolean available) {
        this.seedType = seedType;
        this.resultType = resultType;
        this.waterCost = waterCost;
        this.seedCost = seedCost;
        this.moneyCost = moneyCost;
        this.available = available;
    }

    public ResourceType getSeedType() {
        return seedType;
    }

    public ResourceType getResultType() {
        return resultType;
    }

    public int getWaterCost() {
        return waterCost;
    }

    public int getSeedCost() {
        return seedCost;
    }

    public int getMoneyCost() {
        return moneyCost;
    }

    public boolean isAvailable() {
        return available;
    }

    public void setAvailable(boolean available) {
        this.available = available;
    }

    public String getDisplayName() {
        return resultType.getDisplayName();
    }
}
