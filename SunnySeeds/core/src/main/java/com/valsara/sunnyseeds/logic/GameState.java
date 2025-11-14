package com.valsara.sunnyseeds.logic;

import com.valsara.sunnyseeds.entities.ABuilding;
import com.valsara.sunnyseeds.entities.Barn;
import com.valsara.sunnyseeds.entities.FarmHouse;
import com.valsara.sunnyseeds.entities.Field;
import com.valsara.sunnyseeds.entities.Plant;
import com.valsara.sunnyseeds.entities.ResourceStack;
import com.valsara.sunnyseeds.entities.ResourceType;
import com.valsara.sunnyseeds.entities.Well;

public class GameState {

    private Barn barn;
    private FarmHouse farmHouse;
    private Well well;
    private Field[][] fields;
    private ResourceStack money;

    private static final int FIELD_COLS = 2;
    private static final int FIELD_ROWS = 2;
    private ABuilding selectedBuilding;
    private float gameTime = 0f;
    private float timeScale = 1f;

    public GameState() {
        init();
    }

    private void init() {
        // Le joueur commence avec 100 pièces
        money = new ResourceStack(ResourceType.MONEY, 100);

        // Création des bâtiments
        barn = new Barn(20, 11, 7, 4, 200, 3);
        farmHouse = new FarmHouse(13, 12, 3, 3, 3);
        well = new Well(16, 15, 2, 2, 100, 2.0, 3);

        fields = new Field[FIELD_COLS][FIELD_ROWS];

        fields[0][0] = new Field(7, 1, 8, 4, 3, farmHouse); // champ1
        fields[1][0] = new Field(19, 1, 8, 4, 3, farmHouse); // champ2
        fields[0][1] = new Field(7, 6, 8, 4, 3, farmHouse); // champ3
        fields[1][1] = new Field(19, 6, 8, 4, 3, farmHouse); // champ4

        fields[0][1].water();
        fields[1][1].water();
    }

    public ABuilding getBuildingAt(int tileX, int tileY) {
        if (barn.containsTile(tileX, tileY))
            return barn;
        if (farmHouse.containsTile(tileX, tileY))
            return farmHouse;
        if (well.containsTile(tileX, tileY))
            return well;

        for (int x = 0; x < FIELD_COLS; x++) {
            for (int y = 0; y < FIELD_ROWS; y++) {
                Field field = fields[x][y];
                if (field.containsTile(tileX, tileY)) {
                    return field;
                }
            }
        }

        return null;
    }

    public void selectBuildingAt(int tileX, int tileY) {
        ABuilding building = getBuildingAt(tileX, tileY);
        selectedBuilding = building;
        if (building != null) {
            building.onClick();
        }
    }

    public ABuilding getSelectedBuilding() {
        return selectedBuilding;
    }

    public void update(float delta) {
        float scaledDelta = delta * timeScale;
        // avance l’horloge globale
        gameTime += scaledDelta;
        // recharge du puits
        well.update(scaledDelta);

        for (int x = 0; x < FIELD_COLS; x++) {
            for (int y = 0; y < FIELD_ROWS; y++) {
                fields[x][y].updateGrowth(scaledDelta);
            }
        }

    }

    // ---------- Actions de gameplay ----------

    /**
     * Arroser un champ.
     * Le champ renvoie la quantité d'eau qu'il a réellement utilisée,
     * et la grange consomme cette eau.
     */
    public void waterField(int col, int row) {
        Field field = fields[col][row];

        int used = field.water();

        if (used > 0) {
            barn.remove(ResourceType.WATER, used);
        }
    }

    /**
     * Planter une plante sur un champ donné.
     */
    public void plantOnField(int col, int row, Plant plant) {
        Field field = fields[col][row];
        field.plant(plant);
    }

    /**
     * Récolter un champ et ajouter la récolte dans la grange.
     */
    public void harvestField(int col, int row) {
        Field field = fields[col][row];
        ResourceStack harvest = field.harvest();
        if (harvest != null) {
            barn.store(harvest);
        }
    }

    // ---------- Getters utiles pour l'UI / le reste ----------

    public Field[][] getFields() {
        return fields;
    }

    public Barn getBarn() {
        return barn;
    }

    public FarmHouse getFarmHouse() {
        return farmHouse;
    }

    public Well getWell() {
        return well;
    }

    public ResourceStack getMoney() {
        return money;
    }

    public void setTimeScale(float timeScale) {
        this.timeScale = Math.max(0f, timeScale);
    }

    public float getTimeScale() {
        return timeScale;
    }

    public float getGameTime() {
        return gameTime;
    }

}
