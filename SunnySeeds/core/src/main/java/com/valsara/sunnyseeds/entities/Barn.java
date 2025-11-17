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

public class Barn extends ABuilding {
    private final Map<ResourceType, Integer> storedResources;
    private final Map<ResourceType, Integer> maxCapacities;
    private static final float SMALL_ICON_HEIGHT = 28f;
    private static final float ROW_SCALE = 0.5f;

    public Barn(int tileX, int tileY, int tileWidth, int tileHeight, int maxCapacity, int maxLevel) {
        super("Barn", tileX, tileY, tileWidth, tileHeight, maxLevel, 150);
        this.storedResources = new EnumMap<>(ResourceType.class);
        this.maxCapacities = new EnumMap<>(ResourceType.class);
        initStorage(maxCapacity);
    }

    private void initStorage(int baseMaxCapacity) {
        for (ResourceType type : ResourceType.values()) {
            storedResources.put(type, 0);

            maxCapacities.put(type, getDisplayCapacity(type));
        }
    }

    public int getQuantity(ResourceType type) {
        return storedResources.getOrDefault(type, 0);
    }

    public boolean canStore(ResourceStack stack) {
        if (stack == null || stack.isEmpty())
            return false;

        ResourceType type = stack.getType();
        int amount = stack.getAmount();

        int current = getQuantity(type);
        int max = getMaxCapacity(type);

        return current + amount <= max;
    }

    public void store(ResourceStack stack) {
        if (stack == null || stack.isEmpty())
            return;

        int amount = stack.getAmount();
        if (!canStore(stack)) {
            System.out.println("Barn: Not enough space for " + amount + " of " + stack.getType());
            return;
        }

        ResourceType type = stack.getType();
        int current = getQuantity(type);
        storedResources.put(type, current + amount);
    }

    public void remove(ResourceType type, int amount) {
        if (amount <= 0)
            return;

        int current = getQuantity(type);
        int removed = Math.min(current, amount);

        storedResources.put(type, current - removed);
    }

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

    public boolean isFull(ResourceType type) {
        return getQuantity(type) >= getMaxCapacity(type);
    }

    // --------- IInspectable (hérité de ABuilding) ---------

    @Override
    public void onClick() {
        super.onClick();
    }

    @Override
    public boolean upgrade() {
        boolean upgraded = super.upgrade();
        if (upgraded) {
            refreshCapacities();
        }
        return upgraded;
    }

    // ---------- UI ----------
    private Group uiRoot;
    private Image background, upgradeBg, coinIcon;
    private Label titleLabel, levelLabel, upgradeLabel, priceLabel;
    private BitmapFont levelFont, mediumBigFont, mediumFont, rowFont, blackFont;
    private Texture rowBgTex, coinTex, seedTex, wheatIconTex, carrotIconTex, waterIconTex;
    private Map<ResourceType, Texture> resourceIcons;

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
        addUpgradeButton();

        uiStage.addActor(uiRoot);
    }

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

        lightGen.dispose();
        regularGen.dispose();
        boldGen.dispose();
        extraBoldGen.dispose();
    }

    private void initTextures() {
        rowBgTex = new Texture(Gdx.files.internal("Figma/barnBg.png"));
        coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        seedTex = new Texture(Gdx.files.internal("Figma/icon/wheat_seed.png"));
        wheatIconTex = new Texture(Gdx.files.internal("Figma/icon/wheat_icon.png"));
        carrotIconTex = new Texture(Gdx.files.internal("Figma/icon/carrot_icon.png"));
        waterIconTex = new Texture(Gdx.files.internal("Figma/icon/water.png"));

        resourceIcons = new EnumMap<>(ResourceType.class);
        resourceIcons.put(ResourceType.WHEAT, wheatIconTex);
        resourceIcons.put(ResourceType.CARROT, carrotIconTex);
        resourceIcons.put(ResourceType.WHEAT_SEED, seedTex);
        resourceIcons.put(ResourceType.CARROT_SEED, seedTex);
        resourceIcons.put(ResourceType.FLOUR, wheatIconTex);
        resourceIcons.put(ResourceType.WATER, waterIconTex);
        resourceIcons.put(ResourceType.MONEY, coinTex);
    }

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
        float spacing = 60f;

        for (int i = 0; i < displayOrder.length; i++) {
            addResourceRow(displayOrder[i], firstRowY - i * spacing);
        }
    }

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

    private int getDisplayCapacity(ResourceType type) {
        int levelMultiplier = Math.max(1, level);
        return switch (type) {
            case MONEY -> 500 * levelMultiplier;
            case WATER -> 200 * levelMultiplier;
            default -> 100 * levelMultiplier;
        };
    }

    private void refreshCapacities() {
        for (ResourceType type : ResourceType.values()) {
            maxCapacities.put(type, getDisplayCapacity(type));
        }
    }

    private void addUpgradeButton() {
        Texture btnTex = new Texture(Gdx.files.internal("Figma/button/upgrade.png"));
        upgradeBg = new Image(btnTex);

        float btnScale = 0.8f;
        upgradeBg.setSize(upgradeBg.getWidth() * btnScale, upgradeBg.getHeight() * btnScale);

        float btnY = 40f;
        float btnX = (background.getWidth() - upgradeBg.getWidth()) / 2f - 5f;
        upgradeBg.setPosition(btnX, btnY);
        uiRoot.addActor(upgradeBg);

        // Texte "Améliorer"
        upgradeLabel = new Label("Améliorer", new Label.LabelStyle(mediumBigFont, Color.valueOf("5A4630")));
        upgradeLabel.pack();
        upgradeLabel.setPosition(
                btnX + 60,
                btnY + (upgradeBg.getHeight() - upgradeLabel.getHeight()) / 2f);
        uiRoot.addActor(upgradeLabel);

        // Icône pièce
        Texture coinTex = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        coinIcon = new Image(coinTex);
        float coinScale = 0.35f;
        coinIcon.setSize(coinTex.getWidth() * coinScale, coinTex.getHeight() * coinScale);
        coinIcon.setPosition(
                upgradeLabel.getX() + upgradeLabel.getWidth() + 45,
                btnY + (upgradeBg.getHeight() - coinIcon.getHeight()) / 2f);
        uiRoot.addActor(coinIcon);

        // Prix
        priceLabel = new Label(String.valueOf(getUpgradeCost()),
                new Label.LabelStyle(mediumFont, Color.valueOf("5A4630")));
        priceLabel.pack();
        priceLabel.setPosition(
                coinIcon.getX() + coinIcon.getWidth() + 10,
                btnY + (upgradeBg.getHeight() - priceLabel.getHeight()) / 2f);
        uiRoot.addActor(priceLabel);

        // Listener
        upgradeBg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                upgrade();
                priceLabel.setText(String.valueOf(getUpgradeCost()));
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

    private Image createSmallIcon(Texture texture) {
        Image img = new Image(texture);
        float ratio = (float) texture.getWidth() / texture.getHeight();
        img.setSize(SMALL_ICON_HEIGHT * ratio, SMALL_ICON_HEIGHT);
        return img;
    }
}
