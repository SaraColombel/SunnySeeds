package com.valsara.sunnyseeds.entities;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public class FarmHouse extends ABuilding {
    private Map<ResourceType, Integer> buyPrices;
    private Map<ResourceType, Integer> sellPrices;

    public FarmHouse(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel) {
        super("Farm House", tileX, tileY, tileWidth, tileHeight, maxLevel);
        this.buyPrices = new EnumMap<>(ResourceType.class);
        this.sellPrices = new EnumMap<>(ResourceType.class);
        initDefaultPrices();
    }

    private void initDefaultPrices() {
        // Achat
        buyPrices.put(ResourceType.WHEAT_SEED, 10);
        buyPrices.put(ResourceType.CORN_SEED, 15);
        buyPrices.put(ResourceType.WATER, 1);

        // Vente
        sellPrices.put(ResourceType.WHEAT, 5);
        sellPrices.put(ResourceType.CORN, 7);
        sellPrices.put(ResourceType.FLOUR, 20);
    }

    @Override
    public void renderUI(SpriteBatch batch, BitmapFont font) {
        System.out.println("Opening FarmHouse shop interface");
    }

    public int getBuyPrice(ResourceType type) {
        Integer price = buyPrices.get(type);
        return price != null ? price : -1;
    }

    public int getSellPrice(ResourceType type) {
        Integer price = sellPrices.get(type);
        return price != null ? price : 0;
    }

    public int getPurchaseCost(ResourceType type, int amount) {
        int unit = getBuyPrice(type);
        if (unit < 0 || amount <= 0) {
            return -1;
        }
        return unit * amount;
    }

    public int getSaleRevenue(ResourceType type, int amount) {
        int unit = getSellPrice(type);
        if (unit <= 0 || amount <= 0) {
            return 0;
        }
        return unit * amount;
    }

    // --------- Vérifications ---------

    /**
     * Vérifie si, côté FarmHouse, l'achat est possible
     * (argent suffisant + place dans le Barn).
     * La réduction de l'argent se fera côté Player/GameState.
     */
    public boolean canBuy(ResourceType type, int amount, ResourceStack playerMoney, Barn barn) {
        if (amount <= 0) {
            return false;
        }

        int cost = getPurchaseCost(type, amount);
        if (cost < 0) {
            return false;
        }

        if (playerMoney == null || playerMoney.getAmount() < cost) {
            return false;
        }

        ResourceStack stack = new ResourceStack(type, amount);
        return barn.canStore(stack);
    }

    /**
     * Vérifie si la quantité demandée est disponible dans le Barn
     * et si la ressource est vendable.
     */
    public boolean canSell(ResourceType type, int amount, Barn barn) {
        if (amount <= 0) {
            return false;
        }
        int available = barn.getQuantity(type);
        return available >= amount && getSellPrice(type) > 0;
    }

    // --------- Opérations ---------

    /**
     * Effectue l'achat : ajoute les ressources dans le Barn.
     * Retourne le coût total (à soustraire à l'argent du joueur).
     * Retourne -1 si l'opération n'est pas possible.
     */
    public int buy(ResourceType type, int amount, Barn barn) {
        if (amount <= 0) {
            return -1;
        }

        int cost = getPurchaseCost(type, amount);
        if (cost < 0) {
            return -1;
        }

        ResourceStack stack = new ResourceStack(type, amount);
        if (!barn.canStore(stack)) {
            return -1;
        }

        barn.store(stack);
        return cost;
    }

    /**
     * Effectue la vente : retire les ressources du Barn.
     * Retourne le revenu total (à ajouter à l'argent du joueur).
     * Si pas assez de ressources, vend ce qui est dispo.
     */
    public int sell(ResourceType type, int requestedAmount, Barn barn) {
        if (requestedAmount <= 0) {
            return 0;
        }

        int available = barn.getQuantity(type);
        int amount = Math.min(requestedAmount, available);
        if (amount <= 0) {
            return 0;
        }

        barn.remove(type, amount);
        return getSaleRevenue(type, amount);
    }
}
