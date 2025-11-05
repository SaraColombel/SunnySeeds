package com.valsara.sunnyseeds.entities;

// import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;

public abstract class ABuilding implements IInspectable {
    private static int nextId = 0;
    private final int id;
    private final String name;
    private final int x, y;
    private final int width, height;
    private int upgradeCost;
    private int level;
    private boolean isSelected;
    private final int maxLevel;

    public ABuilding(String name, int x, int y, int width, int height, int maxLevel) {
        this.name = name;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.upgradeCost = 50;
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

    public int getId() {
        return id;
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
    public void renderUI(SpriteBatch batch, BitmapFont font) {
        // if (!isSelected)
        // return;

        // float posX = 20;
        // float posY = Gdx.graphics.getHeight() - 20;

        // font.draw(batch, "Bâtiment : " + name, posX, posY);
        // font.draw(batch, "Niveau : " + level, posX, posY - 20);
        // font.draw(batch, "Coût upgrade : " + upgradeCost, posX, posY - 40);
    }
}
