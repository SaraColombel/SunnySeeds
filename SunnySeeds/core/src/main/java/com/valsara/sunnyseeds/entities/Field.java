package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.valsara.sunnyseeds.logic.GameState;
import com.valsara.sunnyseeds.ui.MessageOverlay;

import java.util.*;
import java.util.function.Supplier;

import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Field extends ABuilding {

    public enum FieldState {
        DRY,
        WET
    }

    public enum CultivationState {
        FALLOW,
        PLANTED,
        EMPTY
    }

    private Plant currentPlant;
    private float waterConsumptionBuffer;
    private float rainFillBuffer;
    private double growthProgress;
    private int waterLevel;
    private CultivationState cultivationState;
    private FieldState state;

    private static final int MAX_WATER = 100;
    private static final float SECONDS_PER_GAME_HOUR = 60f; // scale 1 in-game hour to 1 real minute

    public Field(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel,
            FarmHouse farmhouse) {
        super("Field", tileX, tileY, tileWidth, tileHeight, maxLevel, 100);
        this.currentPlant = null;
        this.waterConsumptionBuffer = 0f;
        this.rainFillBuffer = 0f;
        this.growthProgress = 0.0;
        this.waterLevel = 0;
        this.cultivationState = CultivationState.EMPTY;
        this.state = FieldState.DRY;
        this.farmHouse = farmhouse;
    }

    // --------- Gestion plantation ---------

    public boolean canPlant(Plant plant) {
        return plant != null
                && cultivationState == CultivationState.EMPTY
                && state == FieldState.WET
                && waterLevel > 0;
    }

    public void plant(Plant plant) {
        if (!canPlant(plant)) {
            return;
        }
        this.currentPlant = plant;
        this.waterConsumptionBuffer = 0f;
        this.growthProgress = 0.0;
        this.cultivationState = CultivationState.PLANTED;
    }

    // --------- Arrosage ---------

    public int water() {
        int waterNeeded = MAX_WATER - waterLevel;
        if (waterNeeded <= 0) {
            return 0;
        }

        waterLevel = MAX_WATER;
        state = FieldState.WET;
        waterConsumptionBuffer = 0f;
        refreshWaterLabel();
        refreshWaterButtonCost();
        return waterNeeded;
    }

    private void drainWater(float drainPerSecond, float delta) {
        if (drainPerSecond <= 0f || waterLevel <= 0) {
            return;
        }

        float waterToConsume = drainPerSecond * delta + waterConsumptionBuffer;
        int units = (int) waterToConsume;
        waterConsumptionBuffer = waterToConsume - units;

        if (units > 0) {
            waterLevel = Math.max(0, waterLevel - units);
            refreshWaterLabel();
            refreshWaterButtonCost();
        }

        if (waterLevel <= 0) {
            waterLevel = 0;
            state = FieldState.DRY;
            waterConsumptionBuffer = 0f;
            rainFillBuffer = 0f;
            refreshWaterButtonCost();
        }
    }

    public void fillFromRain(float unitsPerSecond, float delta) {
        if (unitsPerSecond <= 0f || delta <= 0f || waterLevel >= MAX_WATER) {
            return;
        }
        rainFillBuffer += unitsPerSecond * delta;
        int units = (int) rainFillBuffer;
        if (units <= 0) {
            return;
        }
        rainFillBuffer -= units;
        int previousLevel = waterLevel;
        waterLevel = Math.min(MAX_WATER, waterLevel + units);
        if (waterLevel > previousLevel) {
            state = FieldState.WET;
            refreshWaterLabel();
            refreshWaterButtonCost();
        }
        if (waterLevel >= MAX_WATER) {
            rainFillBuffer = 0f;
        }
    }

    // --------- Croissance ---------

    public void updateGrowth(float delta) {
        boolean planted = cultivationState == CultivationState.PLANTED && currentPlant != null;
        boolean fieldWet = state == FieldState.WET;

        float drainRate = 0f;
        if (fieldWet && planted && !currentPlant.isMature()) {
            float consumptionPerHour = Math.max(0f, currentPlant.getWaterConsumptionPerHour());
            drainRate = consumptionPerHour / SECONDS_PER_GAME_HOUR;
        }

        if (fieldWet && planted && waterLevel > 0) {
            currentPlant.update(delta);
            growthProgress = currentPlant.getGrowthProgressRatio();
        }

        if (fieldWet) {
            drainWater(drainRate, delta);
        }
        if (cultivationState == CultivationState.PLANTED && currentUiStage != null) {
            refreshPlantedUi();
        }
    }

    public boolean canHarvest() {
        return cultivationState == CultivationState.PLANTED
                && currentPlant != null
                && currentPlant.isMature();
    }

    public ResourceStack harvest() {
        if (!canHarvest()) {
            return null;
        }

        // Création de la récolte
        ResourceStack harvestStack = new ResourceStack(
                currentPlant.getProduceType(),
                currentPlant.getYieldAmount());

        // On vide le champ
        currentPlant = null;
        cultivationState = CultivationState.EMPTY;
        growthProgress = 0.0;

        return harvestStack;
    }

    // --------- Getters utiles ---------

    public boolean isPlanted() {
        return cultivationState == CultivationState.PLANTED;
    }

    public boolean isThirsty() {
        return waterLevel <= 0 || state == FieldState.DRY;
    }

    public double getGrowthProgress() {
        return growthProgress;
    }

    public Plant getCurrentPlant() {
        return currentPlant;
    }

    public FieldSaveData toSaveData(int colIndex, int rowIndex) {
        FieldSaveData data = new FieldSaveData();
        data.col = colIndex;
        data.row = rowIndex;
        data.waterLevel = waterLevel;
        data.state = state;
        data.cultivationState = cultivationState;
        data.level = level;
        data.upgradeCost = upgradeCost;
        if (currentPlant != null) {
            data.plantType = currentPlant.getProduceType();
            data.plantElapsedTime = currentPlant.getElapsedTime();
        }
        return data;
    }

    public void applySaveData(FieldSaveData data) {
        if (data == null) {
            return;
        }
        this.waterLevel = Math.max(0, data.waterLevel);
        this.state = data.state != null ? data.state : FieldState.DRY;
        this.cultivationState = data.cultivationState != null ? data.cultivationState : CultivationState.EMPTY;

        if (data.plantType != null && this.cultivationState == CultivationState.PLANTED) {
            Plant plant = createPlant(data.plantType);
            if (plant != null) {
                plant.setElapsedTime(data.plantElapsedTime);
                this.currentPlant = plant;
                this.growthProgress = plant.getGrowthProgressRatio();
            }
        } else {
            this.currentPlant = null;
            this.growthProgress = 0.0;
        }

        setLevelAndUpgradeCost(data.level > 0 ? data.level : this.level,
                data.upgradeCost > 0 ? data.upgradeCost : this.upgradeCost);
    }

    private Plant createPlant(ResourceType type) {
        return switch (type) {
            case WHEAT -> new Wheat();
            case CARROT -> new Carrot();
            default -> null;
        };
    }

    public FieldState getState() {
        return state;
    }

    public CultivationState getCultivationState() {
        return cultivationState;
    }

    public int getWaterLevel() {
        return waterLevel;
    }

    @Override
    public int getUpgradeCost() {
        if (gameState != null) {
            return gameState.getFieldUpgradeCost();
        }
        return 50;
    }

    public static class FieldSaveData {
        public int col;
        public int row;
        public int waterLevel;
        public FieldState state;
        public CultivationState cultivationState;
        public int level;
        public int upgradeCost;
        public ResourceType plantType;
        public float plantElapsedTime;
    }

    // Attributs de classe (Field)
    private Group uiRoot;
    private Image background, upgradeBg;
    private Label uiTitle, stateLabel, levelLabel, waterLabel, upgradeLabel, priceLabel;
    private Label plantedStateValueLabel;
    private BitmapFont blackFont, extraBoldFont, boldFont, mediumFont, smallFont;

    private List<Supplier<Plant>> plantSuppliers;
    private final FarmHouse farmHouse;
    private GameState gameState;
    private int col;
    private int row;
    private String stateText;

    // pour les icônes
    private Texture waterTex, seedTex, coinTex, cropBgTex;
    private static final float SMALL_ICON_HEIGHT = 24f;
    private Image waterIcon;
    private Label waterButtonCostLabel;
    private Image harvestButtonImage;
    private Texture harvestReadyTexture;
    private Texture harvestDisabledTexture;
    private Stage currentUiStage;
    private float plantedStateLabelY;
    private boolean harvestReadyState;

    // Méthode principale
    @Override
    public void renderUI(Stage uiStage) {
        currentUiStage = uiStage;
        waterButtonCostLabel = null;
        plantedStateValueLabel = null;
        harvestButtonImage = null;
        initFonts();
        createLayout(uiStage);
        addTitles();
        addWaterStatus();

        addStateSpecificContent(uiStage);

        addUpgradeButton(uiStage);
        addCloseButton(uiStage);
        uiStage.addActor(uiRoot);
    }

    // ---------- SOUS-FONCTIONS ----------

    // 1. Polices
    private void initFonts() {
        FreeTypeFontGenerator lightGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Light.ttf"));
        FreeTypeFontGenerator regularGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Regular.ttf"));
        FreeTypeFontGenerator boldGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));
        FreeTypeFontGenerator extraBoldGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Nunito-ExtraBold.ttf"));
        FreeTypeFontGenerator blackGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Black.ttf"));
        FreeTypeFontGenerator mediumGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Medium.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter blackParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        blackParam.size = 34;
        blackFont = blackGen.generateFont(blackParam);

        FreeTypeFontGenerator.FreeTypeFontParameter extraBoldParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        extraBoldParam.size = 32;
        extraBoldFont = extraBoldGen.generateFont(extraBoldParam);

        FreeTypeFontGenerator.FreeTypeFontParameter boldParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        boldParam.size = 26;
        boldFont = boldGen.generateFont(boldParam);

        FreeTypeFontGenerator.FreeTypeFontParameter mediumParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        mediumParam.size = 23;
        mediumFont = mediumGen.generateFont(mediumParam);

        FreeTypeFontGenerator.FreeTypeFontParameter smallParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = 20;
        smallFont = regularGen.generateFont(smallParam);

        lightGen.dispose();
        regularGen.dispose();
        boldGen.dispose();
        extraBoldGen.dispose();
        blackGen.dispose();
        mediumGen.dispose();
    }

    // 2. Background
    private void createLayout(Stage uiStage) {
        uiRoot = new Group();

        background = new Image(new Texture(Gdx.files.internal("Figma/UI.png")));
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);

        centerUiRoot(uiStage);

        // textures communes
        waterTex = new Texture(Gdx.files.internal("Figma/icon/water.png"));
        seedTex = new Texture(Gdx.files.internal("Figma/icon/wheat_seed.png"));
        coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        cropBgTex = new Texture(Gdx.files.internal("Figma/field_row.png"));

        // Différentes graines
        plantSuppliers = new ArrayList<>();
        plantSuppliers.add(Wheat::new);
        plantSuppliers.add(Carrot::new);

    }

    // 3. Titres (Field / State / Level)
    private void addTitles() {
        uiTitle = new Label("Champ", new Label.LabelStyle(blackFont, Color.valueOf("5A4630")));
        uiTitle.setAlignment(Align.center);
        centerLabelHorizontally(uiTitle, background.getHeight() - 55);
        uiRoot.addActor(uiTitle);

        String moistureText = state == FieldState.WET ? "Humide" : "Sec";
        String cultivationText = cultivationState == CultivationState.PLANTED
                ? (currentPlant != null ? currentPlant.getName() : "Planté")
                : "En friche";
        if (state == FieldState.WET && cultivationState == CultivationState.PLANTED) {
            stateText = cultivationText;
        } else {
            stateText = moistureText;
        }
        stateLabel = new Label(stateText, new Label.LabelStyle(extraBoldFont, Color.valueOf("5A4630")));
        stateLabel.setAlignment(Align.center);
        centerLabelHorizontally(stateLabel, background.getHeight() - 120);
        uiRoot.addActor(stateLabel);

        levelLabel = new Label("Level " + level,
                new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        levelLabel.setAlignment(Align.center);
        centerLabelHorizontally(levelLabel, background.getHeight() - 170);
        uiRoot.addActor(levelLabel);
    }

    // 4. Statut d’eau (icône + niv)
    private void addWaterStatus() {
        waterIcon = createSmallIcon(waterTex);

        float centerX = background.getWidth() / 2f;
        float waterY = background.getHeight() - 230;

        waterIcon.setPosition(centerX - 50, waterY + 29);
        uiRoot.addActor(waterIcon);

        String waterText = waterLevel + "/" + MAX_WATER;
        waterLabel = new Label(waterText, new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        waterLabel.setPosition(centerX - 20, waterY + 25);
        uiRoot.addActor(waterLabel);
    }

    private void refreshWaterLabel() {
        if (waterLabel != null) {
            waterLabel.setText(waterLevel + "/" + MAX_WATER);
        }
    }

    private void refreshWaterButtonCost() {
        if (waterButtonCostLabel != null) {
            int waterCost = Math.max(0, MAX_WATER - waterLevel);
            waterButtonCostLabel.setText(String.valueOf(waterCost));
            waterButtonCostLabel.pack();
        }
    }

    // 5. Ajout du content en fonction du state du champ
    private void addStateSpecificContent(Stage uiStage) {
        if (cultivationState == CultivationState.PLANTED) {
            buildPlantedUI(uiStage);
            return;
        }

        if (state == FieldState.WET) {
            buildWetUI(farmHouse, uiStage);
        } else {
            buildDryUI(uiStage);
        }
    }

    // 6. Bouton d’upgrade
    private void addUpgradeButton(Stage uiStage) {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.6f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f;
        upgradeBg.setPosition(btnX, btnY);
        uiRoot.addActor(upgradeBg);

        upgradeLabel = new Label("Améliorer", new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        upgradeLabel.setPosition(btnX + 50, btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        Image coinIconLocal = new Image(coinTex);
        float coinScale = 0.30f;
        coinIconLocal.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIconLocal.setPosition(upgradeLabel.getX() + upgradeLabel.getWidth() + 25,
                btnY + (upgradeBg.getHeight() - coinIconLocal.getHeight()) / 2f - 1);
        uiRoot.addActor(coinIconLocal);

        priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        priceLabel.setPosition(coinIconLocal.getX() + coinIconLocal.getWidth() + 5,
                btnY + (upgradeBg.getHeight() - priceLabel.getHeight()) / 2f);
        uiRoot.addActor(priceLabel);

        upgradeBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Barn barn = gameState != null ? gameState.getBarn() : null;
                int cost = getUpgradeCost();
                int requiredLevel = level + 1;
                int farmLevel = gameState != null ? gameState.getFarmLevel() : level;

                if (farmLevel < requiredLevel) {
                    MessageOverlay.show(uiStage, "Maison niveau " + requiredLevel + " requis", false, boldFont);
                    return;
                }

                if (barn == null || barn.getQuantity(ResourceType.MONEY) < cost) {
                    MessageOverlay.show(uiStage, "Pas assez de pièces", false, boldFont);
                    return;
                }

                barn.remove(ResourceType.MONEY, cost);
                if (upgrade()) {
                    MessageOverlay.show(uiStage, "Champ amélioré", true, boldFont);
                    uiStage.clear();
                    Field.this.renderUI(uiStage);
                }
            }
        });
    }

    private void addCloseButton(Stage uiStage) {
        Label closeLabel = new Label("X", new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        closeLabel.pack();
        float padding = 12f;
        float x = background.getWidth() - closeLabel.getWidth() - padding - 20f;
        float y = background.getHeight() - closeLabel.getHeight() - padding - 35f;
        closeLabel.setPosition(x, y);
        uiRoot.addActor(closeLabel);

        closeLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x1, float y1) {
                uiStage.clear();
                if (gameState != null) {
                    gameState.clearSelectedBuilding();
                }
            }
        });
    }

    private void centerUiRoot(Stage uiStage) {
        float viewportWidth = uiStage.getViewport().getWorldWidth();
        float viewportHeight = uiStage.getViewport().getWorldHeight();
        float panelX = (viewportWidth - background.getWidth()) / 2f;
        float panelY = (viewportHeight - background.getHeight()) / 2f;
        uiRoot.setPosition(panelX, panelY);
    }

    private void centerLabelHorizontally(Label label, float y) {
        label.pack();
        float centeredX = (background.getWidth() - label.getWidth()) / 2f;
        label.setPosition(centeredX, y);
    }

    // Taille des icones
    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
    }

    // CONTENT STATE ALL FIELDS
    // Content WET Field
    private void buildWetUI(FarmHouse farmhouse, Stage uiStage) {
        float firstRowY = background.getHeight() / 2f - 40;
        float rowSpacing = 100f;

        int level = farmhouse.getLevel();

        for (int i = 0; i < plantSuppliers.size(); i++) {
            Supplier<Plant> supplier = plantSuppliers.get(i);
            Plant template = supplier.get();

            boolean unlocked = !(template instanceof Carrot) || level >= 2;
            addCropRow(template, supplier, firstRowY - i * rowSpacing, uiStage, unlocked);
        }
    }

    public void setContext(GameState gameState, int col, int row) {
        this.gameState = gameState;
        this.col = col;
        this.row = row;
    }

    // Crée une ligne de culture (nom + coûts + icône rond à droite)
    private void addCropRow(Plant template, Supplier<Plant> supplier, float y, Stage uiStage, boolean unlocked) {

        // fond jaune arrondi
        Image rowBg = new Image(cropBgTex);
        float rowScale = 0.5f;
        rowBg.setSize(cropBgTex.getWidth() * rowScale, cropBgTex.getHeight() * rowScale);
        rowBg.setPosition(60, y + 70);
        uiRoot.addActor(rowBg);

        // nom de la culture (ex: "BLÉ", "CAROTTES")
        Label.LabelStyle nameStyle = new Label.LabelStyle(mediumFont, Color.valueOf("5A4630"));
        // nameStyle.font.getData().setScale(0.8f);

        Label nameLabel = new Label(template.getName(), nameStyle);
        nameLabel.setPosition(rowBg.getX() + 20, rowBg.getY() + rowBg.getHeight() - 45);
        uiRoot.addActor(nameLabel);

        float iconY = rowBg.getY() + 12;
        float x = rowBg.getX() + 20;
        float spacing = 5f;

        // eau
        Image water = createSmallIcon(waterTex);
        water.setPosition(x - 3, iconY);
        uiRoot.addActor(water);

        Label waterCostLabel = new Label(template.getWaterConsumptionPerHour() + "/h",
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        waterCostLabel.pack();
        waterCostLabel.setPosition(water.getX() + water.getWidth() + spacing, iconY - 3);
        uiRoot.addActor(waterCostLabel);

        float costSpacing = 20f;

        // graines
        Image seed = createSmallIcon(seedTex);
        seed.setPosition(waterCostLabel.getX() + waterCostLabel.getWidth() + costSpacing, iconY);
        uiRoot.addActor(seed);

        Label seedLabel = new Label(String.valueOf(template.getPlantingSeedCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        seedLabel.setPosition(seed.getX() + seed.getWidth() + spacing, iconY - 3);
        uiRoot.addActor(seedLabel);

        // pièces
        Image coin = createSmallIcon(coinTex);
        coin.setPosition(seedLabel.getX() + seedLabel.getWidth() + costSpacing, iconY);
        uiRoot.addActor(coin);

        Label moneyLabel = new Label(String.valueOf(template.getPlantingMoneyCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        moneyLabel.setPosition(coin.getX() + coin.getWidth() + spacing, iconY - 3);
        uiRoot.addActor(moneyLabel);

        // icône rond à droite (dispo / grisée)
        String iconPath = unlocked ? "Figma/button/plant.png" : "Figma/button/disabled.png";
        Image roundIcon = new Image(new Texture(Gdx.files.internal(iconPath)));
        float roundScale = 0.5f;
        roundIcon.setSize(roundIcon.getWidth() * roundScale, roundIcon.getHeight() * roundScale);
        roundIcon.setPosition(rowBg.getX() + rowBg.getWidth() - roundIcon.getWidth() - 25,
                rowBg.getY() + (rowBg.getHeight() - roundIcon.getHeight()) / 2f);
        uiRoot.addActor(roundIcon);

        // --- icône de la ressource dynamique ---
        String resourceName = template.getProduceType().name().toLowerCase();
        String resIconPath = "Figma/icon/" + resourceName + "_icon.png";

        if (Gdx.files.internal(resIconPath).exists()) {
            Image resIcon = new Image(new Texture(Gdx.files.internal(resIconPath)));
            resIcon.setTouchable(Touchable.disabled);
            uiRoot.addActor(resIcon);

            float targetSize = 37f;
            float maxSide = Math.max(resIcon.getWidth(), resIcon.getHeight());
            float scale = targetSize / maxSide;

            resIcon.setSize(resIcon.getWidth() * scale, resIcon.getHeight() * scale);

            resIcon.setPosition(
                    roundIcon.getX() + (roundIcon.getWidth() - resIcon.getWidth()) / 2f,
                    roundIcon.getY() + (roundIcon.getHeight() - resIcon.getHeight()) / 2f);
            uiRoot.addActor(resIcon);
        } else {
            Gdx.app.log("WARN", "Icône manquante : " + resIconPath);
        }

        // clic sur le rond = on plante cette option si disponible
        if (unlocked) {
            roundIcon.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    Gdx.app.log("CropClick", "Clicked on: " + template.getName());
                    plantCrop(supplier, uiStage);
                }
            });
        }
    }

    private void refreshPlantedUi() {
        if (plantedStateValueLabel == null) {
            return;
        }
        String stateText = computePlantedStateText();
        plantedStateValueLabel.setText(stateText);
        plantedStateValueLabel.pack();
        centerLabelHorizontally(plantedStateValueLabel, plantedStateLabelY);
        updateHarvestButtonAppearance(canHarvest());
    }

    private String computePlantedStateText() {
        if (canHarvest()) {
            return "Prêt à être récolté";
        }
        if (isThirsty()) {
            return "A besoin d’eau";
        }
        return "En croissance";
    }

    private void updateHarvestButtonAppearance(boolean ready) {
        if (harvestButtonImage == null || harvestReadyTexture == null || harvestDisabledTexture == null) {
            return;
        }
        Texture texture = ready ? harvestReadyTexture : harvestDisabledTexture;
        harvestButtonImage.setDrawable(new TextureRegionDrawable(new TextureRegion(texture)));
        harvestButtonImage.setTouchable(ready ? Touchable.enabled : Touchable.disabled);
        harvestReadyState = ready;
    }

    private void plantCrop(Supplier<Plant> supplier, Stage uiStage) {
        if (gameState == null) {
            Gdx.app.error("Field", "GameState manquant pour planter.");
            return;
        }

        Plant plant = supplier.get();

        if (!canPlant(plant)) {
            Gdx.app.log("Field", "Conditions non réunies pour planter " + plant.getName());
            return;
        }

        Barn barn = gameState.getBarn();
        if (barn != null) {
            int seedCost = plant.getPlantingSeedCost();
            int moneyCost = plant.getPlantingMoneyCost();
            ResourceType seedType = plant.getSeedType();

            if (barn.getQuantity(seedType) < seedCost) {
                MessageOverlay.show(uiStage, "Pas assez de graines", false, boldFont);
                return;
            }
            if (barn.getQuantity(ResourceType.MONEY) < moneyCost) {
                MessageOverlay.show(uiStage, "Pas assez de pièces", false, boldFont);
                return;
            }

            barn.remove(seedType, seedCost);
            barn.remove(ResourceType.MONEY, moneyCost);
        }

        gameState.plantOnField(col, row, plant);
        Gdx.app.log("Field", "Plantation de " + plant.getName() + " démarrée.");

        uiStage.clear();
        Field.this.renderUI(uiStage);
    }

    // Content DRY Field
    private void buildDryUI(Stage uiStage) {
        // Texte d’information
        Label info = new Label(
                "Ce champ est sec, arroses-le\npour pouvoir planter",
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        info.setAlignment(Align.center);
        info.pack();
        info.setPosition(
                (background.getWidth() - info.getWidth()) / 2f,
                background.getHeight() / 2f + 55);
        uiRoot.addActor(info);

        // --- Bouton "Arroser" (fond bleu depuis Figma/button/arroser.png) ---
        Texture arroserTex = new Texture(Gdx.files.internal("Figma/button/arroser.png"));
        Image arroserBg = new Image(arroserTex);

        float btnScale = 0.6f;
        arroserBg.setSize(arroserBg.getWidth() * btnScale, arroserBg.getHeight() * btnScale);

        float btnX = (background.getWidth() - arroserBg.getWidth()) / 2f;
        float btnY = background.getHeight() / 2f - 75f;
        arroserBg.setPosition(btnX, btnY);
        uiRoot.addActor(arroserBg);

        // Label "Arroser"
        Label arroserLabel = new Label(
                "Arroser",
                new Label.LabelStyle(boldFont, Color.valueOf("30475A")));
        arroserLabel.pack();
        arroserLabel.setPosition(
                btnX + 50,
                btnY + (arroserBg.getHeight() - arroserLabel.getHeight()) / 2f);
        arroserLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(arroserLabel);

        // Icône eau + coût (ex: 100)
        Image waterIconLocal = createSmallIcon(waterTex);
        waterIconLocal.setPosition(
                arroserLabel.getX() + arroserLabel.getWidth() + 20,
                btnY + (arroserBg.getHeight() - waterIconLocal.getHeight()) / 2f);
        waterIconLocal.setTouchable(Touchable.disabled);
        uiRoot.addActor(waterIconLocal);

        int waterCost = MAX_WATER - waterLevel;
        Label waterCostLabel = new Label(
                String.valueOf(waterCost),
                new Label.LabelStyle(smallFont, Color.valueOf("30475A")));
        waterCostLabel.pack();
        waterCostLabel.setPosition(
                waterIconLocal.getX() + waterIconLocal.getWidth() + 10,
                btnY + (arroserBg.getHeight() - waterCostLabel.getHeight()) / 2f);
        waterCostLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(waterCostLabel);
        waterButtonCostLabel = waterCostLabel;

        // Clic sur le bouton "Arroser"
        arroserBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (gameState != null) {
                    Barn barn = gameState.getBarn();
                    int cost = MAX_WATER - waterLevel;
                    if (barn != null && barn.getQuantity(ResourceType.WATER) < cost) {
                        MessageOverlay.show(uiStage, "Pas assez d'eau dans la grange", false, boldFont);
                        return;
                    }
                    gameState.waterField(col, row);
                    Gdx.app.log("Field", "Arroser cliqué -> field[" + col + "][" + row + "]");
                } else {
                    Gdx.app.log("Field", "⚠️ gameState non défini !");
                }

                uiStage.clear();
                Field.this.renderUI(uiStage);
            }
        });
    }

    // Content PLANTED Field
    private void buildPlantedUI(Stage uiStage) {
        float centerX = background.getWidth() / 2f;

        // --- Bloc "État" ---
        Label etatTitle = new Label(
                "État :",
                new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        etatTitle.setAlignment(Align.center);
        centerLabelHorizontally(etatTitle, background.getHeight() / 2f + 80);
        uiRoot.addActor(etatTitle);

        String etatText;
        if (canHarvest()) {
            etatText = "Prêt à être récolté";
        } else if (isThirsty()) {
            etatText = "A besoin d’eau";
        } else {
            etatText = "En croissance";
        }

        Label etatValue = new Label(
                etatText,
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        etatValue.setAlignment(Align.center);
        float stateValueY = etatTitle.getY() - 30;
        centerLabelHorizontally(etatValue, stateValueY);
        uiRoot.addActor(etatValue);
        plantedStateValueLabel = etatValue;
        plantedStateLabelY = stateValueY;

        // --- Bloc "Consommation en eau" ---
        Label consTitle = new Label(
                "Consommation en eau :",
                new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        consTitle.setAlignment(Align.center);
        centerLabelHorizontally(consTitle, etatValue.getY() - 50);
        uiRoot.addActor(consTitle);

        float consRowY = consTitle.getY() - 35;

        int waterPerHour = (currentPlant != null)
                ? currentPlant.getWaterConsumptionPerHour()
                : 0;

        Image waterIconLocal = createSmallIcon(waterTex);
        waterIconLocal.setPosition(centerX - 45, consRowY + 12);
        uiRoot.addActor(waterIconLocal);

        Label consValue = new Label(
                waterPerHour + "/h",
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        consValue.setPosition(
                waterIconLocal.getX() + waterIconLocal.getWidth() + 7,
                consRowY + 8);
        uiRoot.addActor(consValue);

        // -------------------------------------------------------------------------
        // --- BOUTONS RÉCOLTER + CANCEL SUR LA MÊME LIGNE ---
        // -------------------------------------------------------------------------
        boolean canHarvestNow = canHarvest();

        if (harvestReadyTexture == null) {
            harvestReadyTexture = new Texture(Gdx.files.internal("Figma/button/recolter.png"));
        }
        if (harvestDisabledTexture == null) {
            harvestDisabledTexture = new Texture(Gdx.files.internal("Figma/button/cantrecolter.png"));
        }

        Image recolterBg = new Image(canHarvestNow ? harvestReadyTexture : harvestDisabledTexture);

        Texture cancelTex = new Texture(Gdx.files.internal("Figma/button/cancel.png"));
        Image cancelBg = new Image(cancelTex);

        float buttonScale = 0.57f;
        recolterBg.setSize(recolterBg.getWidth() * buttonScale, recolterBg.getHeight() * buttonScale);
        cancelBg.setSize(cancelBg.getWidth() * buttonScale, cancelBg.getHeight() * buttonScale);

        float btnY = consRowY - 85;
        float spacing = 20f;
        float totalWidth = recolterBg.getWidth() + spacing + cancelBg.getWidth();
        float startX = centerX - totalWidth / 2f;

        recolterBg.setPosition(startX, btnY);
        cancelBg.setPosition(startX + recolterBg.getWidth() + spacing, btnY);

        uiRoot.addActor(recolterBg);
        uiRoot.addActor(cancelBg);
        harvestButtonImage = recolterBg;

        recolterBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!canHarvest()) {
                    return;
                }
                if (gameState != null) {
                    Barn barn = gameState.getBarn();
                    if (barn != null && currentPlant != null) {
                        ResourceStack harvestPreview = new ResourceStack(
                                currentPlant.getProduceType(),
                                currentPlant.getYieldAmount());
                        if (!barn.canStore(harvestPreview)) {
                            MessageOverlay.show(uiStage, "Pas assez de place dans la grange", false, boldFont);
                            return;
                        }
                    }
                    gameState.harvestField(col, row);
                }
                uiStage.clear();
                Field.this.renderUI(uiStage);
            }
        });
        updateHarvestButtonAppearance(canHarvestNow);

        // Action Cancel
        cancelBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                currentPlant = null;
                cultivationState = CultivationState.EMPTY;
                growthProgress = 0.0f;

                uiStage.clear();
                Field.this.renderUI(uiStage);
            }
        });

        // -------------------------------------------------------------------------
        // --- BOUTON ARROSER ---
        // -------------------------------------------------------------------------
        Texture arroserTex = new Texture(Gdx.files.internal("Figma/button/arroser.png"));
        Image arroserBg = new Image(arroserTex);

        float btnScale = 0.6f;
        arroserBg.setSize(arroserBg.getWidth() * btnScale, arroserBg.getHeight() * btnScale);

        float btnY2 = btnY - 80;
        float btnX2 = centerX - arroserBg.getWidth() / 2f;
        arroserBg.setPosition(btnX2, btnY2);
        uiRoot.addActor(arroserBg);

        Label arroserLabel = new Label(
                "Arroser",
                new Label.LabelStyle(boldFont, Color.valueOf("30475A")));
        arroserLabel.pack();
        arroserLabel.setPosition(
                btnX2 + 65,
                btnY2 + (arroserBg.getHeight() - arroserLabel.getHeight()) / 2f);
        arroserLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(arroserLabel);

        int refillCost = MAX_WATER - waterLevel;

        Image waterIconBtn = createSmallIcon(waterTex);
        waterIconBtn.setPosition(
                arroserLabel.getX() + arroserLabel.getWidth() + 20,
                btnY2 + (arroserBg.getHeight() - waterIconBtn.getHeight()) / 2f);
        waterIconBtn.setTouchable(Touchable.disabled);
        uiRoot.addActor(waterIconBtn);

        Label waterCostLabel = new Label(
                String.valueOf(refillCost),
                new Label.LabelStyle(mediumFont, Color.valueOf("30475A")));
        waterCostLabel.pack();
        waterCostLabel.setPosition(
                waterIconBtn.getX() + waterIconBtn.getWidth() + 10,
                btnY2 + (arroserBg.getHeight() - waterCostLabel.getHeight()) / 2f);
        waterCostLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(waterCostLabel);
        waterButtonCostLabel = waterCostLabel;

        arroserBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (gameState != null) {
                    Barn barn = gameState.getBarn();
                    int cost = MAX_WATER - waterLevel;
                    if (barn != null && barn.getQuantity(ResourceType.WATER) < cost) {
                        MessageOverlay.show(uiStage, "Pas assez d'eau dans la grange", false, boldFont);
                        return;
                    }
                    gameState.waterField(col, row);
                }
                uiStage.clear();
                Field.this.renderUI(uiStage);
            }
        });
    }

}
