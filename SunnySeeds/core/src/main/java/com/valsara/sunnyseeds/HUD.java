package com.valsara.sunnyseeds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Table;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.badlogic.gdx.utils.viewport.Viewport;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.valsara.sunnyseeds.logic.GameState;

public class HUD {

    public final Stage stage;
    private final Viewport viewport;

    private int coins;
    private int water;
    private int maxWater;
    private int level;
    private String time;

    private Label coinsLabel;
    private Label waterLabel;
    private Label levelLabel;
    private Label timeLabel;

    private Texture hudBackgroundTexture;
    private Texture coinTexture;
    private Texture waterTexture;
    private Texture houseTexture;
    private Texture clockTexture;
    private Texture pauseTexture;
    private Texture playTexture;
    private Texture fastTexture;

    private BitmapFont mediumFont;

    private final GameState gameState;

    public HUD(SpriteBatch batch, GameState gameState) {
        this.gameState = gameState;
        this.coins = 456;
        this.water = 152;
        this.maxWater = 500;
        this.level = 1;
        this.time = "14:25";

        // Viewport basé sur la taille réelle de la fenêtre => pas de scaling dégueu
        viewport = new ScreenViewport(new OrthographicCamera());
        stage = new Stage(viewport, batch);

        // === TEXTURES ===
        hudBackgroundTexture = new Texture(Gdx.files.internal("Figma/hud.png"));
        coinTexture = new Texture(Gdx.files.internal("Figma/icon/coin.png"));
        waterTexture = new Texture(Gdx.files.internal("Figma/icon/water.png"));
        houseTexture = new Texture(Gdx.files.internal("Figma/farmhouse1.png"));
        clockTexture = new Texture(Gdx.files.internal("Figma/icon/horloge.png"));

        pauseTexture = new Texture(Gdx.files.internal("Figma/button/pause.png"));
        playTexture = new Texture(Gdx.files.internal("Figma/button/lecture.png"));
        fastTexture = new Texture(Gdx.files.internal("Figma/button/avance.png"));

        hudBackgroundTexture.setFilter(Texture.TextureFilter.Linear, Texture.TextureFilter.Linear);

        Image hudBackground = new Image(new TextureRegionDrawable(new TextureRegion(hudBackgroundTexture)));

        // on la colle en haut, centrée horizontalement
        float screenWidth = Gdx.graphics.getWidth();
        float hudHeight = 50;
        float hudWidth = 600;

        // positionne le fond en haut de l'écran
        hudBackground.setSize(hudWidth, hudHeight);
        hudBackground.setPosition(
                (screenWidth - hudWidth) / 2f,
                Gdx.graphics.getHeight() - hudHeight);

        stage.addActor(hudBackground);

        // === FONT & LABELS ===
        initFonts();
        Label.LabelStyle labelStyle = new Label.LabelStyle(mediumFont, Color.WHITE);

        coinsLabel = new Label(String.valueOf(coins), labelStyle);
        waterLabel = new Label(water + "/" + maxWater, labelStyle);
        levelLabel = new Label("Lvl " + level, labelStyle);
        timeLabel = new Label(time, labelStyle);

        // Tu peux ajuster la taille per-label
        coinsLabel.setFontScale(1.0f);
        waterLabel.setFontScale(1.0f);
        levelLabel.setFontScale(1.0f);
        timeLabel.setFontScale(1.0f);

        // === ICONES ===
        // === ICONES ===
        Image coinIcon = new Image(coinTexture);
        Image waterIcon = new Image(waterTexture);
        Image houseIcon = new Image(houseTexture);
        Image clockIcon = new Image(clockTexture);
        Image pauseIcon = new Image(pauseTexture);
        Image playIcon = new Image(playTexture);
        Image fastIcon = new Image(fastTexture);

        configureTimeControls(pauseIcon, playIcon, fastIcon);

        // Position horizontale centrée, collée en haut
        float hudX = (Gdx.graphics.getWidth() - hudWidth) / 2f;
        float hudY = Gdx.graphics.getHeight() - hudHeight;

        // Création de la table
        Table table = new Table();
        table.setSize(hudWidth, hudHeight);
        table.setPosition(hudX, hudY);
        table.top().left();
        table.padTop(10f).padLeft(20f);

        // hauteur commune pour les icônes
        float h = 24f;

        float coinW = h * coinTexture.getWidth() / (float) coinTexture.getHeight();
        float waterW = h * waterTexture.getWidth() / (float) waterTexture.getHeight();
        float houseW = h * houseTexture.getWidth() / (float) houseTexture.getHeight();
        float clockW = h * clockTexture.getWidth() / (float) clockTexture.getHeight();
        float pauseW = h * pauseTexture.getWidth() / (float) pauseTexture.getHeight();
        float playW = h * playTexture.getWidth() / (float) playTexture.getHeight();
        float fastW = h * fastTexture.getWidth() / (float) fastTexture.getHeight();

        // Coins
        table.add(coinIcon).size(coinW, h).padRight(6f);
        table.add(coinsLabel).padRight(22f);

        // Eau
        table.add(waterIcon).size(waterW, h).padRight(6f);
        table.add(waterLabel).padRight(22f);

        // Maison / niveau
        table.add(houseIcon).size(houseW, h).padRight(8f);
        table.add(levelLabel).padRight(70f);

        // Horloge + heure
        table.add(clockIcon).size(clockW, h).padRight(6f);
        table.add(timeLabel).padRight(15f);

        // Boutons de contrôle du temps
        table.add(pauseIcon).size(pauseW, h).padRight(4f);
        table.add(playIcon).size(playW, h).padRight(4f);
        table.add(fastIcon).size(fastW, h);

        stage.addActor(table);
    }

    private void initFonts() {
        FreeTypeFontGenerator mediumGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Medium.ttf"));

        FreeTypeFontGenerator.FreeTypeFontParameter mediumParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
        mediumParam.size = 23;
        mediumFont = mediumGen.generateFont(mediumParam);
        mediumGen.dispose();

    }

    public void update(int coins, int water, int maxWater, int level, String time) {
        this.coins = coins;
        this.water = water;
        this.maxWater = maxWater;
        this.level = level;
        this.time = time;

        coinsLabel.setText(String.valueOf(coins));
        waterLabel.setText(water + "/" + maxWater);
        levelLabel.setText("Lvl " + level);
        timeLabel.setText(time);
    }

    public void resize(int width, int height) {
        viewport.update(width, height, true);
    }

    public void dispose() {
        stage.dispose();
        hudBackgroundTexture.dispose();
        coinTexture.dispose();
        waterTexture.dispose();
        houseTexture.dispose();
        clockTexture.dispose();
        mediumFont.dispose();
        pauseTexture.dispose();
        playTexture.dispose();
        fastTexture.dispose();
    }

    private void configureTimeControls(Image pauseIcon, Image playIcon, Image fastIcon) {
        pauseIcon.setTouchable(Touchable.enabled);
        playIcon.setTouchable(Touchable.enabled);
        fastIcon.setTouchable(Touchable.enabled);

        pauseIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                gameState.setTimeScale(0f);
            }
        });

        playIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                gameState.setTimeScale(1f);
            }
        });

        fastIcon.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                gameState.setTimeScale(10f);
            }
        });
    }
}
