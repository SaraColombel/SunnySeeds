package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.Align;
import com.valsara.sunnyseeds.logic.GameState;
import com.valsara.sunnyseeds.ui.MessageOverlay;

public class Well extends ABuilding {

    private int currentWater;
    private int maxWater;
    private double refillRate;
    private double refillAccumulator;

    public Well(int tileX, int tileY, int tileWidth, int tileHeight, int maxWater, double refillRate, int maxLevel,
            FarmHouse farmhouse) {
        super("Well", tileX, tileY, tileWidth, tileHeight, maxLevel, 200);
        this.maxWater = maxWater;
        this.refillRate = refillRate;
        this.currentWater = 0;
        this.refillAccumulator = 0.0;
    }

    public int getCurrentWater() {
        return currentWater;
    }

    public int getMaxWater() {
        return maxWater;
    }

    public double getRefillRate() {
        return refillRate;
    }

    public void setMaxWater(int maxWater) {
        this.maxWater = Math.max(0, maxWater);
        if (currentWater > this.maxWater) {
            currentWater = this.maxWater;
        }
    }

    public void setRefillRate(double refillRate) {
        this.refillRate = Math.max(0.0, refillRate);
    }

    public double getFillRatio() {
        if (maxWater <= 0)
            return 0.0;
        return (double) currentWater / (double) maxWater;
    }

    public void setCurrentWater(int amount) {
        currentWater = Math.max(0, Math.min(amount, maxWater));
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    /**
     * Tente de tirer requestedAmount d'eau du puits.
     * Retourne la quantité réellement obtenue.
     */
    public int drawWater(int requestedAmount) {
        if (requestedAmount <= 0 || currentWater <= 0) {
            return 0;
        }

        int amount = Math.min(currentWater, requestedAmount);
        currentWater -= amount;
        return amount;
    }

    /**
     * Ne retire que l'eau stockable dans la grange
     * Retourne la quantité réellement stockée dans la grange.
     */
    public int collectWater(Barn barn, int requestedAmount) {
        if (barn == null || requestedAmount <= 0 || currentWater <= 0) {
            return 0;
        }

        int maxFromWell = Math.min(currentWater, requestedAmount);

        int currentInBarn = barn.getQuantity(ResourceType.WATER);
        int maxCapacity = barn.getMaxCapacity(ResourceType.WATER);
        int freeSpace = maxCapacity - currentInBarn;

        if (freeSpace <= 0) {
            return 0;
        }

        int amountToStore = Math.min(maxFromWell, freeSpace);

        if (amountToStore <= 0) {
            return 0;
        }

        currentWater -= amountToStore;
        barn.store(new ResourceStack(ResourceType.WATER, amountToStore));
        if (gameState != null) {
            gameState.playWellSound();
        }

        return amountToStore;
    }

    /**
     * Recharge le puits en fonction du temps qui passe.
     * refillRate = unités d'eau par seconde.
     */
    public void refill(float delta) {
        if (currentWater >= maxWater || refillRate <= 0 || delta <= 0) {
            return;
        }

        refillAccumulator += refillRate * delta;

        if (refillAccumulator >= 1.0) {
            int units = (int) refillAccumulator;
            refillAccumulator -= units;

            currentWater = Math.min(maxWater, currentWater + units);
        }
    }

    /**
     * À appeler à chaque frame dans la boucle de jeu.
     */
    public void update(float delta) {
        refill(delta);

        // maj des labels si l'UI du puits est ouverte
        if (waterLabel != null) {
            waterLabel.setText(currentWater + "/" + maxWater);
        }
        if (waterStockLabel != null) {
            waterStockLabel.setText(String.valueOf(currentWater));
        }
    }

    // Affiche de l'interface

    // Attributs de classe (Field)
    private Group uiRoot;
    private Image background, upgradeBg;
    private Label uiTitle, levelLabel, waterLabel, upgradeLabel, priceLabel, waterStockLabel;
    private BitmapFont blackFont, boldFont, mediumFont, smallFont;
    private GameState gameState;

    // pour les icônes
    private Texture waterTex, coinTex;
    private static final float SMALL_ICON_HEIGHT = 24f;
    private Image waterIcon;

    // Méthode principale
    @Override
    public void renderUI(Stage uiStage) {
        initFonts();
        createLayout(uiStage);
        addTitles();
        buildWellUI(uiStage);
        addUpgradeButton(uiStage);
        addCloseButton(uiStage);
        addWaterStatus();

        uiStage.addActor(uiRoot);
    }

    // SOUS-FONCTIONS
    // Initialisation des polices d'écritures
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

    // Création du background
    private void createLayout(Stage uiStage) {
        uiRoot = new Group();

        background = new Image(new Texture(Gdx.files.internal("Figma/UI.png")));
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);

        centerUiRoot(uiStage);

        coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        waterTex = new Texture(Gdx.files.internal("Figma/icon/water.png"));
    }

    // Création des titres
    private void addTitles() {
        uiTitle = new Label("Puit", new Label.LabelStyle(blackFont, Color.valueOf("5A4630")));
        uiTitle.setAlignment(Align.center);
        centerLabelHorizontally(uiTitle, background.getHeight() - 55);
        uiRoot.addActor(uiTitle);

        levelLabel = new Label("Level " + level,
                new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        levelLabel.setAlignment(Align.center);
        centerLabelHorizontally(levelLabel, background.getHeight() - 120);
        uiRoot.addActor(levelLabel);
    }

    // 4. Statut d’eau (icône + niv)
    private void addWaterStatus() {
        waterIcon = createSmallIcon(waterTex);

        float centerX = background.getWidth() / 2f;
        float waterY = background.getHeight() - 230;

        waterIcon.setPosition(centerX - 50, waterY + 74);
        uiRoot.addActor(waterIcon);

        String waterText = currentWater + "/" + maxWater;
        waterLabel = new Label(waterText, new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        waterLabel.setPosition(centerX - 20, waterY + 70);
        uiRoot.addActor(waterLabel);
    }

    // Taille des icones
    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
    }

    private void buildWellUI(Stage uiStage) {
        // Texte d’information
        Label info = new Label(
                "Stockez de l'eau dans la grange\nafin d'arroser vos champs\nquand vous en avez besoin.",
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        info.setAlignment(Align.center);
        info.pack();
        info.setPosition(
                (background.getWidth() - info.getWidth()) / 2f,
                background.getHeight() / 2f + 55);
        uiRoot.addActor(info);

        // --- Bouton "Stocker" (fond bleu depuis Figma/button/arroser.png) ---
        Texture stockerTex = new Texture(Gdx.files.internal("Figma/button/arroser.png"));
        Image stockerBg = new Image(stockerTex);

        float btnScale = 0.6f;
        stockerBg.setSize(stockerBg.getWidth() * btnScale, stockerBg.getHeight() * btnScale);

        float btnX = (background.getWidth() - stockerBg.getWidth()) / 2f;
        float btnY = background.getHeight() / 2f - 75f;
        stockerBg.setPosition(btnX, btnY);
        uiRoot.addActor(stockerBg);

        // Label "Stocker"
        Label stockerLabel = new Label(
                "Stocker",
                new Label.LabelStyle(boldFont, Color.valueOf("30475A")));
        stockerLabel.pack();
        stockerLabel.setPosition(
                btnX + 50,
                btnY + (stockerBg.getHeight() - stockerLabel.getHeight()) / 2f);
        stockerLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(stockerLabel);

        // Icône eau + coût
        Image waterIconLocal = createSmallIcon(waterTex);
        waterIconLocal.setPosition(
                stockerLabel.getX() + stockerLabel.getWidth() + 20,
                btnY + (stockerBg.getHeight() - waterIconLocal.getHeight()) / 2f);
        waterIconLocal.setTouchable(Touchable.disabled);
        uiRoot.addActor(waterIconLocal);

        waterStockLabel = new Label(
                currentWater + "",
                new Label.LabelStyle(smallFont, Color.valueOf("30475A")));
        waterStockLabel.pack();
        waterStockLabel.setPosition(
                waterIconLocal.getX() + waterIconLocal.getWidth() + 10,
                btnY + (stockerBg.getHeight() - waterStockLabel.getHeight()) / 2f);
        waterStockLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(waterStockLabel);

        Runnable collectAction = () -> {
            if (gameState == null || gameState.getBarn() == null) {
                MessageOverlay.show(uiStage, "Impossible de stocker (contexte manquant)", false, boldFont);
                return;
            }
            if (currentWater <= 0) {
                MessageOverlay.show(uiStage, "Puits vide", false, boldFont);
                return;
            }

            int stored = Well.this.collectWater(gameState.getBarn(), currentWater);

            if (stored > 0) {
                MessageOverlay.show(uiStage, "Stocké " + stored + " eau", true, boldFont);
            } else {
                MessageOverlay.show(uiStage, "Grange pleine, impossible de stocker", false, boldFont);
            }

            uiStage.clear();
            Well.this.renderUI(uiStage);
        };
        stockerBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                collectAction.run();
            }
        });
    }

    // Bouton d'upgrade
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

        Runnable upgradeAction = () -> {
            int requiredLevel = 2;
            int farmLevel = gameState != null ? gameState.getFarmLevel() : level;
            if (farmLevel < requiredLevel) {
                MessageOverlay.show(uiStage, "Maison niveau 2 requis", false, boldFont);
                return;
            }
            int cost = getUpgradeCost();
            int money = gameState != null && gameState.getBarn() != null
                    ? gameState.getBarn().getQuantity(ResourceType.MONEY)
                    : 0;
            if (money < cost) {
                MessageOverlay.show(uiStage, "Pas assez de pièces", false, boldFont);
                return;
            }

            if (gameState != null && gameState.getBarn() != null) {
                gameState.getBarn().remove(ResourceType.MONEY, cost);
            }
            if (upgrade()) {
                if (gameState != null) {
                    gameState.onWellUpgraded();
                    gameState.playUpgradeSound();
                }
                MessageOverlay.show(uiStage, "Puits amélioré", true, boldFont);
                priceLabel.setText(String.valueOf(getUpgradeCost()));
            }
        };

        ClickListener upgradeListener = new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                upgradeAction.run();
            }
        };
        upgradeBg.addListener(upgradeListener);
        upgradeLabel.setTouchable(Touchable.enabled);
        upgradeLabel.addListener(upgradeListener);
        coinIconLocal.setTouchable(Touchable.enabled);
        coinIconLocal.addListener(upgradeListener);
        priceLabel.setTouchable(Touchable.enabled);
        priceLabel.addListener(upgradeListener);
    }

    private void addCloseButton(Stage uiStage) {
        Label closeLabel = new Label("X", new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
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

}
