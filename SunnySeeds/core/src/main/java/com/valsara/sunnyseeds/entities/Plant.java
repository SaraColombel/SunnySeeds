package com.valsara.sunnyseeds.entities;

public class Plant {

    public enum PlantState {
        PLANTED,
        GROWING,
        READY
    }

    private final String name;
    private final float growthTime;
    private final int yieldAmount;
    private final ResourceType produceType;
    private float elapsedTime;
    private PlantState state;
    private final int waterConsumptionPerHour;
    private final ResourceType seedType;
    private final int plantingSeedCost;
    private final int plantingMoneyCost;

    public Plant(String name,
            float growthTime,
            int yieldAmount,
            ResourceType produceType,
            int waterConsumptionPerHour,
            ResourceType seedType,
            int plantingSeedCost,
            int plantingMoneyCost) {
        this.name = name;
        this.growthTime = growthTime;
        this.yieldAmount = yieldAmount;
        this.produceType = produceType;
        this.elapsedTime = 0;
        this.state = PlantState.PLANTED;
        this.waterConsumptionPerHour = waterConsumptionPerHour;
        this.seedType = seedType;
        this.plantingSeedCost = plantingSeedCost;
        this.plantingMoneyCost = plantingMoneyCost;
    }

    public String getName() {
        return name;
    }

    public int getYieldAmount() {
        return yieldAmount;
    }

    public ResourceType getProduceType() {
        return produceType;
    }

    public PlantState getStage() {
        return state;
    }

    public int getWaterConsumptionPerHour() {
        return waterConsumptionPerHour;
    }

    public ResourceType getSeedType() {
        return seedType;
    }

    public int getPlantingSeedCost() {
        return plantingSeedCost;
    }

    public int getPlantingMoneyCost() {
        return plantingMoneyCost;
    }

    /**
     * Met à jour la croissance.
     * La plante ne progresse que si elle a reçu assez d’eau
     * pour ce cycle.
     */
    public void update(float delta) {
        if (isMature()) {
            return;
        }

        elapsedTime += delta;
        updateState();
    }

    /**
     * Met à jour le "stage" en fonction de la progression.
     */
    private void updateState() {
        double ratio = getGrowthProgressRatio();

        if (ratio >= 1f) {
            state = PlantState.READY;
        } else if (ratio >= 0.5f) {
            state = PlantState.GROWING;
        } else {
            state = PlantState.PLANTED;
        }
    }

    /**
     * Indique si la plante est arrivée à maturité.
     */
    public boolean isMature() {
        return elapsedTime >= growthTime;
    }

    /**
     * Renvoie une progression entre 0.0 et 1.0
     */
    public float getGrowthProgressRatio() {
        if (growthTime <= 0f) {
            return 1f;
        }
        return Math.min(1f, elapsedTime / growthTime);
    }

    public float getElapsedTime() {
        return elapsedTime;
    }

    public void setElapsedTime(float newElapsedTime) {
        this.elapsedTime = Math.max(0f, newElapsedTime);
        if (growthTime > 0f) {
            this.elapsedTime = Math.min(this.elapsedTime, growthTime);
        }
        updateState();
    }
}
