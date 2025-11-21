package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.utils.Json;
import com.badlogic.gdx.utils.JsonWriter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import com.valsara.sunnyseeds.entities.ABuilding;
import com.valsara.sunnyseeds.entities.Barn;
import com.valsara.sunnyseeds.entities.FarmHouse;
import com.valsara.sunnyseeds.entities.Field;
import com.valsara.sunnyseeds.entities.Hemp;
import com.valsara.sunnyseeds.entities.Plant;
import com.valsara.sunnyseeds.entities.ResourceStack;
import com.valsara.sunnyseeds.entities.ResourceType;
import com.valsara.sunnyseeds.entities.Well;
import com.valsara.sunnyseeds.entities.Mill;
import com.valsara.sunnyseeds.Assets;
import com.valsara.sunnyseeds.Constants;
import com.badlogic.gdx.audio.Sound;

public class GameState {

    private Barn barn;
    private FarmHouse farmHouse;
    private Well well;
    private Field[][] fields;
    private Assets assets;
    private Mill mill;
    private float sfxVolume = 1f;
    private final GameScreen gameScreen;

    private static final int FIELD_COLS = 2;
    private static final int FIELD_ROWS = 2;
    private ABuilding selectedBuilding;
    // Temps utilisé pour les animations / gameplay (seconds)
    private float gameTime = 0f;
    // Temps utilisé uniquement pour l'horloge (seconds in‑game)
    private float clockTime = 0f;
    private float timeScale = 1f;
    private boolean tutorialCompleted = false;
    // Accélère l’écoulement du temps : 1s IRL = 60s in-game (1 minute)
    private static final float TIME_SPEED = 60f;
    private static final int MINUTES_PER_DAY = 24 * 60;
    private static final int DAY_START_MINUTES = 6 * 60;
    private static final int NIGHT_START_MINUTES = 21 * 60;
    private static final String DEFAULT_SAVE_FILE = "savegame.json";
    private static final int PARAMETERS_TILE_X = Constants.MAP_WIDTH - 1;
    private static final int PARAMETERS_TILE_Y = Constants.MAP_HEIGHT - 1;
    private static final int HEMP_TILE_X = 4;
    private static final int HEMP_TILE_Y = 5;
    private static final int HEMP_SELL_TILE_X = 28;
    private static final int HEMP_SELL_TILE_Y = 6;
    private static final int HEMP_BUNDLE_SIZE = 10;
    private static final int HEMP_BUNDLE_PRICE = 100;
    private boolean hempEasterShown = false;
    private static final int[] FIELD_UPGRADE_COST_TIERS = { 50, 100, 150, 200 };

    public GameState(GameScreen gameScreen) {
        init();
        this.gameScreen = gameScreen;
    }

    public void setAssets(Assets assets) {
        this.assets = assets;
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = Math.max(0f, Math.min(1f, volume));
    }

    public static String getDefaultSaveFileName() {
        return DEFAULT_SAVE_FILE;
    }

    public static void deleteSaveFile() {
        FileHandle file = Gdx.files.local(DEFAULT_SAVE_FILE);
        if (file.exists()) {
            boolean deleted = file.delete();
            System.out.println("[GameState] Suppression de la sauvegarde (" + file.path() + ") : "
                    + (deleted ? "OK" : "ÉCHEC"));
        } else {
            System.out.println("[GameState] Aucune sauvegarde à supprimer (" + file.path() + ")");
        }
    }

    public void playBuySound() {
        if (assets != null) {
            playSound(assets.buySound);
        }
    }

    public void playSellSound() {
        if (assets != null) {
            playSound(assets.sellSound);
        }
    }

    public void playUpgradeSound() {
        if (assets != null) {
            playSound(assets.upgradeSound);
        }
    }

    private void init() {
        // Création des bâtiments
        barn = new Barn(20, 11, 7, 4, 3);
        barn.setGameState(this);
        barn.store(new ResourceStack(ResourceType.MONEY, 150));
        barn.store(new ResourceStack(ResourceType.WATER, 0));

        farmHouse = new FarmHouse(13, 12, 3, 3, 2, this);
        farmHouse.setGameState(this);

        well = new Well(16, 5, 2, 2, 120, 1.3, 3, farmHouse);
        well.setGameState(this);
        applyWellLevelStats();
        well.setCurrentWater(well.getMaxWater());

        mill = new Mill(5, 11, 3, 3, 3, farmHouse);
        mill.setGameState(this);
        fields = new Field[FIELD_COLS][FIELD_ROWS];

        fields[0][0] = new Field(7, 1, 8, 4, 3, farmHouse); // champ1
        fields[0][0].setContext(this, 0, 0);

        fields[1][0] = new Field(19, 1, 8, 4, 3, farmHouse); // champ2
        fields[1][0].setContext(this, 1, 0);

        fields[0][1] = new Field(7, 6, 8, 4, 3, farmHouse); // champ3
        fields[0][1].setContext(this, 0, 1);

        fields[1][1] = new Field(19, 6, 8, 4, 3, farmHouse); // champ4
        fields[1][1].setContext(this, 1, 1);

        // fields[0][1].water();
        // fields[1][1].water();
    }

    public void onHouseClosed() {
        gameScreen.onHouseClosed();
    }

    public void onFieldWatered() {
        if (gameScreen != null) {
            gameScreen.onFieldWatered();
        }
    }

    public void onFieldPlanted() {
        if (gameScreen != null) {
            gameScreen.onFieldPlanted();
        }
    }

    public ABuilding getBuildingAt(int tileX, int tileY) {
        if (barn.containsTile(tileX, tileY))
            return barn;
        if (farmHouse.containsTile(tileX, tileY))
            return farmHouse;
        if (mill.containsTile(tileX, tileY)) {
            return mill;
        }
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
        if (isParametersTile(tileX, tileY)) {
            selectedBuilding = null;
            System.out.println("Clicked on parameters tile");
            return;
        }
        ABuilding building = getBuildingAt(tileX, tileY);
        selectedBuilding = building;
        if (building != null) {
            building.onClick();
        }
    }

    public ABuilding getSelectedBuilding() {
        return selectedBuilding;
    }

    public void clearSelectedBuilding() {
        selectedBuilding = null;
    }

    public void update(float delta) {
        float scaledDelta = delta * timeScale;
        // avance le temps de jeu (animations, croissance…)
        gameTime += scaledDelta;
        // avance uniquement l’horloge (1s IRL = TIME_SPEED s en jeu)
        clockTime += scaledDelta * TIME_SPEED;
        // recharge du puits
        well.update(scaledDelta);
        if (mill != null) {
            mill.update(scaledDelta);
        }

        for (int x = 0; x < FIELD_COLS; x++) {
            for (int y = 0; y < FIELD_ROWS; y++) {
                fields[x][y].updateGrowth(scaledDelta);
            }
        }

    }

    public void applyRainWater(float delta) {
        if (delta <= 0f || fields == null) {
            return;
        }
        float refillRate = well != null ? (float) well.getRefillRate() : 0f;
        if (refillRate <= 0f) {
            return;
        }
        for (int x = 0; x < FIELD_COLS; x++) {
            for (int y = 0; y < FIELD_ROWS; y++) {
                Field field = fields[x][y];
                if (field != null) {
                    field.fillFromRain(refillRate, delta);
                }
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
        if (assets != null && assets.wateringSound != null) {
            assets.wateringSound.play(sfxVolume);
        }
        onFieldWatered();
    }

    /**
     * Planter une plante sur un champ donné.
     */
    public void plantOnField(int col, int row, Plant plant) {
        Field field = fields[col][row];
        if (plant == null || field == null || barn == null) {
            return;
        }
        if (!field.canPlant(plant)) {
            return;
        }

        int seedCost = Math.max(0, plant.getPlantingSeedCost());
        ResourceType seedType = plant.getSeedType();
        int moneyCost = Math.max(0, plant.getPlantingMoneyCost());

        int availableSeeds = barn.getQuantity(seedType);
        int availableMoney = barn.getQuantity(ResourceType.MONEY);

        if (availableSeeds < seedCost) {
            System.out.println("Pas assez de graines pour planter " + plant.getName() + " (" + availableSeeds + "/"
                    + seedCost + ")");
            return;
        }
        if (availableMoney < moneyCost) {
            System.out
                    .println("Pas assez de pièces pour planter " + plant.getName() + " (" + availableMoney + "/"
                            + moneyCost
                            + ")");
            return;
        }

        if (seedCost > 0) {
            barn.remove(seedType, seedCost);
        }
        if (moneyCost > 0) {
            barn.remove(ResourceType.MONEY, moneyCost);
        }
        field.plant(plant);
        onFieldPlanted();

        playSound(assets != null ? assets.plantingSound : null);
        if (moneyCost > 0) {
            System.out.println("Plantation de " + plant.getName() + " : -" + moneyCost + " pièces (reste "
                    + barn.getQuantity(ResourceType.MONEY) + ")");
        }
    }

    public boolean plantHempOnFirstAvailableField() {
        Hemp hemp = new Hemp();
        for (int c = 0; c < fields.length; c++) {
            for (int r = 0; r < fields[c].length; r++) {
                Field field = fields[c][r];
                if (field != null && field.canPlant(hemp)) {
                    plantOnField(c, r, hemp);
                    return true;
                }
            }
        }
        return false;
    }

    public int sellHempStock() {
        if (barn == null) {
            return 0;
        }
        int available = barn.getQuantity(ResourceType.HEMP);
        if (available <= 0) {
            return 0;
        }

        int maxMoney = barn.getMaxCapacity(ResourceType.MONEY);
        int currentMoney = barn.getQuantity(ResourceType.MONEY);
        int moneySpace = Math.max(0, maxMoney - currentMoney);

        // Prix proportionnel (10 unités -> 100 pièces)
        float pricePerUnit = HEMP_BUNDLE_PRICE / (float) HEMP_BUNDLE_SIZE;
        int coinsPotential = Math.round(available * pricePerUnit);
        int coinsToAdd = Math.min(coinsPotential, moneySpace);

        barn.remove(ResourceType.HEMP, available);
        if (coinsToAdd > 0) {
            barn.store(new ResourceStack(ResourceType.MONEY, coinsToAdd));
        }
        // Renvoie -1 si la vente a eu lieu mais que la capacité pièces était pleine.
        return coinsToAdd > 0 ? coinsToAdd : -1;
    }

    /**
     * Récolter un champ et ajouter la récolte dans la grange.
     */
    public void harvestField(int col, int row) {
        Field field = fields[col][row];
        if (field == null || barn == null || !field.canHarvest()) {
            return;
        }

        Plant plant = field.getCurrentPlant();
        ResourceStack harvestPreview = new ResourceStack(
                plant.getProduceType(),
                plant.getYieldAmount());

        if (!barn.canStore(harvestPreview)) {
            System.out.println("Pas assez de place dans la grange pour récolter " + harvestPreview.getType());
            return;
        }

        ResourceStack harvest = field.harvest();
        if (harvest != null) {
            barn.store(harvest);
            if (assets != null) {
                Sound sfx = harvest.getType() == ResourceType.WHEAT ? assets.wheatHarvestSound
                        : assets.vegetableHarvestSound;
                playSound(sfx);
            }
        }
    }

    // ---------- Getters utiles pour l'UI / le reste ----------

    public Field[][] getFields() {
        return fields;
    }

    public int getFieldUpgradeCost() {
        int totalUpgrades = getTotalFieldUpgrades();
        int index = Math.min(totalUpgrades, FIELD_UPGRADE_COST_TIERS.length - 1);
        return FIELD_UPGRADE_COST_TIERS[index];
    }

    private int getTotalFieldUpgrades() {
        if (fields == null) {
            return 0;
        }
        int upgrades = 0;
        for (Field[] column : fields) {
            if (column == null) {
                continue;
            }
            for (Field field : column) {
                if (field == null) {
                    continue;
                }
                upgrades += Math.max(0, field.getLevel() - 1);
            }
        }
        return upgrades;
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

    public Mill getMill() {
        return mill;
    }

    public boolean isParametersTile(int x, int y) {
        return x == PARAMETERS_TILE_X && y == PARAMETERS_TILE_Y;
    }

    public boolean isHempPlantTile(int x, int y) {
        return x == HEMP_TILE_X && y == HEMP_TILE_Y;
    }

    public boolean isHempSellTile(int x, int y) {
        return x == HEMP_SELL_TILE_X && y == HEMP_SELL_TILE_Y;
    }

    private void applyWellLevelStats() {
        if (well == null) {
            return;
        }
        int lvl = well.getLevel();
        if (lvl <= 1) {
            well.setMaxWater(120);
            well.setRefillRate(1.3);
        } else {
            well.setMaxWater(250);
            well.setRefillRate(1.7);
        }
    }

    public void onWellUpgraded() {
        applyWellLevelStats();
    }

    // ---------- Sauvegarde / chargement ----------

    public boolean saveToFile() {
        return saveToFile(DEFAULT_SAVE_FILE);
    }

    public boolean saveToFile(String fileName) {
        try {
            SaveData data = buildSaveData();
            Json json = new Json();
            json.setOutputType(JsonWriter.OutputType.json);
            FileHandle file = Gdx.files.local(fileName);
            file.writeString(json.toJson(data), false);
            System.out.println("Partie sauvegardée dans " + file.file().getAbsolutePath() + " (" + file.length()
                    + " octets)");
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public boolean loadFromFile() {
        return loadFromFile(DEFAULT_SAVE_FILE);
    }

    public boolean loadFromFile(String fileName) {
        FileHandle file = Gdx.files.local(fileName);
        if (!file.exists()) {
            System.out.println("Fichier de sauvegarde introuvable (" + file.file().getAbsolutePath() + ")");
            return false;
        }
        if (file.length() == 0) {
            System.out.println("Fichier de sauvegarde vide (" + file.file().getAbsolutePath() + ")");
            return false;
        }
        try {
            Json json = new Json();
            SaveData data = json.fromJson(SaveData.class, file.readString());
            applySaveData(data);
            System.out.println("Partie chargée depuis " + file.file().getAbsolutePath());
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public void setTimeScale(float timeScale) {
        this.timeScale = Math.max(0f, timeScale);
        if (gameScreen != null) {
            gameScreen.onTimeScaleChanged(this.timeScale);
        }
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

    private Field getField(int col, int row) {
        if (col < 0 || col >= fields.length) {
            return null;
        }
        if (row < 0 || row >= fields[col].length) {
            return null;
        }
        return fields[col][row];
    }

    private SaveData buildSaveData() {
        SaveData data = new SaveData();
        data.gameTime = gameTime;
        data.clockTime = clockTime;
        data.timeScale = timeScale;
        data.tutorialCompleted = isTutorialCompleted();
        data.hempEasterShown = hempEasterShown;

        data.millLevel = mill.getLevel();
        data.millUpgradeCost = mill.getUpgradeCost();
        data.barnLevel = barn.getLevel();
        data.barnUpgradeCost = barn.getUpgradeCost();
        data.farmHouseLevel = farmHouse.getLevel();
        data.farmHouseUpgradeCost = farmHouse.getUpgradeCost();
        data.wellLevel = well.getLevel();
        data.wellUpgradeCost = well.getUpgradeCost();
        data.wellWater = well.getCurrentWater();

        data.barnResources = new java.util.HashMap<>();
        for (ResourceType type : ResourceType.values()) {
            data.barnResources.put(type.name(), barn.getQuantity(type));
        }

        data.fields = new ArrayList<>();
        for (int c = 0; c < fields.length; c++) {
            for (int r = 0; r < fields[c].length; r++) {
                Field f = fields[c][r];
                if (f != null) {
                    data.fields.add(f.toSaveData(c, r));
                }
            }
        }
        return data;
    }

    private void applySaveData(SaveData data) {
        if (data == null) {
            return;
        }
        this.gameTime = data.gameTime;
        this.clockTime = data.clockTime;
        this.timeScale = data.timeScale > 0 ? data.timeScale : this.timeScale;
        if (data.hempEasterShown != null) {
            this.hempEasterShown = data.hempEasterShown;
        }

        barn.setLevelAndUpgradeCost(
                data.barnLevel > 0 ? data.barnLevel : barn.getLevel(),
                data.barnUpgradeCost > 0 ? data.barnUpgradeCost : barn.getUpgradeCost());
        mill.setLevelAndUpgradeCost(
                data.millLevel > 0 ? data.millLevel : mill.getLevel(),
                data.millUpgradeCost > 0 ? data.millUpgradeCost : mill.getUpgradeCost());
        farmHouse.setLevelAndUpgradeCost(
                data.farmHouseLevel > 0 ? data.farmHouseLevel : farmHouse.getLevel(),
                data.farmHouseUpgradeCost > 0 ? data.farmHouseUpgradeCost : farmHouse.getUpgradeCost());
        well.setLevelAndUpgradeCost(
                data.wellLevel > 0 ? data.wellLevel : well.getLevel(),
                data.wellUpgradeCost > 0 ? data.wellUpgradeCost : well.getUpgradeCost());
        applyWellLevelStats();
        well.setCurrentWater(data.wellWater);

        if (data.barnResources != null) {
            for (ResourceType type : ResourceType.values()) {
                Integer qty = data.barnResources.get(type.name());
                if (qty != null) {
                    barn.setQuantity(type, qty);
                }
            }
        }

        if (data.tutorialCompleted != null) {
            setTutorialCompleted(data.tutorialCompleted);
        }

        if (data.fields != null) {
            for (Field.FieldSaveData fData : data.fields) {
                Field f = getField(fData.col, fData.row);
                if (f != null) {
                    f.applySaveData(fData);
                }
            }
        }
    }

    public void playWellSound() {
        if (assets != null) {
            playSound(assets.wellSound);
        }
    }

    public boolean isTutorialCompleted() {
        return tutorialCompleted;
    }

    public void setTutorialCompleted(boolean completed) {
        tutorialCompleted = completed;
    }

    public boolean isHempEasterShown() {
        return hempEasterShown;
    }

    public void setHempEasterShown(boolean shown) {
        hempEasterShown = shown;
    }

    public static class SaveData {
        public float gameTime;
        public float clockTime;
        public float timeScale;
        public int barnLevel;
        public int barnUpgradeCost;
        public int farmHouseLevel;
        public int farmHouseUpgradeCost;
        public int wellLevel;
        public int wellUpgradeCost;
        public int wellWater;
        public int millLevel;
        public int millUpgradeCost;
        public Map<String, Integer> barnResources;
        public List<Field.FieldSaveData> fields;
        public Boolean tutorialCompleted;
        public Boolean hempEasterShown;
    }

    private void playSound(Sound sound) {
        if (sound != null) {
            sound.play(sfxVolume);
        }
    }
}
