package com.valsara.sunnyseeds.entities;

public class Plant {

    public enum PlantState {
        PLANTED,
        GROWING,
        READY
    }

    private final String name;
    private final double growthTime;
    private final int yieldAmount;
    private final ResourceType produceType;
    private double elapsedTime;
    private PlantState state;

    public Plant(String name, double growthTime, int yieldAmount, ResourceType produceType) {
        this.name = name;
        this.growthTime = growthTime;
        this.yieldAmount = yieldAmount;
        this.produceType = produceType;
        this.elapsedTime = 0.0;
        this.state = PlantState.PLANTED;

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

    /**
     * Met à jour la croissance.
     * La plante ne progresse que si elle a reçu assez d’eau
     * pour ce cycle.
     */
    public void update(double deltaTime) {
        if (isMature()) {
            return;
        }

        elapsedTime += deltaTime;
        updateState();
    }

    /**
     * Met à jour le "stage" en fonction de la progression.
     */
    private void updateState() {
        double ratio = getGrowthProgressRatio();

        if (ratio >= 1.0) {
            state = PlantState.READY;
        } else if (ratio >= 0.5) {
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
    public double getGrowthProgressRatio() {
        if (growthTime <= 0) {
            return 1.0;
        }
        return Math.min(1.0, elapsedTime / growthTime);
    }
}
