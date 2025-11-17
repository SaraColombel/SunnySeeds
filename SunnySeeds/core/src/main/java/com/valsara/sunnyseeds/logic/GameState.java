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
    // Temps utilisé pour les animations / gameplay (seconds)
    private float gameTime = 0f;
    // Temps utilisé uniquement pour l'horloge (seconds in‑game)
    private float clockTime = 0f;
    private float timeScale = 1f;
    // Accélère l’écoulement du temps : 1s IRL = 60s in-game (1 minute)
    private static final float TIME_SPEED = 60f;
    private static final int MINUTES_PER_DAY = 24 * 60;
    private static final int DAY_START_MINUTES = 6 * 60;
    private static final int NIGHT_START_MINUTES = 21 * 60;

    public GameState() {
        init();
    }

    private void init() {
        // Création des bâtiments
        barn = new Barn(20, 11, 7, 4, 400, 3);
        barn.setGameState(this);
        barn.store(new ResourceStack(ResourceType.MONEY, 500));
        barn.store(new ResourceStack(ResourceType.WATER, 200));

        farmHouse = new FarmHouse(13, 12, 3, 3, 2);
        farmHouse.setGameState(this);
        well = new Well(16, 5, 2, 2, 100, 1.0, 3, farmHouse);
        well.setGameState(this);
        fields = new Field[FIELD_COLS][FIELD_ROWS];

        fields[0][0] = new Field(7, 1, 8, 4, 3, farmHouse); // champ1
        fields[0][0].setContext(this, 0, 0);

        fields[1][0] = new Field(19, 1, 8, 4, 3, farmHouse); // champ2
        fields[1][0].setContext(this, 1, 0);

        fields[0][1] = new Field(7, 6, 8, 4, 3, farmHouse); // champ3
        fields[0][1].setContext(this, 0, 1);

        fields[1][1] = new Field(19, 6, 8, 4, 3, farmHouse); // champ4
        fields[1][1].setContext(this, 1, 1);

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
        // avance le temps de jeu (animations, croissance…)
        gameTime += scaledDelta;
        // avance uniquement l’horloge (1s IRL = TIME_SPEED s en jeu)
        clockTime += scaledDelta * TIME_SPEED;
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
        Barn barn = getBarn();

        int available = barn.getQuantity(ResourceType.WATER);
        if (available <= 0) {
            System.out.println("Pas assez d'eau dans la grange !");
            return;
        }

        int waterNeeded = field.water();

        if (waterNeeded <= 0) {
            System.out.println("Ce champ n’a pas besoin d’être arrosé !");
            return;
        }

        if (waterNeeded > available) {
            System.out.println("Pas assez d’eau : besoin de " + waterNeeded + ", dispo " + available);
            return;
        }

        barn.remove(ResourceType.WATER, waterNeeded);
        System.out
                .println("Champ arrosé, -" + waterNeeded + " eau (reste " + barn.getQuantity(ResourceType.WATER) + ")");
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

    public int getFarmLevel() {
        return farmHouse != null ? farmHouse.getLevel() : 1;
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

    public String getFormattedTime() {
        int minutesOfDay = getMinutesOfDay();
        int hour = minutesOfDay / 60;
        int minute = minutesOfDay % 60;
        return String.format("%02d:%02d", hour, minute);
    }

    public boolean isDayTime() {
        int minutesOfDay = getMinutesOfDay();
        return minutesOfDay >= DAY_START_MINUTES && minutesOfDay < NIGHT_START_MINUTES;
    }

    public int getCurrentHour() {
        return getMinutesOfDay() / 60;
    }

    public int getCurrentMinute() {
        return getMinutesOfDay() % 60;
    }

    private int getMinutesOfDay() {
        int totalMinutes = (int) (clockTime / 60f);
        int minutesOfDay = (DAY_START_MINUTES + totalMinutes) % MINUTES_PER_DAY;
        if (minutesOfDay < 0) {
            minutesOfDay += MINUTES_PER_DAY;
        }
        return minutesOfDay;
    }
}
