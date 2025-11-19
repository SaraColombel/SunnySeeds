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

public class FarmHouse extends ABuilding {

    private Map<ResourceType, Integer> buyPrices;
    private Map<ResourceType, Integer> sellPrices;
    private GameState gameState;

    private static class TradeSlot {
        final ResourceType type;
        final String label;
        final String quantityText;
        final int minLevel;

        /**
         * Représente un slot d'achat/vente dans l'interface du marché
         * (ressource, texte affiché, quantité et niveau minimum requis).
         */
        TradeSlot(ResourceType type, String label, String quantityText, int minLevel) {
            this.type = type;
            this.label = label;
            this.quantityText = quantityText;
            this.minLevel = minLevel;
        }
    }

    private void handleTrade(ResourceType type, String quantityText, int unitPrice, Stage uiStage) {
        if (gameState == null) {
            Gdx.app.error("FarmHouse", "GameState manquant, impossible de trader.");
            return;
        }

        Barn barn = gameState.getBarn();
        if (barn == null) {
            Gdx.app.error("FarmHouse", "Barn manquant, impossible de trader.");
            return;
        }

        int quantity = parseQuantity(quantityText);
        if (quantity <= 0) {
            quantity = 10;
        }

        String message;
        boolean success = false;

        if (tradeMode == TradeMode.BUY) {
            int totalPrice = unitPrice;
            int availableMoney = barn.getQuantity(ResourceType.MONEY);
            if (availableMoney < totalPrice) {
                message = "Pas assez d'argent";
            } else {
                ResourceStack toStore = new ResourceStack(type, quantity);
                if (!barn.canStore(toStore)) {
                    message = "Pas assez de place dans la grange";
                } else {
                    barn.remove(ResourceType.MONEY, totalPrice);
                    barn.store(toStore);
                    message = "Achat : +" + quantity + " " + type.getDisplayName();
                    success = true;
                }
            }
        } else {
            int available = barn.getQuantity(type);
            if (available <= 0) {
                message = "Rien à vendre pour " + type.getDisplayName();
            } else {
                int amountToSell = Math.min(quantity, available);
                int revenue = unitPrice;
                ResourceStack moneyGain = new ResourceStack(ResourceType.MONEY, revenue);
                if (revenue > 0 && !barn.canStore(moneyGain)) {
                    message = "Pas assez de place pour stocker l'argent";
                } else {
                    barn.remove(type, amountToSell);
                    if (revenue > 0) {
                        barn.store(moneyGain);
                    }
                    message = "Vente : -" + amountToSell + " " + type.getDisplayName();
                    success = true;
                }
            }
        }

        uiStage.clear();
        renderUI(uiStage);
        MessageOverlay.show(uiStage, message, success, mediumFont);
    }

    private int parseQuantity(String quantityText) {
        if (quantityText == null) {
            return 0;
        }
        String digits = quantityText.replaceAll("\\D+", "");
        if (digits.isEmpty()) {
            return 0;
        }
        try {
            return Integer.parseInt(digits);
        } catch (NumberFormatException e) {
            return 0;
        }
    }

    private final TradeSlot[] buySlots = new TradeSlot[] {
            new TradeSlot(ResourceType.WHEAT, "Blé", "x10", 1),
            new TradeSlot(ResourceType.WHEAT_SEED, "Graines de blé", "x10", 1),
            new TradeSlot(ResourceType.WATER, "Eau", "x10", 1),
            new TradeSlot(ResourceType.CARROT_SEED, "Graines de c...", "x10", 2)
    };

    private final TradeSlot[] sellSlots = new TradeSlot[] {
            new TradeSlot(ResourceType.WHEAT, "Blé", "x10", 1),
            new TradeSlot(ResourceType.WHEAT_SEED, "Graines de blé", "x10", 1),
            new TradeSlot(ResourceType.CARROT, "Carottes", "x10", 2),
            new TradeSlot(ResourceType.FLOUR, "Farine", "x10", 2)
    };

    private Group uiRoot;
    private Image background, house, upgradeBg, coinIcon;
    private Label uiTitle, title, levelLabel, carrotLabel, millLabel, upgradeLabel, priceLabel;
    private Image carrotIcon, millIcon;
    private BitmapFont bigFont, mediumBigFont, mediumFont, smallFont;

    private static final float CONTENT_CENTER_OFFSET_X = -30f;
    private static final float SMALL_ICON_HEIGHT = 72f;

    private boolean showMarket = false;

    private enum TradeMode {
        BUY, SELL
    }

    private TradeMode tradeMode = TradeMode.BUY;

    private Texture bgHomeTex;
    private Texture bgMarketTex;

    private Image tabHomeIcon;
    private Image tabMarketIcon;
    private Texture homeTabIconTex;

    private Texture tradeCardTex;
    private Texture wheatIconTex, waterIconTex, carrotIconTex, carrotSeedIconTex, wheatSeedIconTex, coinTex,
            flourIconTex;
    private static final double SELL_PRICE_MULTIPLIER_ON_UPGRADE = 1.2;

    /**
     * Crée une FarmHouse avec sa position sur la map, son niveau max
     * et initialise les prix d'achat/vente par défaut.
     */
    public FarmHouse(int tileX, int tileY, int tileWidth, int tileHeight, int maxLevel, GameState gameState) {
        super("Farm House", tileX, tileY, tileWidth, tileHeight, maxLevel, 350);
        this.buyPrices = new EnumMap<>(ResourceType.class);
        this.sellPrices = new EnumMap<>(ResourceType.class);
        this.gameState = gameState;
        initDefaultPrices();
    }

    /**
     * Injecte le GameState pour permettre à la FarmHouse d'interagir
     * avec l'état global du jeu si nécessaire.
     */
    public void setGameState(GameState gameState) {
        this.gameState = gameState;
    }

    /**
     * Initialise les prix d'achat et de vente par défaut de la FarmHouse.
     */
    private void initDefaultPrices() {
        buyPrices.put(ResourceType.WHEAT_SEED, 10);
        buyPrices.put(ResourceType.CARROT_SEED, 15);
        buyPrices.put(ResourceType.WATER, 5);
        buyPrices.put(ResourceType.WHEAT, 15);

        sellPrices.put(ResourceType.WHEAT, 10);
        sellPrices.put(ResourceType.WHEAT_SEED, 2);
        sellPrices.put(ResourceType.CARROT, 20);
        sellPrices.put(ResourceType.FLOUR, 33);
    }

    /**
     * Retourne le prix d'achat unitaire d'une ressource, ou -1 si non achetable.
     */
    public int getBuyPrice(ResourceType type) {
        Integer price = buyPrices.get(type);
        return price != null ? price : -1;
    }

    /**
     * Retourne le prix de vente unitaire d'une ressource, ou 0 si non vendable.
     */
    public int getSellPrice(ResourceType type) {
        Integer price = sellPrices.get(type);
        return price != null ? price : 0;
    }

    /**
     * Calcule le coût total d'un achat pour une ressource et une quantité données.
     */
    public int getPurchaseCost(ResourceType type, int amount) {
        int unit = getBuyPrice(type);
        if (unit < 0 || amount <= 0) {
            return -1;
        }
        return unit * amount;
    }

    /**
     * Calcule le revenu total d'une vente pour une ressource et une quantité
     * données.
     */
    public int getSaleRevenue(ResourceType type, int amount) {
        int unit = getSellPrice(type);
        if (unit <= 0 || amount <= 0) {
            return 0;
        }
        return unit * amount;
    }

    /**
     * Vérifie si, côté FarmHouse, l'achat est possible
     * (argent suffisant + place disponible dans le Barn).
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
     * et si la ressource peut être vendue.
     */
    public boolean canSell(ResourceType type, int amount, Barn barn) {
        if (amount <= 0) {
            return false;
        }
        int available = barn.getQuantity(type);
        return available >= amount && getSellPrice(type) > 0;
    }

    /**
     * Effectue l'achat : ajoute les ressources dans le Barn
     * et retourne le coût total à déduire de l'argent du joueur.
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
        if (gameState != null) {
            gameState.playBuySound();
        }
        return cost;
    }

    /**
     * Effectue la vente : retire les ressources du Barn
     * et retourne le revenu total à ajouter à l'argent du joueur.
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
        int revenue = getSaleRevenue(type, amount);
        if (revenue > 0 && gameState != null) {
            gameState.playSellSound();
        }
        return revenue;
    }

    /**
     * Gère le clic sur le bâtiment FarmHouse sur la map.
     */
    @Override
    public void onClick() {
        showMarket = false; // retour à l'UI maison par défaut quand on ouvre la fenêtre
        select();
    }

    /**
     * Construit et affiche l'interface de la FarmHouse sur le Stage donné.
     */
    @Override
    public void renderUI(Stage uiStage) {
        initFonts();
        createLayout(uiStage);

        if (!showMarket) {
            addTitles();
            addHouse();
            addResources();
            addUpgradeButton(uiStage);
        } else {
            addMarketHeader();
            addTradeTabs(uiStage);
            initMarketTextures();
            addTradeCards(uiStage);
        }

        addTabIcons(uiStage);
        addCloseButton(uiStage);
        uiStage.addActor(uiRoot);
    }

    /**
     * Initialise les différentes polices utilisées par l'interface FarmHouse.
     */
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

    /**
     * Crée le layout principal de la fenêtre (fond et centrage dans le Stage).
     */
    private void createLayout(Stage uiStage) {
        uiRoot = new Group();

        if (bgHomeTex == null) {
            bgHomeTex = new Texture(Gdx.files.internal("Figma/bg.png"));
        }
        if (bgMarketTex == null) {
            bgMarketTex = new Texture(Gdx.files.internal("Figma/bg2.png"));
        }

        Texture tex = showMarket ? bgMarketTex : bgHomeTex;

        background = new Image(tex);
        float scale = 0.5f;
        background.setSize(background.getWidth() * scale, background.getHeight() * scale);
        uiRoot.addActor(background);

        centerUiRoot(uiStage);
    }

    /**
     * Ajoute les icônes de tab (Maison / Marché) et gère le switch de vue.
     */
    private void addTabIcons(Stage uiStage) {
        if (homeTabIconTex == null) {
            homeTabIconTex = new Texture(Gdx.files.internal("Figma/farmhouse1.png"));
        }
        if (coinTex == null) {
            coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        }

        tabHomeIcon = new Image(homeTabIconTex);
        float homeScale = 0.5f;
        tabHomeIcon.setSize(tabHomeIcon.getWidth() * homeScale, tabHomeIcon.getHeight() * homeScale);

        tabMarketIcon = new Image(coinTex);
        float marketScale = 0.5f;
        tabMarketIcon.setSize(tabMarketIcon.getWidth() * marketScale, tabMarketIcon.getHeight() * marketScale);

        float marginRight = 20f;

        float homeX_bg1 = background.getWidth() - tabHomeIcon.getWidth() - marginRight + 5f;
        float homeY_bg1 = background.getHeight() * 0.60f + 130f;

        float marketX_bg1 = background.getWidth() - tabMarketIcon.getWidth() - marginRight - 5f;
        float marketY_bg1 = background.getHeight() * 0.40f + 195f;

        float homeX_bg2 = background.getWidth() - tabHomeIcon.getWidth() - marginRight - 3f;
        float marketX_bg2 = background.getWidth() - tabMarketIcon.getWidth() - marginRight + 5f;

        float finalHomeX = showMarket ? homeX_bg2 : homeX_bg1;
        float finalHomeY = homeY_bg1;

        float finalMarketX = showMarket ? marketX_bg2 : marketX_bg1;
        float finalMarketY = marketY_bg1;

        tabHomeIcon.setPosition(finalHomeX, finalHomeY);
        tabMarketIcon.setPosition(finalMarketX, finalMarketY);

        uiRoot.addActor(tabHomeIcon);
        uiRoot.addActor(tabMarketIcon);

        tabHomeIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (showMarket) {
                    showMarket = false;
                    uiStage.clear();
                    FarmHouse.this.renderUI(uiStage);
                }
            }
        });

        tabMarketIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (!showMarket) {
                    showMarket = true;
                    uiStage.clear();
                    FarmHouse.this.renderUI(uiStage);
                }
            }
        });
    }

    private void addCloseButton(Stage uiStage) {
        Label closeLabel = new Label("X", new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        closeLabel.pack();
        float padding = 12f;
        float x = background.getWidth() - closeLabel.getWidth() - padding - 85f;
        float y = background.getHeight() - closeLabel.getHeight() - padding - 35f;
        closeLabel.setPosition(x, y);
        uiRoot.addActor(closeLabel);

        closeLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x1, float y1) {
                uiStage.clear();
                gameState.onHouseClosed();
            }
        });
    }

    /**
     * Ajoute le titre principal et les infos de niveau dans la vue "Maison".
     */
    private void addTitles() {
        uiTitle = new Label("Maison", new Label.LabelStyle(bigFont, Color.valueOf("5A4630")));
        uiTitle.setAlignment(Align.center);
        centerLabelHorizontally(uiTitle, background.getHeight() - 55);
        uiRoot.addActor(uiTitle);

        title = new Label("La ferme de Valentin", new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        title.setAlignment(Align.center);
        centerLabelHorizontally(title, background.getHeight() - 120);
        uiRoot.addActor(title);

        levelLabel = new Label("Level " + level + " --> " + (level + 1),
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        levelLabel.setAlignment(Align.center);
        centerLabelHorizontally(levelLabel, background.getHeight() - 170);
        uiRoot.addActor(levelLabel);
    }

    /**
     * Ajoute le titre de la vue "Marché" en haut de la fenêtre.
     */
    private void addMarketHeader() {
        uiTitle = new Label("Marché", new Label.LabelStyle(bigFont, Color.valueOf("5A4630")));
        uiTitle.setAlignment(Align.center);
        centerLabelHorizontally(uiTitle, background.getHeight() - 55);
        uiRoot.addActor(uiTitle);
    }

    /**
     * Ajoute les onglets "Acheter" et "Vendre" et leur logique de sélection.
     */
    private void addTradeTabs(Stage uiStage) {
        float tabsY = background.getHeight() - 120f;
        float centerX = background.getWidth() / 2f;

        Label buyLabel = new Label(
                "Acheter",
                new Label.LabelStyle(
                        mediumFont,
                        tradeMode == TradeMode.BUY ? Color.valueOf("5A4630") : Color.valueOf("B0A9A0")));
        buyLabel.pack();
        float buyX = centerX - buyLabel.getWidth() - 100f;
        buyLabel.setPosition(buyX, tabsY);
        uiRoot.addActor(buyLabel);

        buyLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                tradeMode = TradeMode.BUY;
                uiStage.clear();
                FarmHouse.this.renderUI(uiStage);
            }
        });

        Label sellLabel = new Label(
                "Vendre",
                new Label.LabelStyle(
                        mediumFont,
                        tradeMode == TradeMode.SELL ? Color.valueOf("5A4630") : Color.valueOf("B0A9A0")));
        sellLabel.pack();
        float sellX = centerX + 40f;
        sellLabel.setPosition(sellX, tabsY);
        uiRoot.addActor(sellLabel);

        sellLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                tradeMode = TradeMode.SELL;
                uiStage.clear();
                FarmHouse.this.renderUI(uiStage);
            }
        });
    }

    /**
     * Ajoute l'image de la maison (bâtiment FarmHouse) dans la vue "Maison".
     */
    private void addHouse() {
        house = new Image(new Texture(Gdx.files.internal("Figma/farmhouse2.png")));
        house.setSize(house.getWidth() * 0.5f, house.getHeight() * 0.5f);
        house.setPosition(
                (background.getWidth() - house.getWidth()) / 2f + CONTENT_CENTER_OFFSET_X,
                background.getHeight() / 2f - house.getHeight() / 2f + 15);
        uiRoot.addActor(house);
    }

    /**
     * Ajoute les icônes et labels des éléments associés (carottes, moulin, etc.).
     */
    private void addResources() {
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
    }

    /**
     * Ajoute le bouton d'amélioration de la FarmHouse avec son coût associé.
     */
    private void addUpgradeButton(Stage uiStage) {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.6f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f;
        upgradeBg.setPosition(btnX - 30, btnY);
        uiRoot.addActor(upgradeBg);

        upgradeLabel = new Label("Améliorer", new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        upgradeLabel.setPosition(btnX + 10, btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        if (coinTex == null) {
            coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        }
        coinIcon = new Image(coinTex);
        float coinScale = 0.30f;
        coinIcon.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIcon.setPosition(upgradeLabel.getX() + upgradeLabel.getWidth() + 20,
                btnY + (upgradeBg.getHeight() - coinIcon.getHeight()) / 2f - 1);
        uiRoot.addActor(coinIcon);

        priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        priceLabel.setPosition(coinIcon.getX() + coinIcon.getWidth() + 5,
                btnY + (upgradeBg.getHeight() - priceLabel.getHeight()) / 2f);
        uiRoot.addActor(priceLabel);

        ClickListener upgradeListener = new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                if (upgrade()) {
                    priceLabel.setText(String.valueOf(getUpgradeCost()));
                    MessageOverlay.show(uiStage, "Maison améliorée", true, mediumFont);
                } else {
                    MessageOverlay.show(uiStage, "Amélioration impossible", false, mediumFont);
                }
            }
        };
        upgradeBg.addListener(upgradeListener);
        upgradeLabel.setTouchable(Touchable.enabled);
        upgradeLabel.addListener(upgradeListener);
        coinIcon.setTouchable(Touchable.enabled);
        coinIcon.addListener(upgradeListener);
        priceLabel.setTouchable(Touchable.enabled);
        priceLabel.addListener(upgradeListener);
    }

    @Override
    public boolean upgrade() {
        if (gameState == null) {
            return super.upgrade();
        }
        int cost = getUpgradeCost();
        int money = gameState.getBarn().getQuantity(ResourceType.MONEY);
        if (money < cost) {
            System.out.println("Pas assez de pièces (" + money + "/" + cost + ")");
            return false;
        }
        gameState.getBarn().remove(ResourceType.MONEY, cost);
        boolean upgraded = super.upgrade();
        if (upgraded) {
            gameState.playUpgradeSound();
            multiplySellPrices();
        }
        return upgraded;
    }

    private void multiplySellPrices() {
        for (Map.Entry<ResourceType, Integer> entry : sellPrices.entrySet()) {
            int current = entry.getValue() != null ? entry.getValue() : 0;
            int updated = (int) Math.ceil(current * SELL_PRICE_MULTIPLIER_ON_UPGRADE);
            entry.setValue(Math.max(1, updated));
        }
    }

    /**
     * Initialise les textures utilisées par la vue "Marché" (cards, icônes...).
     */
    private void initMarketTextures() {
        if (tradeCardTex == null) {
            tradeCardTex = new Texture(Gdx.files.internal("Figma/tradeCard.png"));
        }
        if (wheatIconTex == null) {
            wheatIconTex = new Texture(Gdx.files.internal("Figma/icon/wheat_icon.png"));
        }
        if (carrotIconTex == null) {
            carrotIconTex = new Texture(Gdx.files.internal("Figma/icon/carrot_icon.png"));
        }
        if (waterIconTex == null) {
            waterIconTex = new Texture(Gdx.files.internal("Figma/icon/water.png"));
        }
        if (carrotSeedIconTex == null) {
            carrotSeedIconTex = new Texture(Gdx.files.internal("Figma/icon/carrot_seed.png"));
        }
        if (wheatSeedIconTex == null) {
            wheatSeedIconTex = new Texture(Gdx.files.internal("Figma/icon/wheat_seed.png"));
        }
        if (flourIconTex == null) {
            flourIconTex = new Texture(Gdx.files.internal("Figma/icon/flour.png"));
        }
        if (coinTex == null) {
            coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        }
    }

    /**
     * Retourne l'icône correspondant au type de ressource passé en paramètre.
     */
    private Texture getIconFor(ResourceType type) {
        switch (type) {
            case WHEAT:
                return wheatIconTex;
            case FLOUR:
                return flourIconTex;
            case WATER:
                return waterIconTex;
            case CARROT:
                return carrotIconTex;
            case CARROT_SEED:
                return carrotSeedIconTex;
            case WHEAT_SEED:
                return wheatSeedIconTex;
            default:
                return wheatIconTex;
        }
    }

    /**
     * Crée les cartes d'achat/vente (2x2) pour la vue "Marché".
     */
    private void addTradeCards(Stage uiStage) {
        float cardWidth = background.getWidth() * 0.33f;
        float ratio = (float) tradeCardTex.getHeight() / tradeCardTex.getWidth();
        float cardHeight = cardWidth * ratio;

        float spacingX = 20f;
        float spacingY = 20f;

        float startX = (background.getWidth() - (cardWidth * 2 + spacingX)) / 2f - 30f;
        float startY = background.getHeight() / 2f - 35f;

        TradeSlot[] slots = (tradeMode == TradeMode.BUY) ? buySlots : sellSlots;

        for (int i = 0; i < slots.length && i < 4; i++) {
            TradeSlot slot = slots[i];

            int row = i / 2;
            int col = i % 2;

            float x = startX + col * (cardWidth + spacingX);
            float y = (row == 0)
                    ? startY
                    : startY - cardHeight - spacingY;

            boolean locked = level < slot.minLevel;

            int price = (tradeMode == TradeMode.BUY)
                    ? getBuyPrice(slot.type)
                    : getSellPrice(slot.type);

            Texture iconTex = getIconFor(slot.type);

            addSingleTradeCard(
                    x,
                    y,
                    uiStage,
                    slot.type,
                    slot.label,
                    slot.quantityText,
                    price,
                    iconTex,
                    cardWidth,
                    cardHeight,
                    locked,
                    slot.minLevel);
        }
    }

    /**
     * Crée une carte individuelle de trade (fond, icône, quantité/prix ou état
     * verrouillé).
     */
    private void addSingleTradeCard(
            float x,
            float y,
            Stage uiStage,
            ResourceType resourceType,
            String itemName,
            String quantityText,
            int price,
            Texture itemIconTex,
            float cardWidth,
            float cardHeight,
            boolean locked,
            int minLevelRequired) {

        Image cardBg = new Image(tradeCardTex);
        cardBg.setSize(cardWidth, cardHeight);
        cardBg.setPosition(x, y);
        uiRoot.addActor(cardBg);

        Label nameLabel = new Label(itemName, new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
        nameLabel.pack();
        float nameX = x + (cardWidth - nameLabel.getWidth()) / 2f - 5f;
        float nameY = y + cardHeight - nameLabel.getHeight() - 18f;
        nameLabel.setPosition(nameX, nameY);
        uiRoot.addActor(nameLabel);

        Image icon = createSmallIcon(itemIconTex);
        float iconX = x + (cardWidth - icon.getWidth()) / 2f;
        float iconY = y + (cardHeight * 0.45f) - icon.getHeight() / 2f + 25f;
        icon.setPosition(iconX, iconY);
        uiRoot.addActor(icon);

        if (!locked) {
            Label qtyLabel = new Label(quantityText, new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
            qtyLabel.pack();
            qtyLabel.setPosition(x + 20f, y + 25f);
            uiRoot.addActor(qtyLabel);

            Image coin = new Image(coinTex);
            float coinScale = 0.30f;
            coin.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
            coin.setPosition(x + cardWidth - 80f, y + 25f);
            uiRoot.addActor(coin);

            Label priceLbl = new Label(String.valueOf(price), new Label.LabelStyle(smallFont, Color.valueOf("5A4630")));
            priceLbl.pack();
            priceLbl.setPosition(coin.getX() + coin.getWidth() + 5f, y + 25f);
            uiRoot.addActor(priceLbl);

            ClickListener tradeListener = new ClickListener() {
                @Override
                public void clicked(InputEvent event, float clickX, float clickY) {
                    handleTrade(resourceType, quantityText, price, uiStage);
                }
            };

            cardBg.addListener(tradeListener);
            icon.addListener(tradeListener);
            nameLabel.addListener(tradeListener);
            qtyLabel.addListener(tradeListener);
            coin.addListener(tradeListener);
            priceLbl.addListener(tradeListener);

        } else {
            Color dim = new Color(1f, 1f, 1f, 0.35f);
            cardBg.setColor(dim);
            icon.setColor(dim);
            nameLabel.setColor(0.35f, 0.35f, 0.35f, 1f);

            Label lockLabel = new Label(
                    "Niv. " + minLevelRequired,
                    new Label.LabelStyle(smallFont, Color.valueOf("A08A7A")));
            lockLabel.pack();
            lockLabel.setPosition(
                    x + (cardWidth - lockLabel.getWidth()) / 2f,
                    y + 25f);
            uiRoot.addActor(lockLabel);
        }
    }

    /**
     * Centre horizontalement un label dans la fenêtre en fonction de la hauteur
     * donnée.
     */
    private void centerLabelHorizontally(Label label, float y) {
        label.pack();
        float centeredX = (background.getWidth() - label.getWidth()) / 2f;
        label.setPosition(centeredX - 30, y);
    }

    /**
     * Centre le group uiRoot dans le viewport du Stage.
     */
    private void centerUiRoot(Stage uiStage) {
        float viewportWidth = uiStage.getViewport().getWorldWidth();
        float viewportHeight = uiStage.getViewport().getWorldHeight();
        float panelX = (viewportWidth - background.getWidth()) / 2f;
        float panelY = (viewportHeight - background.getHeight()) / 2f;
        uiRoot.setPosition(panelX, panelY);
    }

    /**
     * Crée une Image à partir d'une texture avec une hauteur fixe
     * et conserve les proportions d'origine.
     */
    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
    }
}
