package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import java.util.*;

import com.badlogic.gdx.scenes.scene2d.Group;

public class Field extends ABuilding {

    public enum FieldState {
        DRY,
        WET,
        FALLOW
    }

    private Plant currentPlant;
    private float waterTimer;
    private double growthProgress;
    private int waterLevel;
    private boolean isPlanted;
    private FieldState state;

    private static final int MAX_WATER = 100;
    private static final float DRY_TIME = 5.0f;

    public Field(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel) {
        super("Field", tileX, tileY, tileWidth, tileHeight, maxLevel, 100);
        this.currentPlant = null;
        this.waterTimer = 0f;
        this.growthProgress = 0.0;
        this.waterLevel = 0;
        this.isPlanted = false;
        this.state = FieldState.DRY;
    }

    // --------- Gestion plantation ---------

    public boolean canPlant(Plant plant) {
        return plant != null
                && !isPlanted
                && state == FieldState.WET
                && waterLevel > 0;
    }

    public void plant(Plant plant) {
        if (!canPlant(plant)) {
            return;
        }
        this.currentPlant = plant;
        this.isPlanted = true;
        this.waterTimer = 0f;
        this.growthProgress = 0.0;
    }

    // --------- Arrosage ---------

    public int water() {
        if (state == FieldState.FALLOW) {
            return 0;
        }

        int waterNeeded = MAX_WATER - waterLevel;
        if (waterNeeded <= 0) {
            return 0;
        }

        waterLevel = MAX_WATER;
        state = FieldState.WET;
        waterTimer = 0f;

        return waterNeeded;
    }

    // --------- Croissance ---------

    public void updateGrowth(double deltaTime) {
        if (state == FieldState.WET) {
            waterTimer += (float) deltaTime;
            if (waterTimer >= DRY_TIME) {
                waterTimer = 0f;
                waterLevel = 0;
                state = FieldState.DRY;
            }
        }
        if (!isPlanted || currentPlant == null) {
            return;
        }
        if (state == FieldState.WET && waterLevel > 0) {
            currentPlant.update(deltaTime);
            growthProgress = currentPlant.getGrowthProgressRatio();
        }
    }

    public boolean canHarvest() {
        return isPlanted && currentPlant != null && currentPlant.isMature();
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
        isPlanted = false;
        growthProgress = 0.0;

        return harvestStack;
    }

    // --------- Getters utiles ---------

    public boolean isPlanted() {
        return isPlanted;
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

    public FieldState getState() {
        return state;
    }

    public int getWaterLevel() {
        return waterLevel;
    }

    // Attributs de classe (Field)
    private Group uiRoot;
    private Image background, upgradeBg;
    private Label uiTitle, humidityLabel, levelLabel, waterLabel, upgradeLabel, priceLabel;
    private BitmapFont bigFont, mediumBigFont, mediumFont, smallFont;

    private List<PlantingOption> plantingOptions;

    // pour les icônes
    private Texture waterTex, wheatTex, seedTex, coinTex, cropBgTex;
    private static final float SMALL_ICON_HEIGHT = 24f;
    private Image waterIcon;

    // Méthode principale
    @Override
    public void renderUI(Stage uiStage) {
        initFonts();
        createLayout();
        addTitles();
        addWaterStatus();
        addCropRows();
        addUpgradeButton();

        uiStage.addActor(uiRoot);
    }

    // ---------- SOUS-FONCTIONS ----------

    // 1. Polices
    private void initFonts() {
        FreeTypeFontGenerator lightGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Light.ttf"));
        FreeTypeFontGenerator regularGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Regular.ttf"));
        FreeTypeFontGenerator boldGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));
        FreeTypeFontGenerator extraBold = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-ExtraBold.ttf"));
        FreeTypeFontGenerator blackGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Black.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter bigParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        bigParam.size = 34;
        bigFont = blackGen.generateFont(bigParam);

        FreeTypeFontGenerator.FreeTypeFontParameter mediumBigParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        mediumBigParam.size = 32;
        mediumBigFont = extraBold.generateFont(mediumBigParam);

        FreeTypeFontGenerator.FreeTypeFontParameter mediumParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        mediumParam.size = 26;
        mediumFont = boldGen.generateFont(mediumParam);

        FreeTypeFontGenerator.FreeTypeFontParameter smallParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = 20;
        smallFont = regularGen.generateFont(smallParam);

        lightGen.dispose();
        regularGen.dispose();
        boldGen.dispose();
        extraBold.dispose();
        blackGen.dispose();
    }

    // 2. Background
    private void createLayout() {
        uiRoot = new Group();

        background = new Image(new Texture(Gdx.files.internal("Figma/UI-Field.png")));
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);

        float panelX = (Gdx.graphics.getWidth() - background.getWidth()) / 2f;
        float panelY = (Gdx.graphics.getHeight() - background.getHeight()) / 2f;
        uiRoot.setPosition(panelX, panelY);

        // textures communes
        waterTex = new Texture(Gdx.files.internal("Figma/water.png"));
        wheatTex = new Texture(Gdx.files.internal("Figma/wheat_icon.png"));
        seedTex = new Texture(Gdx.files.internal("Figma/seed.png"));
        coinTex = new Texture(Gdx.files.internal("Figma/coin.png"));
        cropBgTex = new Texture(Gdx.files.internal("Figma/field_row.png")); // fond jaune d’une ligne

        // Différentes graines
        plantingOptions = new ArrayList<>();
        plantingOptions.add(new PlantingOption(ResourceType.WHEAT_SEED, ResourceType.WHEAT, 40, 1, 10, true));
        plantingOptions.add(new PlantingOption(ResourceType.CORN_SEED, ResourceType.CORN, 60, 1, 15, true));

    }

    // 3. Titres (Field / Humide / Level 1)
    private void addTitles() {
        uiTitle = new Label("Field", new Label.LabelStyle(bigFont, Color.valueOf("5A4630")));
        uiTitle.setPosition(227, background.getHeight() - 50);
        uiRoot.addActor(uiTitle);

        humidityLabel = new Label("Humide", new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        humidityLabel.setPosition(207, background.getHeight() - 120);
        uiRoot.addActor(humidityLabel);

        levelLabel = new Label("Level " + level, // niveau du champ
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        levelLabel.setPosition(225, background.getHeight() - 160);
        uiRoot.addActor(levelLabel);
    }

    // 4. Statut d’eau (icône + 60/100)
    private void addWaterStatus() {
        waterIcon = createSmallIcon(waterTex);

        float centerX = background.getWidth() / 2f;
        float waterY = background.getHeight() - 230;

        waterIcon.setPosition(centerX - 40, waterY);
        uiRoot.addActor(waterIcon);

        // ici tu peux remplacer 60 et 100 par field.getCurrentWater(),
        // field.getMaxWater()
        String waterText = "60/100";
        waterLabel = new Label(waterText, new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        waterLabel.setPosition(centerX - 5, waterY + 5);
        uiRoot.addActor(waterLabel);
    }

    // 5. Lignes de cultures
    private void addCropRows() {
        float firstRowY = background.getHeight() / 2f - 40;
        float rowSpacing = 80f;

        for (int i = 0; i < plantingOptions.size(); i++) {
            PlantingOption option = plantingOptions.get(i);
            addCropRow(option, firstRowY - i * rowSpacing);
        }
    }

    // Taille des icones
    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
    }

    // crée une ligne de culture (nom + coûts + icône rond à droite)
    private void addCropRow(PlantingOption option, float y) {

        // fond jaune arrondi
        Image rowBg = new Image(cropBgTex);
        float rowScale = 0.5f;
        rowBg.setSize(cropBgTex.getWidth() * rowScale, cropBgTex.getHeight() * rowScale);
        rowBg.setPosition(40, y);
        uiRoot.addActor(rowBg);

        // nom de la culture (ex: "BLÉ", "CAROTTES")
        Label nameLabel = new Label(option.getDisplayName(),
                new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        nameLabel.setPosition(rowBg.getX() + 20, rowBg.getY() + rowBg.getHeight() - 35);
        uiRoot.addActor(nameLabel);

        float iconY = rowBg.getY() + 15;
        float x = rowBg.getX() + 20;

        // eau
        Image water = createSmallIcon(waterTex);
        water.setPosition(x, iconY);
        uiRoot.addActor(water);

        Label waterCostLabel = new Label(String.valueOf(option.getWaterCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        waterCostLabel.setPosition(water.getX() + water.getWidth() + 5, iconY + 4);
        uiRoot.addActor(waterCostLabel);

        // graines
        Image seed = createSmallIcon(seedTex);
        seed.setPosition(waterCostLabel.getX() + 40, iconY);
        uiRoot.addActor(seed);

        Label seedLabel = new Label(String.valueOf(option.getSeedCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        seedLabel.setPosition(seed.getX() + seed.getWidth() + 5, iconY + 4);
        uiRoot.addActor(seedLabel);

        // pièces
        Image coin = createSmallIcon(coinTex);
        coin.setPosition(seedLabel.getX() + 40, iconY);
        uiRoot.addActor(coin);

        Label moneyLabel = new Label(String.valueOf(option.getMoneyCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        moneyLabel.setPosition(coin.getX() + coin.getWidth() + 5, iconY + 4);
        uiRoot.addActor(moneyLabel);

        // icône rond à droite (dispo / grisée)
        String iconPath = option.isAvailable() ? "Figma/crop_available.png" : "Figma/crop_locked.png";
        Image roundIcon = new Image(new Texture(Gdx.files.internal(iconPath)));
        float roundScale = 0.5f;
        roundIcon.setSize(roundIcon.getWidth() * roundScale, roundIcon.getHeight() * roundScale);
        roundIcon.setPosition(rowBg.getX() + rowBg.getWidth() - roundIcon.getWidth() - 25,
                rowBg.getY() + (rowBg.getHeight() - roundIcon.getHeight()) / 2f);
        uiRoot.addActor(roundIcon);

        // clic sur le rond = on plante cette option si disponible
        if (option.isAvailable()) {
            roundIcon.addListener(new ClickListener() {
                @Override
                public void clicked(InputEvent event, float x, float y) {
                    plantCrop(option);
                }
            });
        }
    }

    // 6. Bouton d’upgrade (même logique que FarmHouse)
    private void addUpgradeButton() {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.8f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f;
        upgradeBg.setPosition(btnX - 30, btnY);
        uiRoot.addActor(upgradeBg);

        upgradeLabel = new Label("Améliorer", new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        upgradeLabel.setPosition(btnX + 30, btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        Image coinIconLocal = new Image(coinTex);
        float coinScale = 0.35f;
        coinIconLocal.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIconLocal.setPosition(upgradeLabel.getX() + upgradeLabel.getWidth() + 30,
                btnY + (upgradeBg.getHeight() - coinIconLocal.getHeight()) / 2f - 1);
        uiRoot.addActor(coinIconLocal);

        priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        priceLabel.setPosition(coinIconLocal.getX() + coinIconLocal.getWidth() + 10,
                btnY + (upgradeBg.getHeight() - priceLabel.getHeight()) / 2f);
        uiRoot.addActor(priceLabel);

        upgradeBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                upgrade();
                priceLabel.setText(String.valueOf(getUpgradeCost()));
            }
        });
    }

    private void plantCrop(PlantingOption option) {
        System.out.println("Plantation : " + option.getResultType());
        // Exemple :
        // consumeWater(option.getWaterCost());
        // consumeSeeds(option.getSeedType(), option.getSeedCost());
        // startPlantGrowth(option.getResultType());
    }

}
