package com.valsara.sunnyseeds.entities;

public class Field extends ABuilding {

    public enum FieldState {
        DRY,
        WET,
        FALLOW
    }

    private Plant currentPlant;
    private float waterTimer;
    private double growthProgress;
    private int waterLevel;
    private boolean isPlanted;
    private FieldState state;

    private static final int MAX_WATER = 100;
    private static final float DRY_TIME = 5.0f;

    public Field(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel) {
        super("Field", tileX, tileY, tileWidth, tileHeight, maxLevel, 100);
        this.currentPlant = null;
        this.waterTimer = 0f;
        this.growthProgress = 0.0;
        this.waterLevel = 0;
        this.isPlanted = false;
        this.state = FieldState.DRY;
    }

    // --------- Gestion plantation ---------

    public boolean canPlant(Plant plant) {
        return plant != null
                && !isPlanted
                && state == FieldState.WET
                && waterLevel > 0;
    }

    public void plant(Plant plant) {
        if (!canPlant(plant)) {
            return;
        }
        this.currentPlant = plant;
        this.isPlanted = true;
        this.waterTimer = 0f;
        this.growthProgress = 0.0;
    }

    // --------- Arrosage ---------

    public int water() {
        if (state == FieldState.FALLOW) {
            return 0;
        }

        int waterNeeded = MAX_WATER - waterLevel;
        if (waterNeeded <= 0) {
            return 0;
        }

        waterLevel = MAX_WATER;
        state = FieldState.WET;
        waterTimer = 0f;

        return waterNeeded;
    }

    // --------- Croissance ---------

    public void updateGrowth(double deltaTime) {
        if (state == FieldState.WET) {
            waterTimer += (float) deltaTime;
            if (waterTimer >= DRY_TIME) {
                waterTimer = 0f;
                waterLevel = 0;
                state = FieldState.DRY;
            }
        }
        if (!isPlanted || currentPlant == null) {
            return;
        }
        if (state == FieldState.WET && waterLevel > 0) {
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
        growthProgress = 0.0;

        return harvestStack;
    }

    // --------- Getters utiles ---------

    public boolean isPlanted() {
        return isPlanted;
    }

    public boolean isThirsty() {
        return waterLevel <= 0 || state == FieldState.DRY;
    }

    public double getGrowthProgress() {
        return growthProgress;
    }

    public Plant getCurrentPlant() {
        return currentPlant;
    }

    public FieldState getState() {
        return state;
    }

    public int getWaterLevel() {
        return waterLevel;
    }
}
