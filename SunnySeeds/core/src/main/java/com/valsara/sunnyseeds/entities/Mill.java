package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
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

public class Mill extends ABuilding {
    private int wheatCostPerFlour = 5;
    private int flourProduced = 1;
    private int millingDurationHours = 4;
    private final FarmHouse farmHouse;

    public Mill(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel, FarmHouse farmhouse) {
        super("Mill", tileX, tileY, tileWidth, tileHeight, maxLevel, 200);
        this.farmHouse = farmhouse;
    }

    public int getLevel() {
        return level;
    }

    public int getUpgradeCost() {
        return 200 * level;
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    // Attributs UI
    private Group uiRoot;
    private Image background, upgradeBg;
    private Label uiTitle, statusLabel, levelLabel;
    private Label grindLabel, grindCostLabel;
    private Label flourQtyLabel, flourTimeLabel, flourTimeRemainingLabel, timeRemaining;
    private Image collectButtonBg;
    private Label collectButtonLabel;
    private BitmapFont blackFont, extraBoldFont, boldFont, mediumFont, smallFont;
    private Texture coinTex, wheatTex, flourTex, clockTex;
    private static final float SMALL_ICON_HEIGHT = 24f;
    private static final float SECONDS_PER_GAME_HOUR = 60f;
    private GameState gameState;
    private float timeRemainingHours = 0f;
    private boolean millingInProgress = false;
    private int flourBatchPending = 0;
    private boolean millingCompleted = false;

    @Override
    public void renderUI(Stage uiStage) {
        initFonts();
        if (farmHouse != null && farmHouse.getLevel() < 2) {
            MessageOverlay.show(uiStage, "Débloquez la maison niveau 2.", false, boldFont);
            return;
        }
        createLayout(uiStage);
        addTitles();
        if (millingInProgress || millingCompleted) {
            buildMillUsedUI();
        } else {
            buildMillRestUI(uiStage);
        }
        addUpgradeButton();

        uiStage.addActor(uiRoot);
    }

    // ---------- FONTS ----------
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

    // ---------- LAYOUT GÉNÉRAL ----------
    private void createLayout(Stage uiStage) {
        uiRoot = new Group();

        background = new Image(new Texture(Gdx.files.internal("Figma/UI.png")));
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);

        centerUiRoot(uiStage);

        coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        wheatTex = new Texture(Gdx.files.internal("Figma/icon/wheat_icon.png"));
        flourTex = new Texture(Gdx.files.internal("Figma/icon/flour.png"));
        clockTex = new Texture(Gdx.files.internal("Figma/icon/horloge.png"));
    }

    private void addTitles() {
        // Titre principal : "Moulin"
        uiTitle = new Label("Moulin", new Label.LabelStyle(blackFont, Color.valueOf("5A4630")));
        uiTitle.setAlignment(Align.center);
        centerLabelHorizontally(uiTitle, background.getHeight() - 55);
        uiRoot.addActor(uiTitle);

        // Sous-titre : état courant
        String statusText = millingCompleted ? "Terminé" : (millingInProgress ? "En cours" : "Au repos");
        statusLabel = new Label(statusText, new Label.LabelStyle(extraBoldFont, Color.valueOf("5A4630")));
        statusLabel.setAlignment(Align.center);
        centerLabelHorizontally(statusLabel, background.getHeight() - 115);
        uiRoot.addActor(statusLabel);

        // Level
        levelLabel = new Label("Level " + level,
                new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        levelLabel.setAlignment(Align.center);
        centerLabelHorizontally(levelLabel, background.getHeight() - 160);
        uiRoot.addActor(levelLabel);
    }

    private void buildMillRestUI(Stage uiStage) {
        // Carte centrale "Farine"
        Texture cardTex = new Texture(Gdx.files.internal("Figma/tradeCard.png"));
        Image cardBg = new Image(cardTex);
        float cardScale = 0.55f;
        cardBg.setSize(cardBg.getWidth() * cardScale, cardBg.getHeight() * cardScale);

        float cardX = (background.getWidth() - cardBg.getWidth()) / 2f;
        float cardY = background.getHeight() / 2f - 100f;
        cardBg.setPosition(cardX, cardY);
        uiRoot.addActor(cardBg);

        Label flourTitle = new Label(
                "Farine",
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        flourTitle.pack();
        flourTitle.setPosition(
                cardX + (cardBg.getWidth() - flourTitle.getWidth()) / 2f,
                cardY + cardBg.getHeight() - flourTitle.getHeight() - 30f);
        uiRoot.addActor(flourTitle);

        Image flourIcon = new Image(flourTex);
        float flourScale = 0.13f;
        flourIcon.setSize(flourIcon.getWidth() * flourScale, flourIcon.getHeight() * flourScale);
        flourIcon.setPosition(
                cardX + (cardBg.getWidth() - flourIcon.getWidth()) / 2f,
                cardY + cardBg.getHeight() / 2f - flourIcon.getHeight() / 2f + 5f);
        uiRoot.addActor(flourIcon);

        flourQtyLabel = new Label(
                "x" + flourProduced,
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        flourQtyLabel.pack();

        Image clockIcon = createSmallIcon(clockTex);

        flourTimeLabel = new Label(
                millingDurationHours + "h",
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        flourTimeLabel.pack();

        float totalWidth = flourQtyLabel.getWidth() + 30f + flourTimeLabel.getWidth();
        float baseY = cardY + 25f;
        float baseX = cardX + (cardBg.getWidth() - totalWidth) / 2f + 10f;

        flourQtyLabel.setPosition(baseX - 40f, baseY);
        clockIcon.setPosition(baseX + flourQtyLabel.getWidth() + 5f, baseY + 5f);
        flourTimeLabel.setPosition(baseX + flourQtyLabel.getWidth() + 35f, baseY);

        uiRoot.addActor(flourQtyLabel);
        uiRoot.addActor(flourTimeLabel);
        uiRoot.addActor(clockIcon);

        // ---------- Bouton "Moudre" ----------
        Texture grindTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png")); // même style que les autres
        Image grindBg = new Image(grindTex);
        float btnScale = 0.5f;
        grindBg.setSize(grindBg.getWidth() * btnScale, grindBg.getHeight() * btnScale);

        float btnX = (background.getWidth() - grindBg.getWidth()) / 2f;
        float btnY = cardY - 90f;
        grindBg.setPosition(btnX, btnY);
        uiRoot.addActor(grindBg);

        grindLabel = new Label("Moudre", new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        grindLabel.pack();
        grindLabel.setPosition(
                btnX + 40,
                btnY + (grindBg.getHeight() - grindLabel.getHeight()) / 2f);
        grindLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(grindLabel);

        Image wheatIcon = createSmallIcon(wheatTex);
        wheatIcon.setPosition(
                grindLabel.getX() + grindLabel.getWidth() + 25,
                btnY + (grindBg.getHeight() - wheatIcon.getHeight()) / 2f);
        wheatIcon.setTouchable(Touchable.disabled);
        uiRoot.addActor(wheatIcon);

        grindCostLabel = new Label(
                "x" + wheatCostPerFlour,
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        grindCostLabel.pack();
        grindCostLabel.setPosition(
                wheatIcon.getX() + wheatIcon.getWidth() + 8,
                btnY + (grindBg.getHeight() - grindCostLabel.getHeight()) / 2f);
        grindCostLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(grindCostLabel);

        attachClick(grindBg, uiStage, () -> handleGrindClick(uiStage));
        attachClick(grindLabel, uiStage, () -> handleGrindClick(uiStage));
        attachClick(wheatIcon, uiStage, () -> handleGrindClick(uiStage));
    }

    private void buildMillUsedUI() {
        Texture flourTex = new Texture(Gdx.files.internal("Figma/icon/indicateurFarine.png"));
        Image flourIndicator = new Image(flourTex);
        float indicatorScale = 0.5f;
        flourIndicator.setSize(flourIndicator.getWidth() * indicatorScale, flourIndicator.getHeight() * indicatorScale);
        float indicatorX = (background.getWidth() - flourIndicator.getWidth()) / 2f;
        float indicatorY = background.getHeight() / 2f - flourIndicator.getHeight() / 2f + 100f;
        flourIndicator.setPosition(indicatorX, indicatorY);
        uiRoot.addActor(flourIndicator);

        Texture collectTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        Image collectBg = new Image(collectTex);
        float collectScale = 0.5f;
        collectBg.setSize(collectBg.getWidth() * collectScale, collectBg.getHeight() * collectScale);

        if (!millingCompleted) {
            flourTimeRemainingLabel = new Label(
                    "Temps restant :",
                    new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
            flourTimeRemainingLabel.pack();
            flourTimeRemainingLabel.setPosition(
                    indicatorX + flourIndicator.getWidth() / 2f - flourTimeRemainingLabel.getWidth() / 2f,
                    indicatorY - 70f);
            uiRoot.addActor(flourTimeRemainingLabel);

            timeRemaining = new Label(
                    formatDuration(timeRemainingHours > 0 ? timeRemainingHours : millingDurationHours),
                    new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
            timeRemaining.pack();
            timeRemaining.setPosition(
                    indicatorX + flourIndicator.getWidth() / 2f - timeRemaining.getWidth() / 2f,
                    flourTimeRemainingLabel.getY() - timeRemaining.getHeight() - 8f);
            uiRoot.addActor(timeRemaining);
        }

        float btnX = indicatorX + (flourIndicator.getWidth() - collectBg.getWidth()) / 2f;
        float btnY;
        if (millingCompleted) {
            btnY = indicatorY - collectBg.getHeight() - 40f;
        } else {
            btnY = timeRemaining.getY() - collectBg.getHeight() - 20f;
        }
        collectBg.setPosition(btnX, btnY);
        uiRoot.addActor(collectBg);
        collectButtonBg = collectBg;

        Label collectLabel = new Label(
                millingCompleted ? "Récupérer" : "En cours...",
                new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        collectLabel.pack();
        collectLabel.setPosition(
                btnX + (collectBg.getWidth() - collectLabel.getWidth()) / 2f,
                btnY + (collectBg.getHeight() - collectLabel.getHeight()) / 2f);
        collectLabel.setTouchable(Touchable.disabled);
        uiRoot.addActor(collectLabel);
        collectButtonLabel = collectLabel;

        if (millingCompleted) {
            attachClick(collectBg, uiRoot.getStage(), () -> handleCollect(uiRoot.getStage()));
            attachClick(collectLabel, uiRoot.getStage(), () -> handleCollect(uiRoot.getStage()));
        } else {
            collectBg.setTouchable(Touchable.disabled);
        }
    }

    public void setMillingTimeRemaining(float hoursLeft) {
        timeRemainingHours = Math.max(0f, hoursLeft);
        if (timeRemaining != null) {
            timeRemaining.setText(formatDuration(timeRemainingHours));
        }
    }

    public boolean hasCollectibleFlour() {
        return millingCompleted && flourBatchPending > 0;
    }

    public void update(float delta) {
        if (!millingInProgress) {
            return;
        }

        float hoursConsumed = delta / SECONDS_PER_GAME_HOUR;
        timeRemainingHours = Math.max(0f, timeRemainingHours - hoursConsumed);

        if (timeRemaining != null) {
            timeRemaining.setText(formatDuration(timeRemainingHours));
        }

        if (timeRemainingHours <= 0f) {
            millingInProgress = false;
            millingCompleted = true;
            timeRemainingHours = 0f;
            if (timeRemaining != null) {
                timeRemaining.setText(formatDuration(timeRemainingHours));
            }
            updateCollectUiAfterCompletion();
        }
    }

    private void startMilling(Barn barn, Stage uiStage) {
        millingInProgress = true;
        millingCompleted = false;
        flourBatchPending = flourProduced;
        barn.remove(ResourceType.WHEAT, wheatCostPerFlour);
        setMillingTimeRemaining(millingDurationHours);
        MessageOverlay.show(uiStage,
                "Mouture lancée : -" + wheatCostPerFlour + " blé",
                true,
                boldFont);
        Gdx.app.log("Mill", "Mouture démarrée. Blé restant : " + barn.getQuantity(ResourceType.WHEAT));
        uiStage.clear();
        Mill.this.renderUI(uiStage);
    }

    private String formatDuration(float hours) {
        int totalMinutes = (int) Math.ceil(hours * 60);
        int h = totalMinutes / 60;
        int m = totalMinutes % 60;
        if (h > 0 && m > 0) {
            return h + "h" + String.format("%02d", m);
        }
        if (h > 0) {
            return h + "h";
        }
        return m + "min";
    }

    private void handleCollect(Stage uiStage) {
        if (!millingCompleted || flourBatchPending <= 0) {
            return;
        }
        if (gameState == null) {
            MessageOverlay.show(uiStage, "Impossible de récupérer (pas de contexte)", false, boldFont);
            return;
        }
        Barn barn = gameState.getBarn();
        if (barn == null) {
            MessageOverlay.show(uiStage, "Impossible de récupérer (pas de grange)", false, boldFont);
            return;
        }

        ResourceStack flourStack = new ResourceStack(ResourceType.FLOUR, flourBatchPending);
        if (!barn.canStore(flourStack)) {
            MessageOverlay.show(uiStage, "Pas assez de place pour la farine", false, boldFont);
            return;
        }

        barn.store(flourStack);
        millingCompleted = false;
        flourBatchPending = 0;
        MessageOverlay.show(uiStage, "Farine récupérée", true, boldFont);
        uiStage.clear();
        Mill.this.renderUI(uiStage);
    }

    private void handleGrindClick(Stage uiStage) {
        if (farmHouse != null && farmHouse.getLevel() < 2) {
            MessageOverlay.show(uiStage, "Débloquer la maison niveau 2.", false, boldFont);
            return;
        }

        if (gameState == null) {
            Gdx.app.error("Mill", "GameState manquant pour lancer la mouture.");
            MessageOverlay.show(uiStage, "Impossible de lancer la mouture", false, boldFont);
            return;
        }

        Barn barn = gameState.getBarn();
        if (barn == null) {
            Gdx.app.error("Mill", "Barn manquant pour lancer la mouture.");
            MessageOverlay.show(uiStage, "Impossible de lancer la mouture", false, boldFont);
            return;
        }

        int availableWheat = barn.getQuantity(ResourceType.WHEAT);
        if (availableWheat < wheatCostPerFlour) {
            MessageOverlay.show(uiStage, "Pas assez de blé (" + availableWheat + "/" + wheatCostPerFlour + ")",
                    false,
                    boldFont);
            return;
        }

        // On vérifie la capacité future avant de lancer la mouture
        ResourceStack flourStackPreview = new ResourceStack(ResourceType.FLOUR, flourProduced);
        if (!barn.canStore(flourStackPreview)) {
            MessageOverlay.show(uiStage, "Pas assez de place pour stocker la farine", false, boldFont);
            return;
        }

        startMilling(barn, uiStage);
    }

    private void attachClick(Actor actor, Stage uiStage, Runnable action) {
        if (actor == null || action == null) {
            return;
        }
        actor.setTouchable(Touchable.enabled);
        actor.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                action.run();
            }
        });
    }

    private void updateCollectUiAfterCompletion() {
        if (!millingCompleted || uiRoot == null || collectButtonBg == null || collectButtonLabel == null) {
            return;
        }
        collectButtonLabel.setText("Récupérer");
        collectButtonLabel.pack();

        float btnX = collectButtonBg.getX();
        float btnY = collectButtonBg.getY();
        collectButtonLabel.setPosition(
                btnX + (collectButtonBg.getWidth() - collectButtonLabel.getWidth()) / 2f,
                btnY + (collectButtonBg.getHeight() - collectButtonLabel.getHeight()) / 2f);

        Stage stage = uiRoot.getStage();
        if (stage != null) {
            attachClick(collectButtonBg, stage, () -> handleCollect(stage));
            attachClick(collectButtonLabel, stage, () -> handleCollect(stage));
        }
    }

    private void addUpgradeButton() {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.6f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f;
        upgradeBg.setPosition(btnX, btnY);
        uiRoot.addActor(upgradeBg);

        Label upgradeLabel = new Label("Améliorer", new Label.LabelStyle(boldFont, Color.valueOf("5A4630")));
        upgradeLabel.setPosition(btnX + 50, btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        Image coinIconLocal = new Image(coinTex);
        float coinScale = 0.30f;
        coinIconLocal.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIconLocal.setPosition(upgradeLabel.getX() + upgradeLabel.getWidth() + 25,
                btnY + (upgradeBg.getHeight() - coinIconLocal.getHeight()) / 2f - 1);
        uiRoot.addActor(coinIconLocal);

        Label priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        priceLabel.setPosition(coinIconLocal.getX() + coinIconLocal.getWidth() + 5,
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

    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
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
