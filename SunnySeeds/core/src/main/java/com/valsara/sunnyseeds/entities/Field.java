package com.valsara.sunnyseeds.entities;

public class Field {

    private Plant currentPlant;
    private float waterTimer;
    private double growthProgress;
    private boolean needsWater;
    private boolean isPlanted;

    // Durée avant que le champ “réclame” de l’eau (en secondes par ex.)
    private static final float DRY_TIME = 5.0f;

    public Field() {
        this.currentPlant = null;
        this.waterTimer = 0f;
        this.growthProgress = 0.0;
        this.needsWater = false;
        this.isPlanted = false;
    }

    // --------- Gestion plantation ---------

    public boolean canPlant(Plant plant) {
        return !isPlanted && plant != null;
    }

    public void plant(Plant plant) {
        if (!canPlant(plant)) {
            return;
        }
        this.currentPlant = plant;
        this.isPlanted = true;
        this.needsWater = true; // on considère qu'il faut arroser au début
        this.waterTimer = 0f;
        this.growthProgress = 0.0;
    }

    // --------- Arrosage ---------

    public void water(int waterAmount) {
        if (!isPlanted || currentPlant == null || waterAmount <= 0) {
            return;
        }

        currentPlant.water(waterAmount);
        currentPlant.resetWaterCycle(); // on valide un cycle d'eau
        needsWater = false;
        waterTimer = 0f;
    }

    // --------- Croissance ---------

    public void updateGrowth(double deltaTime) {
        if (!isPlanted || currentPlant == null) {
            return;
        }

        // Mise à jour du timer d'eau
        waterTimer += (float) deltaTime;
        if (waterTimer >= DRY_TIME) {
            needsWater = true;
        }

        // La plante ne pousse que si elle n'a pas “soif”
        if (!needsWater) {
            currentPlant.update(deltaTime);
            growthProgress = currentPlant.getGrowthProgressRatio();
        }
    }

    public boolean canHarvest() {
        return isPlanted && currentPlant != null && currentPlant.isMature();
    }

    public ResourceStack harvest() {
        if (!canHarvest()) {
            return null;
        }

        // Création de la récolte
        ResourceStack harvestStack = new ResourceStack(
                currentPlant.getProduceType(),
                currentPlant.getYieldAmount());

        // On vide le champ
        currentPlant = null;
        isPlanted = false;
        needsWater = false;
        growthProgress = 0.0;
        waterTimer = 0f;

        return harvestStack;
    }

    // --------- Getters utiles ---------

    public boolean isPlanted() {
        return isPlanted;
    }

    public boolean needsWater() {
        return needsWater;
    }

    public double getGrowthProgress() {
        return growthProgress;
    }

    public Plant getCurrentPlant() {
        return currentPlant;
    }
}
