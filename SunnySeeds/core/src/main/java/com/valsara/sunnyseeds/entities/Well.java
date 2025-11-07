package com.valsara.sunnyseeds.entities;

public class Well extends ABuilding {

    private int currentWater;
    private final int maxWater;
    private final double refillRate; // unités d’eau par seconde
    private double refillAccumulator; // pour gérer les fractions

    public Well(int tileX, int tileY, int tileWidth, int tileHeight, int maxWater, double refillRate, int maxLevel) {
        super("Well", tileX, tileY, tileWidth, tileHeight, maxLevel, 200);
        this.maxWater = maxWater;
        this.refillRate = refillRate;
        this.currentWater = maxWater;
        this.refillAccumulator = 0.0;
    }

    public int getCurrentWater() {
        return currentWater;
    }

    public int getMaxWater() {
        return maxWater;
    }

    public double getFillRatio() {
        if (maxWater <= 0)
            return 0.0;
        return (double) currentWater / (double) maxWater;
    }

    /**
     * Tente de tirer requestedAmount d'eau du puits.
     * Retourne la quantité réellement obtenue.
     */
    public int drawWater(int requestedAmount) {
        if (requestedAmount <= 0 || currentWater <= 0) {
            return 0;
        }

        int amount = Math.min(currentWater, requestedAmount);
        currentWater -= amount;
        return amount;
    }

    /**
     * Ne retire pas d'eau si la grange n'a pas la place.
     * Retourne la quantité réellement stockée dans la grange.
     */
    public int collectWater(Barn barn, int requestedAmount) {
        if (barn == null || requestedAmount <= 0 || currentWater <= 0) {
            return 0;
        }

        int amount = Math.min(currentWater, requestedAmount);
        if (amount <= 0)
            return 0;

        ResourceStack waterStack = new ResourceStack(ResourceType.WATER, amount);

        // si la grange n'a pas la place, on ne prend rien au puits
        if (!barn.canStore(waterStack)) {
            return 0;
        }

        // OK : on retire l'eau du puits et on stocke
        currentWater -= amount;
        barn.store(waterStack);
        return amount;
    }

    /**
     * Recharge le puits en fonction du temps qui passe.
     * refillRate = unités d'eau par seconde.
     */
    public void refill(double deltaTime) {
        if (currentWater >= maxWater || refillRate <= 0 || deltaTime <= 0) {
            return;
        }

        refillAccumulator += refillRate * deltaTime;

        if (refillAccumulator >= 1.0) {
            int units = (int) refillAccumulator;
            refillAccumulator -= units;

            currentWater = Math.min(maxWater, currentWater + units);
        }
    }

    /**
     * À appeler à chaque frame dans ta boucle de jeu.
     */
    public void update(double deltaTime) {
        refill(deltaTime);
    }
}
