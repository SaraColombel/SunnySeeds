package com.valsara.sunnyseeds.entities;

public class ResourceStack {

    private final ResourceType type;
    private int amount;

    public ResourceStack(ResourceType type, int amount) {
        this.type = type;
        this.amount = Math.max(0, amount);
    }

    public ResourceType getType() {
        return type;
    }

    public int getAmount() {
        return amount;
    }

    public boolean isEmpty() {
        return amount <= 0;
    }

    /** Ajoute une quantité */
    public void add(int quantity) {
        if (quantity > 0) {
            amount += quantity;
        }
    }

    /** Retire une quantité si possible */
    public void remove(int quantity) {
        if (quantity > 0) {
            amount = Math.max(0, amount - quantity);
        }
    }

    /** Combine deux stacks du même type */
    public boolean merge(ResourceStack other) {
        if (other == null || other.type != this.type) {
            return false;
        }
        this.amount += other.amount;
        other.amount = 0;
        return true;
    }
}
