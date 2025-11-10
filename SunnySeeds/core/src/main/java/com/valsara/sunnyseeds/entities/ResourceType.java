package com.valsara.sunnyseeds.entities;

public enum ResourceType {
    WHEAT("Blé"),
    WHEAT_SEED("Graine de blé"),
    CARROT("Carotte"),
    CARROT_SEED("Graine de carotte"),
    FLOUR("Farine"),
    WATER("Eau"),
    MONEY("Pièces");

    private final String displayName;

    ResourceType(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return this.displayName;
    }
}