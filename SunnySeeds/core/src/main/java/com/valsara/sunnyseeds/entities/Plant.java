package com.valsara.sunnyseeds.entities;

public class Plant {
    private final String name;
    private final double growthTime;
    private final int waterRequiredPerCycle;
    private final int yieldAmount;
    private final ResourceType produceType;
    private double elapsedTime;
    private int waterReceivedThisCycle;

    public Plant(String name, double growthTime, int waterRequiredPerCycle, int yieldAmount, ResourceType produceType) {
        this.name = name;
        this.growthTime = growthTime;
        this.waterRequiredPerCycle = waterRequiredPerCycle;
        this.yieldAmount = yieldAmount;
        this.produceType = produceType;
        this.elapsedTime = 0.0;
        this.waterReceivedThisCycle = 0;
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

    /**
     * Ajoute de l’eau à la plante pour le cycle courant.
     */
    public void water(int amount) {
        if (amount > 0) {
            waterReceivedThisCycle += amount;
        }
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

        if (waterReceivedThisCycle >= waterRequiredPerCycle) {
            elapsedTime += deltaTime;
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

    /**
     * À appeler après un “cycle” validé (par exemple à la récolte
     * ou quand on décide de consommer l’eau du cycle).
     */
    public void resetWaterCycle() {
        waterReceivedThisCycle = 0;
    }
}
