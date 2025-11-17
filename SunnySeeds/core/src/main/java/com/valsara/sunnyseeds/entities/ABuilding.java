package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.scenes.scene2d.Stage;

public abstract class ABuilding implements IInspectable {
    private static int nextId = 0;
    private final int id;
    private final String name;
    private final int x, y;
    private final int width, height;
    protected int upgradeCost;
    protected int level;
    private boolean isSelected;
    private final int maxLevel;

    public ABuilding(String name, int x, int y, int width, int height, int maxLevel, int upgradeCost) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.upgradeCost = upgradeCost;
        this.level = 1;
        this.isSelected = false;
        this.id = nextId;
        nextId++;
        this.maxLevel = maxLevel;
    }

    public boolean containsTile(int tileX, int tileY) {
        return tileX >= x && tileX < x + width && tileY >= y && tileY < y + height;
    }

    public String getName() {
        return name;
    }

    public int getLevel() {
        return level;
    }

    public int getUpgradeCost() {
        return upgradeCost;
    }

    public boolean isSelected() {
        return isSelected;
    }

    public int getMaxLevel() {
        return maxLevel;
    }

    public int getId() {
        return id;
    }

    public void setLevelAndUpgradeCost(int level, int upgradeCost) {
        this.level = Math.max(1, Math.min(level, maxLevel));
        this.upgradeCost = Math.max(0, upgradeCost);
    }

    public void select() {
        isSelected = !isSelected;
    }

    public boolean upgrade() {
        if (level == maxLevel) {
            return false;
        }
        level++;
        upgradeCost += 50 * level;
        return true;
    }

    @Override
    public void onClick() {
        select();
        // Ouvrir une fenêtre ou jouer un son ...
    }

    @Override
    public void renderUI(Stage uiStage) {
        // if (!isSelected)
        // return;

        // float posX = 20;
        // float posY = Gdx.graphics.getHeight() - 20;

        // font.draw(batch, "Bâtiment : " + name, posX, posY);
        // font.draw(batch, "Niveau : " + level, posX, posY - 20);
        // font.draw(batch, "Coût upgrade : " + upgradeCost, posX, posY - 40);
    }

    public int getTileX() {
        return x;
    }

    public int getTileY() {
        return y;
    }

    public int getTileWidth() {
        return width;
    }

    public int getTileHeight() {
        return height;
    }
}
