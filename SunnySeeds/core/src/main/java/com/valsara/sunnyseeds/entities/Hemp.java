package com.valsara.sunnyseeds.entities;

public class Hemp extends Plant {

    public Hemp() {
        super("Chanvre",
                240f,
                50,
                ResourceType.HEMP,
                10,
                // Pas de graines ni coût : on laisse seed type arbitraire, coût à 0.
                ResourceType.WHEAT_SEED,
                0,
                0);
    }
}
