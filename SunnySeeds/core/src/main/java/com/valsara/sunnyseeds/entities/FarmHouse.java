package com.valsara.sunnyseeds.entities;

import java.util.EnumMap;
import java.util.Map;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.valsara.sunnyseeds.logic.GameState;

public class FarmHouse extends ABuilding {
    private Map<ResourceType, Integer> buyPrices;
    private Map<ResourceType, Integer> sellPrices;
    private GameState gameState;

    public FarmHouse(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel) {
        super("Farm House", tileX, tileY, tileWidth, tileHeight, maxLevel, 350);
        this.buyPrices = new EnumMap<>(ResourceType.class);
        this.sellPrices = new EnumMap<>(ResourceType.class);
        initDefaultPrices();
    }

    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    private void initDefaultPrices() {
        // Achat
        buyPrices.put(ResourceType.WHEAT_SEED, 10);
        buyPrices.put(ResourceType.CARROT_SEED, 15);
        buyPrices.put(ResourceType.WATER, 1);

        // Vente
        sellPrices.put(ResourceType.WHEAT, 5);
        sellPrices.put(ResourceType.CARROT, 7);
        sellPrices.put(ResourceType.FLOUR, 20);
    }

    public int getBuyPrice(ResourceType type) {
        Integer price = buyPrices.get(type);
        return price != null ? price : -1;
    }

    public int getSellPrice(ResourceType type) {
        Integer price = sellPrices.get(type);
        return price != null ? price : 0;
    }

    public int getPurchaseCost(ResourceType type, int amount) {
        int unit = getBuyPrice(type);
        if (unit < 0 || amount <= 0) {
            return -1;
        }
        return unit * amount;
    }

    public int getSaleRevenue(ResourceType type, int amount) {
        int unit = getSellPrice(type);
        if (unit <= 0 || amount <= 0) {
            return 0;
        }
        return unit * amount;
    }

    // --------- Vérifications ---------

    /**
     * Vérifie si, côté FarmHouse, l'achat est possible
     * (argent suffisant + place dans le Barn).
     * La réduction de l'argent se fera côté Player/GameState.
     */
    public boolean canBuy(ResourceType type, int amount, ResourceStack playerMoney, Barn barn) {
        if (amount <= 0) {
            return false;
        }

        int cost = getPurchaseCost(type, amount);
        if (cost < 0) {
            return false;
        }

        if (playerMoney == null || playerMoney.getAmount() < cost) {
            return false;
        }

        ResourceStack stack = new ResourceStack(type, amount);
        return barn.canStore(stack);
    }

    /**
     * Vérifie si la quantité demandée est disponible dans le Barn
     * et si la ressource est vendable.
     */
    public boolean canSell(ResourceType type, int amount, Barn barn) {
        if (amount <= 0) {
            return false;
        }
        int available = barn.getQuantity(type);
        return available >= amount && getSellPrice(type) > 0;
    }

    // --------- Opérations ---------

    /**
     * Effectue l'achat : ajoute les ressources dans le Barn.
     * Retourne le coût total (à soustraire à l'argent du joueur).
     * Retourne -1 si l'opération n'est pas possible.
     */
    public int buy(ResourceType type, int amount, Barn barn) {
        if (amount <= 0) {
            return -1;
        }

        int cost = getPurchaseCost(type, amount);
        if (cost < 0) {
            return -1;
        }

        ResourceStack stack = new ResourceStack(type, amount);
        if (!barn.canStore(stack)) {
            return -1;
        }

        barn.store(stack);
        return cost;
    }

    /**
     * Effectue la vente : retire les ressources du Barn.
     * Retourne le revenu total (à ajouter à l'argent du joueur).
     * Si pas assez de ressources, vend ce qui est dispo.
     */
    public int sell(ResourceType type, int requestedAmount, Barn barn) {
        if (requestedAmount <= 0) {
            return 0;
        }

        int available = barn.getQuantity(type);
        int amount = Math.min(requestedAmount, available);
        if (amount <= 0) {
            return 0;
        }

        barn.remove(type, amount);
        return getSaleRevenue(type, amount);
    }

    @Override
    public void onClick() {
        select();
        // Ouvrir une fenêtre ou jouer un son ...
    }

    // Affiche de l'interface

    // Attributs de classe
    private Group uiRoot;
    private Image background, house, upgradeBg, coinIcon;
    private Label uiTitle, title, levelLabel, carrotLabel, millLabel, upgradeLabel, priceLabel;
    private Image carrotIcon, millIcon;
    private BitmapFont bigFont, mediumBigFont, mediumFont, smallFont;
    private static final float CONTENT_CENTER_OFFSET_X = -30f;

    // Méthode principale
    @Override
    public void renderUI(Stage uiStage) {
        initFonts();
        createLayout(uiStage);
        addTitles();
        addHouse();
        addResources();
        addUpgradeButton();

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

        FreeTypeFontGenerator.FreeTypeFontParameter bigParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        bigParam.size = 34;
        bigFont = blackGen.generateFont(bigParam);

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

    // Création du background
    private void createLayout(Stage uiStage) {
        uiRoot = new Group();

        background = new Image(new Texture(Gdx.files.internal("Figma/bg.png")));
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);

        centerUiRoot(uiStage);
    }

    // Création des titres
    private void addTitles() {
        uiTitle = new Label("Maison", new Label.LabelStyle(bigFont, Color.valueOf("5A4630")));
        uiTitle.setAlignment(Align.center);
        centerLabelHorizontally(uiTitle, background.getHeight() - 55);
        uiRoot.addActor(uiTitle);

        title = new Label("La ferme de Valentin", new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        title.setAlignment(Align.center);
        centerLabelHorizontally(title, background.getHeight() - 120);
        uiRoot.addActor(title);

        String nextLevelText = level < getMaxLevel() ? ("Level " + level + " --> " + (level + 1))
                : ("Level " + level);
        levelLabel = new Label(nextLevelText,
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        levelLabel.setAlignment(Align.center);
        centerLabelHorizontally(levelLabel, background.getHeight() - 170);
        uiRoot.addActor(levelLabel);
    }

    // Ajout de l'image farmhouse niveau 2
    private void addHouse() {
        String housePath = level >= 2 ? "Figma/farmhouse2.png" : "Figma/farmhouse1.png";
        house = new Image(new Texture(Gdx.files.internal(housePath)));
        house.setSize(house.getWidth() * 0.5f, house.getHeight() * 0.5f);
        house.setPosition(
                (background.getWidth() - house.getWidth()) / 2f + CONTENT_CENTER_OFFSET_X,
                background.getHeight() / 2f - house.getHeight() / 2f + 15);
        uiRoot.addActor(house);
    }

    // Ajout des icones et textes de ressources/bâtiment
    private void addResources() {
        // Carotte
        Texture carrotTex = new Texture(Gdx.files.internal("Figma/icon/carrot_icon.png"));
        carrotIcon = new Image(carrotTex);
        float scaleCarrot = 0.5f;
        carrotIcon.setSize(carrotTex.getWidth() * scaleCarrot, carrotTex.getHeight() * scaleCarrot);

        float resBaseY = house.getY() - 50;
        float resBaseX = background.getWidth() / 2f - 100;
        carrotIcon.setPosition(resBaseX, resBaseY);
        uiRoot.addActor(carrotIcon);

        carrotLabel = new Label("Carottes", new Label.LabelStyle(smallFont, Color.valueOf("5B4B3B")));
        carrotLabel.setPosition(carrotIcon.getX() + carrotIcon.getWidth() + 10, resBaseY + 5);
        uiRoot.addActor(carrotLabel);

        // Moulin
        Texture millTex = new Texture(Gdx.files.internal("Figma/mill.png"));
        millIcon = new Image(millTex);
        float scaleMill = 0.5f;
        millIcon.setSize(millTex.getWidth() * scaleMill, millTex.getHeight() * scaleMill);

        float millY = resBaseY - (millIcon.getHeight());
        millIcon.setPosition(resBaseX, millY - 5);
        uiRoot.addActor(millIcon);

        millLabel = new Label("Moulin", new Label.LabelStyle(smallFont, Color.valueOf("5B4B3B")));
        millLabel.setPosition(millIcon.getX() + millIcon.getWidth() + 10, millY - 5);
        uiRoot.addActor(millLabel);

        refreshUnlockables();
    }

    // Bouton d'upgrade
    private void addUpgradeButton() {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.8f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f;
        upgradeBg.setPosition(btnX - 30, btnY);
        uiRoot.addActor(upgradeBg);

        // Texte
        upgradeLabel = new Label("Améliorer", new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        upgradeLabel.setPosition(btnX + 30, btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        // Icône pièce
        Texture coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        coinIcon = new Image(coinTex);
        float coinScale = 0.35f;
        coinIcon.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIcon.setPosition(upgradeLabel.getX() + upgradeLabel.getWidth() + 30,
                btnY + (upgradeBg.getHeight() - coinIcon.getHeight()) / 2f - 1);
        uiRoot.addActor(coinIcon);

        // Prix
        priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        priceLabel.setPosition(coinIcon.getX() + coinIcon.getWidth() + 10,
                btnY + (upgradeBg.getHeight() - priceLabel.getHeight()) / 2f);
        uiRoot.addActor(priceLabel);
        refreshPriceLabel();

        upgradeBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (upgrade()) {
                    refreshLevelTexts();
                    refreshHouseTexture();
                    refreshPriceLabel();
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
        float centeredX = (background.getWidth() - label.getWidth()) / 2f + CONTENT_CENTER_OFFSET_X;
        label.setPosition(centeredX, y);
    }

    @Override
    public boolean upgrade() {
        if (level >= getMaxLevel()) {
            return false;
        }
        if (gameState == null) {
            System.out.println("Impossible d'améliorer : gameState manquant");
            return false;
        }
        Barn barn = gameState.getBarn();
        int cost = getUpgradeCost();
        int money = barn.getQuantity(ResourceType.MONEY);
        if (money < cost) {
            System.out.println("Pas assez de pièces (" + money + "/" + cost + ")");
            return false;
        }

        barn.remove(ResourceType.MONEY, cost);
        boolean upgraded = super.upgrade();
        if (upgraded) {
            System.out.println("FarmHouse améliorée au niveau " + level + " (-" + cost + " pièces)");
            refreshUnlockables();
        }
        return upgraded;
    }

    private void refreshLevelTexts() {
        if (levelLabel != null) {
            String text = level < getMaxLevel() ? ("Level " + level + " --> " + (level + 1)) : ("Level " + level);
            levelLabel.setText(text);
        }
    }

    private void refreshHouseTexture() {
        if (house == null) {
            return;
        }
        String path = level >= 2 ? "Figma/farmhouse2.png" : "Figma/farmhouse1.png";
        house.setDrawable(new TextureRegionDrawable(new TextureRegion(new Texture(Gdx.files.internal(path)))));
    }

    private void refreshPriceLabel() {
        if (priceLabel == null) {
            return;
        }
        if (level >= getMaxLevel()) {
            priceLabel.setText("MAX");
        } else {
            priceLabel.setText(String.valueOf(getUpgradeCost()));
        }
    }

    private void refreshUnlockables() {
        boolean unlocked = level >= 2;
        float alpha = unlocked ? 1f : 0.35f;

        if (carrotIcon != null) {
            Color c = carrotIcon.getColor();
            carrotIcon.setColor(c.r, c.g, c.b, alpha);
        }
        if (millIcon != null) {
            Color c = millIcon.getColor();
            millIcon.setColor(c.r, c.g, c.b, alpha);
        }
        if (carrotLabel != null) {
            carrotLabel.setText(unlocked ? "Carottes" : "Carottes (Niv.2)");
            carrotLabel.setColor(carrotLabel.getColor().r, carrotLabel.getColor().g, carrotLabel.getColor().b, alpha);
        }
        if (millLabel != null) {
            millLabel.setText(unlocked ? "Moulin" : "Moulin (Niv.2)");
            millLabel.setColor(millLabel.getColor().r, millLabel.getColor().g, millLabel.getColor().b, alpha);
        }
    }

}
