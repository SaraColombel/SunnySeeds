package com.valsara.sunnyseeds.entities;

import java.util.EnumMap;
import java.util.Map;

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

public class Barn extends ABuilding {

    private final Map<ResourceType, Integer> storedResources;
    private final Map<ResourceType, Integer> maxCapacities;

    private static final float SMALL_ICON_HEIGHT = 28f;
    private static final float ROW_SCALE = 0.5f;

    private Group uiRoot;
    private Image background, upgradeBg, coinIcon;
    private Label titleLabel, levelLabel, upgradeLabel, priceLabel;
    private BitmapFont levelFont, mediumFont, rowFont, blackFont, smallFont, mediumBigFont;
    private Texture rowBgTex, coinTex, seedTex, wheatIconTex, carrotIconTex, waterIconTex, flourIconTex;
    private Map<ResourceType, Texture> resourceIcons;
    private GameState gameState;

    /**
     * Crée une grange avec position et niveau maximum.
     */
    public Barn(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel) {
        super("Barn", tileX, tileY, tileWidth, tileHeight, maxLevel, 150);
        this.storedResources = new EnumMap<>(ResourceType.class);
        this.maxCapacities = new EnumMap<>(ResourceType.class);
        initStorage();
    }

    /**
     * Initialise les ressources stockées et leurs capacités maximales.
     */
    private void initStorage() {
        for (ResourceType type : ResourceType.values()) {
            storedResources.put(type, 0);
            maxCapacities.put(type, getDisplayCapacity(type));
        }
    }

    /**
     * Retourne la quantité stockée pour un type de ressource donné.
     */
    public int getQuantity(ResourceType type) {
        return storedResources.getOrDefault(type, 0);
    }

    /**
     * Indique si la grange peut stocker la pile de ressources passée en paramètre.
     */
    public boolean canStore(ResourceStack stack) {
        if (stack == null || stack.isEmpty()) {
            return false;
        }

        ResourceType type = stack.getType();
        int amount = stack.getAmount();

        int current = getQuantity(type);
        int max = getMaxCapacity(type);

        return current + amount <= max;
    }

    /**
     * Ajoute une pile de ressources dans la grange si la capacité le permet.
     */
    public void store(ResourceStack stack) {
        if (stack == null || stack.isEmpty()) {
            return;
        }

        if (!canStore(stack)) {
            return;
        }

        ResourceType type = stack.getType();
        int amount = stack.getAmount();
        int current = getQuantity(type);
        storedResources.put(type, current + amount);
    }

    /**
     * Retire une quantité donnée d'un type de ressource de la grange.
     */
    public void remove(ResourceType type, int amount) {
        if (amount <= 0) {
            return;
        }

        int current = getQuantity(type);
        int removed = Math.min(current, amount);
        storedResources.put(type, current - removed);
    }

    /**
     * Retourne la capacité maximale stockable pour un type de ressource.
     */
    public void setQuantity(ResourceType type, int amount) {
        if (type == null) {
            return;
        }
        int clamped = Math.max(0, Math.min(amount, getMaxCapacity(type)));
        storedResources.put(type, clamped);
    }

    // Infos générales
    public int getMaxCapacity(ResourceType type) {
        return maxCapacities.getOrDefault(type, 0);
    }

    /**
     * Indique si la capacité de ce type de ressource est atteinte ou dépassée.
     */
    public boolean isFull(ResourceType type) {
        return getQuantity(type) >= getMaxCapacity(type);
    }

    /**
     * Gère le clic sur la grange sur la carte.
     */
    @Override
    public void onClick() {
        super.onClick();
    }

    /**
     * Améliore la grange et met à jour les capacités si l'upgrade réussit.
     */
    @Override
    public boolean upgrade() {
        boolean upgraded = super.upgrade();
        if (upgraded) {
            refreshCapacities();
        }
        return upgraded;
    }

    /**
     * Affiche l'interface complète de la grange sur le Stage donné.
     */
    @Override
    public void renderUI(Stage uiStage) {
        initFonts();
        initTextures();
        uiRoot = new Group();

        background = new Image(new Texture(Gdx.files.internal("Figma/UI.png")));
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);
        uiRoot.setSize(background.getWidth(), background.getHeight());

        centerUiRoot(uiStage);

        addHeader();
        addResourceList();
        addUpgradeButton(uiStage);
        addCloseButton(uiStage);

        uiStage.addActor(uiRoot);
    }

    /**
     * Initialise les différentes polices utilisées par l'interface de la grange.
     */
    private void initFonts() {
        FreeTypeFontGenerator lightGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Light.ttf"));
        FreeTypeFontGenerator regularGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Regular.ttf"));
        FreeTypeFontGenerator boldGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));
        FreeTypeFontGenerator extraBoldGen = new FreeTypeFontGenerator(
                Gdx.files.internal("fonts/Nunito-ExtraBold.ttf"));
        FreeTypeFontGenerator blackGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Black.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter levelParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        levelParam.size = 26;
        levelFont = boldGen.generateFont(levelParam);

        FreeTypeFontGenerator.FreeTypeFontParameter rowParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        rowParam.size = 22;
        rowFont = regularGen.generateFont(rowParam);

        FreeTypeFontGenerator.FreeTypeFontParameter blackParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        blackParam.size = 34;
        blackFont = blackGen.generateFont(blackParam);

        FreeTypeFontGenerator.FreeTypeFontParameter mediumBigParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        mediumBigParam.size = 32;
        mediumBigFont = extraBoldGen.generateFont(mediumBigParam);

        FreeTypeFontGenerator.FreeTypeFontParameter mediumParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        mediumParam.size = 26;
        mediumFont = boldGen.generateFont(mediumParam);

        FreeTypeFontGenerator.FreeTypeFontParameter smallParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        smallParam.size = 20;
        smallFont = regularGen.generateFont(smallParam);

        lightGen.dispose();
        regularGen.dispose();
        boldGen.dispose();
        extraBoldGen.dispose();
        blackGen.dispose();
    }

    /**
     * Initialise les textures et la table de correspondance icône -> ressource.
     */
    private void initTextures() {
        rowBgTex = new Texture(Gdx.files.internal("Figma/barnBg.png"));
        coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        seedTex = new Texture(Gdx.files.internal("Figma/icon/wheat_seed.png"));
        wheatIconTex = new Texture(Gdx.files.internal("Figma/icon/wheat_icon.png"));
        carrotIconTex = new Texture(Gdx.files.internal("Figma/icon/carrot_icon.png"));
        waterIconTex = new Texture(Gdx.files.internal("Figma/icon/water.png"));
        flourIconTex = new Texture(Gdx.files.internal("Figma/icon/flour.png"));

        resourceIcons = new EnumMap<>(ResourceType.class);
        resourceIcons.put(ResourceType.WHEAT, wheatIconTex);
        resourceIcons.put(ResourceType.CARROT, carrotIconTex);
        resourceIcons.put(ResourceType.WHEAT_SEED, seedTex);
        resourceIcons.put(ResourceType.CARROT_SEED, seedTex);
        resourceIcons.put(ResourceType.FLOUR, flourIconTex);
        resourceIcons.put(ResourceType.WATER, waterIconTex);
        resourceIcons.put(ResourceType.MONEY, coinTex);
    }

    /**
     * Ajoute le titre de la fenêtre et le niveau actuel de la grange.
     */
    private void addHeader() {
        titleLabel = new Label("Grange", new Label.LabelStyle(blackFont, Color.valueOf("5A4630")));
        titleLabel.setAlignment(Align.center);
        centerLabelHorizontally(titleLabel, background.getHeight() - 55);
        uiRoot.addActor(titleLabel);

        levelLabel = new Label("Level " + level,
                new Label.LabelStyle(levelFont, Color.valueOf("5A4630")));
        levelLabel.setAlignment(Align.center);
        centerLabelHorizontally(levelLabel, background.getHeight() - 110);
        uiRoot.addActor(levelLabel);
    }

    /**
     * Construit la liste des ressources à afficher en fonction du niveau du joueur.
     */
    private void addResourceList() {
        ResourceType[] displayOrder = new ResourceType[] {
                ResourceType.WHEAT,
                ResourceType.CARROT,
                ResourceType.WHEAT_SEED,
                ResourceType.CARROT_SEED,
                ResourceType.FLOUR,
                ResourceType.WATER,
                ResourceType.MONEY
        };

        float firstRowY = background.getHeight() - 190f;
        float spacing = 65f;
        int playerLevel = getPlayerLevel();

        float currentY = firstRowY;
        for (ResourceType type : displayOrder) {
            if (playerLevel < getResourceUnlockLevel(type)) {
                continue;
            }
            addResourceRow(type, currentY);
            currentY -= spacing;
        }
    }

    /**
     * Ajoute une ligne de ressource (fond, icône, nom et quantité) à l'interface.
     */
    private void addResourceRow(ResourceType type, float y) {
        Image rowBg = new Image(rowBgTex);
        rowBg.setSize(rowBgTex.getWidth() * ROW_SCALE, rowBgTex.getHeight() * ROW_SCALE);
        float rowX = (background.getWidth() - rowBg.getWidth()) / 2f;
        rowBg.setPosition(rowX, y);
        uiRoot.addActor(rowBg);

        Texture iconTex = resourceIcons.getOrDefault(type, seedTex);
        Image icon = createSmallIcon(iconTex);
        float iconY = y + (rowBg.getHeight() - icon.getHeight()) / 2f;
        icon.setPosition(rowX + 20, iconY);
        uiRoot.addActor(icon);

        Label nameLabel = new Label(type.getDisplayName(), new Label.LabelStyle(rowFont, Color.valueOf("5A4630")));
        nameLabel.pack();
        nameLabel.setPosition(icon.getX() + icon.getWidth() + 12,
                iconY + (icon.getHeight() - nameLabel.getHeight()) / 2f);
        uiRoot.addActor(nameLabel);

        int current = getQuantity(type);
        int max = getDisplayCapacity(type);
        Label qtyLabel = new Label(current + "/" + max, new Label.LabelStyle(rowFont, Color.valueOf("5A4630")));
        qtyLabel.pack();
        qtyLabel.setTouchable(Touchable.disabled);
        qtyLabel.setPosition(rowX + rowBg.getWidth() - qtyLabel.getWidth() - 20, nameLabel.getY());
        uiRoot.addActor(qtyLabel);
    }

    /**
     * Calcule la capacité "d'affichage" pour un type de ressource donné
     * en fonction du niveau de la grange.
     */
    private int getDisplayCapacity(ResourceType type) {
        return switch (type) {
            case MONEY -> 500 + (level - 1) * 500;
            case WATER -> 200 + (level - 1) * 300;
            default -> 100 + (level - 1) * 100;
        };
    }

    /**
     * Retourne le niveau de progression du joueur utilisé pour l'affichage.
     */
    private int getPlayerLevel() {
        if (gameState != null) {
            return gameState.getFarmLevel();
        }
        return level;
    }

    /**
     * Retourne le niveau requis pour débloquer l'affichage d'une ressource.
     */
    private int getResourceUnlockLevel(ResourceType type) {
        return switch (type) {
            case CARROT, CARROT_SEED, FLOUR -> 2;
            default -> 1;
        };
    }

    /**
     * Injecte le GameState pour adapter l'affichage au niveau global de la ferme.
     */
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    /**
     * Met à jour les capacités maximales en fonction du niveau actuel de la grange.
     */
    private void refreshCapacities() {
        for (ResourceType type : ResourceType.values()) {
            maxCapacities.put(type, getDisplayCapacity(type));
        }
    }

    /**
     * Ajoute le bouton d'amélioration de la grange, avec son prix et son
     * comportement.
     */
    private void addUpgradeButton(Stage uiStage) {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.6f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f;
        upgradeBg.setPosition(btnX, btnY);
        uiRoot.addActor(upgradeBg);

        upgradeLabel = new Label("Améliorer", new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        upgradeLabel.pack();
        upgradeLabel.setPosition(
                btnX + 50,
                btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        if (coinTex == null) {
            coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        }
        coinIcon = new Image(coinTex);
        float coinScale = 0.30f;
        coinIcon.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIcon.setPosition(
                upgradeLabel.getX() + upgradeLabel.getWidth() + 25,
                btnY + (upgradeBg.getHeight() - coinIcon.getHeight()) / 2f);
        uiRoot.addActor(coinIcon);

        priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        priceLabel.pack();
        priceLabel.setPosition(
                coinIcon.getX() + coinIcon.getWidth() + 5,
                btnY + (upgradeBg.getHeight() - priceLabel.getHeight()) / 2f);
        uiRoot.addActor(priceLabel);

        upgradeBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                int requiredLevel = level + 1;
                int farmLevel = gameState != null ? gameState.getFarmLevel() : level;
                if (farmLevel < requiredLevel) {
                    MessageOverlay.show(uiStage, "Maison niveau " + requiredLevel + " requis", false, mediumFont);
                    return;
                }
                int cost = getUpgradeCost();
                int money = getQuantity(ResourceType.MONEY);
                if (money < cost) {
                    MessageOverlay.show(uiStage, "Pas assez de pièces", false, mediumFont);
                    return;
                }
                remove(ResourceType.MONEY, cost);
                if (upgrade()) {
                    MessageOverlay.show(uiStage, "Grange améliorée", true, mediumFont);
                    uiStage.clear();
                    Barn.this.renderUI(uiStage);
                }
            }
        });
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

    /**
     * Centre le groupe racine de l'UI dans le viewport du Stage.
     */
    private void centerUiRoot(Stage uiStage) {
        float viewportWidth = uiStage.getViewport().getWorldWidth();
        float viewportHeight = uiStage.getViewport().getWorldHeight();
        float panelX = (viewportWidth - background.getWidth()) / 2f;
        float panelY = (viewportHeight - background.getHeight()) / 2f;
        uiRoot.setPosition(panelX, panelY);
    }

    /**
     * Centre un label horizontalement à une hauteur donnée dans la fenêtre.
     */
    private void centerLabelHorizontally(Label label, float y) {
        label.pack();
        float centeredX = (background.getWidth() - label.getWidth()) / 2f;
        label.setPosition(centeredX, y);
    }

    /**
     * Crée une image avec hauteur fixe et ratio respecté à partir d'une texture.
     */
    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
    }
}
