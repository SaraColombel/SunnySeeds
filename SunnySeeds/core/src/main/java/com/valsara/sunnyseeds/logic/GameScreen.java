package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.Pixmap;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.utils.Align;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;

import java.util.Random;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.TextField.TextFieldStyle;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.valsara.sunnyseeds.Assets;
import com.valsara.sunnyseeds.Constants;
import com.valsara.sunnyseeds.Main;
import com.valsara.sunnyseeds.entities.ABuilding;
import com.valsara.sunnyseeds.entities.Barn;
import com.valsara.sunnyseeds.entities.FarmHouse;
import com.valsara.sunnyseeds.entities.Field;
import com.valsara.sunnyseeds.entities.ResourceType;
import com.valsara.sunnyseeds.entities.Well;
import com.valsara.sunnyseeds.entities.Plant;
import com.valsara.sunnyseeds.HUD;
import com.valsara.sunnyseeds.ui.ParametersMenu;
import java.util.Arrays;

public class GameScreen implements Screen {

    private final Assets assets;
    private final SpriteBatch batch;
    private OrthographicCamera camera;
    private final GameState gameState;
    private Stage uiStage;
    private HUD hud;
    private IntroDialog introDialog;
    private Group hempEasterOverlay;
    private Texture hempEasterTex;
    private BitmapFont hempEasterFont;
    private static final int CROP_BLOCK_WIDTH_TILES = 1;
    private static final int CROP_BLOCK_HEIGHT_TILES = 1;
    private static final int PARAMETERS_TILE_X = Constants.MAP_WIDTH - 1;
    private static final int PARAMETERS_TILE_Y = Constants.MAP_HEIGHT - 1;
    private float musicVolume = 1f;
    private float sfxVolume = 1f;
    private boolean timePaused = false;
    private final List<WindSprite> windSprites = new ArrayList<>();
    private final Random windRandom = new Random();
    private float windSpawnTimer = 0f;
    private static final float WIND_MIN_SPAWN = 0.3f;
    private static final float WIND_MAX_SPAWN = 0.8f;
    private static final float WIND_MIN_SPEED = 130f;
    private static final float WIND_MAX_SPEED = 220f;
    private static final float WIND_MIN_SCALE = 0.05f; // ajustable par la suite
    private static final float WIND_MAX_SCALE = 0.1f; // ajustable par la suite
    private static final float WIND_AREA_HEIGHT = Constants.MAP_HEIGHT * Constants.TILE_SIZE;
    // Durée visée : 30 à 90 minutes in‑game.
    // Avec TIME_SPEED = 60 (1s IRL = 1 min IG), cela donne 30 à 90 secondes
    // réelles.
    // Avec TIME_SPEED = 60 (1s IRL = 1 min IG), cela donne 30 à 90 secondes
    // réelles.
    private static final float RAIN_DURATION_MIN = 30f;
    private static final float RAIN_DURATION_MAX = 90f;
    private static final float RAIN_GAP_MIN = 600f;
    private static final float RAIN_GAP_MAX = 1800f;
    private static final float RAIN_SPAWN_RATE = 45f;
    private static final float RAIN_DROP_MIN_SPEED = 620f;
    private static final float RAIN_DROP_MAX_SPEED = 900f;
    private static final float RAIN_DROP_SCALE = 0.08f; // visuellement plus fin
    private static final float RAIN_SPLASH_SCALE = 0.1f; // moitié des précédents
    private static final float RAIN_SPLASH_AMBIENT_RATE = 14f; // splash décoratifs plus nombreux
    private static final float RAIN_SPLASH_MARGIN = Constants.TILE_SIZE * 0.5f;
    private static final float RAIN_SPLASH_MIN_Y = RAIN_SPLASH_MARGIN;
    private static final float RAIN_SPLASH_MAX_Y = Constants.MAP_HEIGHT * Constants.TILE_SIZE - RAIN_SPLASH_MARGIN;
    private static final float STORM_DURATION_MIN = 5f * 60f;
    private static final float STORM_DURATION_MAX = 12f * 60f;
    // Cooldown exprimé en secondes réelles (1s IRL = 1 min IG) pour coïncider avec
    // la durée de la pluie
    private static final float STORM_COOLDOWN_MIN = 20f;
    private static final float STORM_COOLDOWN_MAX = 50f;
    private static final float LIGHTNING_INTERVAL_MIN = 0.25f;
    private static final float LIGHTNING_INTERVAL_MAX = 0.9f;
    private static final float LIGHTNING_SCALE = 0.8f;
    private static final float LIGHTNING_FLASH_DURATION = 0.35f;
    private static final float LIGHT_FADE_SPEED = 2.5f;
    private final List<RainDrop> rainDrops = new ArrayList<>();
    private final List<RainSplash> rainSplashes = new ArrayList<>();
    private final List<Lightning> lightnings = new ArrayList<>();
    private boolean raining = false;
    private boolean storming = false;
    private float rainTimer = 0f;
    private float nextRainTimer = randRange(RAIN_GAP_MIN, RAIN_GAP_MAX);
    private float rainSpawnAccumulator = 0f;
    private float stormTimer = 0f;
    private float stormCooldown = randRange(STORM_COOLDOWN_MIN, STORM_COOLDOWN_MAX);
    private float lightningTimer = 0f;
    private float splashSpawnAccumulator = 0f;
    private float displayedLight = 1f;
    private float lightningFlashTimer = 0f;
    private Texture whitePixel;
    private static Texture hempDialogBgTex;


    public GameScreen(Main game, Assets assets) {
        this.assets = assets;

        this.batch = game.getBatch();
        this.gameState = new GameState(this);
        this.gameState.setAssets(assets);
        this.gameState.setSfxVolume(sfxVolume);
        createWhitePixel();
    }

    @Override
    public void render(float delta) {
        // gameState.update(delta);
        handleInput();
        gameState.update(delta);
        updateWeather(delta);
        updateWind(delta);
        updateLightningFlash(delta);
        Barn barn = gameState.getBarn();
        hud.update(
                barn.getQuantity(ResourceType.MONEY),
                barn.getQuantity(ResourceType.WATER),
                barn.getMaxCapacity(ResourceType.WATER),
                gameState.getFarmLevel(),
                gameState.getFormattedTime());

        float gameTime = gameState.getGameTime();

        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        camera.update();
        batch.setProjectionMatrix(camera.combined);
        float targetLight = getWorldLightMultiplier() * getWeatherLightMultiplier();
        float lerpFactor = 1f - (float) Math.exp(-LIGHT_FADE_SPEED * delta);
        displayedLight = MathUtils.lerp(displayedLight, targetLight, lerpFactor);
        batch.setColor(displayedLight, displayedLight, displayedLight, 1f);

        batch.begin();

        for (int y = 0; y < Constants.MAP_HEIGHT; y++) {
            for (int x = 0; x < Constants.MAP_WIDTH; x++) {
                batch.draw(assets.grassTexture, x * Constants.TILE_SIZE, y * Constants.TILE_SIZE, Constants.TILE_SIZE,
                        Constants.TILE_SIZE);
            }
        }

        for (Field[] column : gameState.getFields()) {
            for (Field field : column) {
                if (field == null)
                    continue;

                Texture tex = switch (field.getState()) {
                    case WET -> assets.field_wetTexture;
                    default -> assets.field_dryTexture;
                };

                drawScaledByHeight(
                        tex,
                        field.getTileHeight(),
                        field.getTileX(),
                        field.getTileY());
                renderFieldCrops(field, gameTime);

                if (field.canHarvest() && assets.indicatorHarvestTexture != null) {
                    drawIndicatorAbove(field, assets.indicatorHarvestTexture, 6f, gameTime);
                }
            }
        }

        Texture millTex = gameState.getFarmLevel() >= 2 ? assets.millTexture : assets.millRuinTexture;
        drawScaledByHeight(millTex, 3, 5, 11);
        drawScaledByHeight(assets.barnTexture, 4, 20, 11);
        boolean upgradedFarm = gameState.getFarmLevel() >= 2;
        Texture farmHouseTex = upgradedFarm ? assets.farmHouseLevel2Texture : assets.farmHouseTexture;
        int farmHouseTilesHigh = upgradedFarm ? 4 : 3;
        drawScaledByHeight(farmHouseTex, farmHouseTilesHigh, 13, 12);
        drawScaledByHeight(assets.wellTexture, 3, 16, 5);
        drawScaledByHeight(assets.silo_waterTexture, 3, 25, 12);
        drawScaledByHeight(assets.silo_wheatTexture, 3, 25, 11);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 1f, 8f, 1,
                1, 0.0f);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 5f, 15f,
                1,
                1, 0.6f);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 2f, 2f, 1,
                1, 1.2f);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 28f, 13f,
                1,
                1, 1.8f);

        drawAnimatedDecor(assets.flowerOrangeAnimation, new TextureRegion(assets.flower_orangeTexture), gameTime, 6f,
                5f, 1,
                1, 0.2f);
        drawAnimatedDecor(assets.flowerOrangeAnimation, new TextureRegion(assets.flower_orangeTexture), gameTime, 3f,
                12f,
                1,
                1, 0.8f);
        drawAnimatedDecor(assets.flowerOrangeAnimation, new TextureRegion(assets.flower_orangeTexture), gameTime, 18f,
                11f, 1,
                1, 1.4f);
        drawAnimatedDecor(assets.flowerOrangeAnimation, new TextureRegion(assets.flower_orangeTexture), gameTime, 28f,
                4f,
                1,
                1, 2f);

        drawAnimatedDecor(assets.flowerYellowAnimation, new TextureRegion(assets.flower_yellowTexture), gameTime, 4f,
                2f, 1,
                1, 0.4f);
        drawAnimatedDecor(assets.flowerYellowAnimation, new TextureRegion(assets.flower_yellowTexture), gameTime, 12f,
                13f,
                1,
                1, 1.0f);
        drawAnimatedDecor(assets.flowerYellowAnimation, new TextureRegion(assets.flower_yellowTexture), gameTime, 6f,
                3f, 1,
                1, 1.6f);
        drawAnimatedDecor(assets.flowerYellowAnimation, new TextureRegion(assets.flower_yellowTexture), gameTime, 27f,
                9f,
                1,
                1, 2.2f);

        drawAnimatedDecor(assets.flowerYellow2Animation, new TextureRegion(assets.flower_yellow2Texture), gameTime, 5f,
                7f, 1,
                1, 0.5f);
        drawAnimatedDecor(assets.flowerYellow2Animation, new TextureRegion(assets.flower_yellow2Texture), gameTime, 14f,
                10f,
                1,
                1, 1.1f);
        drawAnimatedDecor(assets.flowerYellow2Animation, new TextureRegion(assets.flower_yellow2Texture), gameTime, 4f,
                4f, 1,
                1, 1.7f);
        drawAnimatedDecor(assets.flowerYellow2Animation, new TextureRegion(assets.flower_yellow2Texture), gameTime, 26f,
                10f,
                1,
                1, 2.3f);

        drawScaledByHeight(assets.rockbig2Texture, 2, 4, 5);
        drawScaledByHeight(assets.treeTexture, 3, 3, 14);
        drawScaledByHeight(assets.treeTexture, 4, 17, 13);
        drawScaledByHeight(assets.tree2Texture, 5, 2, 4);
        drawScaledByHeight(assets.rockbig1Texture, 2, 28, 2);
        drawScaledByHeight(assets.bush1Texture, 2, 28, 6);
        drawScaledByHeight(assets.bushpotTexture, 1, 12, 12);
        drawScaledByHeight(assets.parameters, 1, PARAMETERS_TILE_X, PARAMETERS_TILE_Y);
        Well well = gameState.getWell();
        if (well != null
                && assets.indicatorWellTexture != null
                && well.getCurrentWater() >= well.getMaxWater()) {
            drawIndicatorAbove(well, assets.indicatorWellTexture, 8f, gameTime);
        }
        if (assets.indicatorFlourTexture != null && gameState.getMill() != null
                && gameState.getMill().hasCollectibleFlour()) {
            drawIndicatorAbove(gameState.getMill(), assets.indicatorFlourTexture, 8f, gameTime);
        }
        drawWeatherSprites(delta);
        drawWindSprites(delta);
        if (lightningFlashTimer > 0f && whitePixel != null) {
            float flashAlpha = MathUtils.clamp(lightningFlashTimer / LIGHTNING_FLASH_DURATION, 0f, 1f);
            flashAlpha *= flashAlpha; // fade quicker at the end
            Color previous = batch.getColor();
            batch.setColor(1f, 1f, 1f, flashAlpha * 0.85f);
            batch.draw(whitePixel, 0f, 0f,
                    Constants.MAP_WIDTH * Constants.TILE_SIZE,
                    Constants.MAP_HEIGHT * Constants.TILE_SIZE);
            batch.setColor(previous);
        }

        batch.end();
        batch.setColor(Color.WHITE);
        hud.stage.act(delta);
        hud.stage.draw();

        if (introDialog != null) {
            introDialog.update(delta);
            if (!introDialog.isActive()) {
                introDialog = null;
            }
        }
        uiStage.act(delta);
        uiStage.draw();
    }

    private void handleInput() {
        if (introDialog != null && introDialog.handleInput()) {
            return;
        }
        handleSpacePause();
        if (Gdx.input.justTouched()) {
            playClickSound();

            Vector2 stageCoords = uiStage.screenToStageCoordinates(
                    new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            Actor hit = uiStage.hit(stageCoords.x, stageCoords.y, true);
            if (hit != null) {
                // Clique sur l'interface
                // On laisse les ClickListener de Scene2D faire leur boulot
                return;
            }
            // Clique sur la map
            Vector3 worldPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(worldPos);

            int tileX = (int) (worldPos.x / Constants.TILE_SIZE);
            int tileY = (int) (worldPos.y / Constants.TILE_SIZE);

            ABuilding previousSelection = gameState.getSelectedBuilding();
            ABuilding targetBuilding = gameState.getBuildingAt(tileX, tileY);

            if (previousSelection instanceof FarmHouse && targetBuilding != previousSelection) {
                gameState.clearSelectedBuilding();
                uiStage.clear();
                gameState.onHouseClosed();
                return;
            }

            if (gameState.isHempPlantTile(tileX, tileY)) {
                boolean planted = gameState.plantHempOnFirstAvailableField();
                System.out.println(planted ? "[Hemp] Champ planté sur la première parcelle disponible."
                        : "[Hemp] Aucun champ disponible pour planter.");
                return;
            }

            if (gameState.isHempSellTile(tileX, tileY)) {
                int coins = gameState.sellHempStock();
                if (coins > 0) {
                    System.out.println("[Hemp] Vente de chanvre : +" + coins + " pièces.");
                } else if (coins == -1) {
                    System.out.println("[Hemp] Vente de chanvre : la capacité de pièces est pleine, aucune pièce ajoutée.");
                } else {
                    System.out.println("[Hemp] Aucun chanvre à vendre.");
                }
                if (coins != 0 && !gameState.isHempEasterShown()) {
                    gameState.setHempEasterShown(true);
                    showHempEasterOverlay();
                    gameState.saveToFile();
                }
                return;
            }

            if (gameState.isParametersTile(tileX, tileY)) {
                uiStage.clear();
                openParametersMenu();
                return;
            }

            gameState.selectBuildingAt(tileX, tileY);

            ABuilding selected = gameState.getSelectedBuilding();
            uiStage.clear();

            playSelectionSound(selected);
            if (selected != null) {
                selected.renderUI(uiStage);
                System.out.println("Clicked on: " + selected.getName()
                        + " at tiles (" + tileX + ", " + tileY + ")");
            } else {
                System.out.println("Clicked on empty tile (" + tileX + ", " + tileY + ")");
            }
        }
    }

    private void openParametersMenu() {
        ParametersMenu.show(uiStage, this, gameState);
    }

    public void onHouseClosed() {
        if (introDialog != null) {
            introDialog.advanceAfterSeedsIfNeeded();
        }
    }

    public void onFieldWatered() {
        if (introDialog != null) {
            introDialog.onFieldWatered();
        }
    }

    public void onFieldPlanted() {
        if (introDialog != null) {
            introDialog.onFieldPlanted();
        }
    }

    public void onTimeScaleChanged(float newScale) {
        if (introDialog != null) {
            introDialog.onTimeScaleChanged(newScale);
        }
    }

    private void handleSpacePause() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (timePaused) {
                gameState.setTimeScale(1f);
                timePaused = false;
            } else {
                gameState.setTimeScale(0f);
                timePaused = true;
            }
        }
    }

    private void playClickSound() {
        if (assets.clickSound != null) {
            assets.clickSound.play();
        }
    }

    private void warmUpClickSound() {
        if (assets.clickSound != null) {
            long id = assets.clickSound.play(0f);
            assets.clickSound.stop(id);
        }
    }

    private void startAmbientMusic() {
        if (assets.ambientMusic != null) {
            assets.ambientMusic.setLooping(true);
            assets.ambientMusic.setVolume(musicVolume);
            if (!assets.ambientMusic.isPlaying()) {
                assets.ambientMusic.play();
            }
        }
    }

    private void playSelectionSound(ABuilding building) {
        if (building == null) {
            return;
        }
        if (building instanceof Barn) {
            if (assets.barnSelectSound != null) {
                assets.barnSelectSound.play(sfxVolume);
            }
        } else if (building instanceof FarmHouse) {
            if (assets.homeSelectSound != null) {
                assets.homeSelectSound.play(sfxVolume);
            }
        } else if (building instanceof Well) {
            if (assets.wellSelectSound != null) {
                assets.wellSelectSound.play(sfxVolume);
            }
        }
    }

    private float getWorldLightMultiplier() {
        return gameState.isDayTime() ? 1f : 0.65f;
    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
        hud.resize(width, height);
        uiStage.getViewport().update(width, height, true);
    }

    @Override
    public void show() {
        camera = new OrthographicCamera();
        camera.setToOrtho(false,
                Constants.MAP_WIDTH * Constants.TILE_SIZE,
                Constants.MAP_HEIGHT * Constants.TILE_SIZE);

        hud = new HUD(batch, gameState);

        uiStage = new Stage(new ScreenViewport());
        if (!gameState.isTutorialCompleted()) {
            introDialog = new IntroDialog(uiStage, assets, gameState);
        } else {
            introDialog = null;
        }

        InputMultiplexer multiplexer = new InputMultiplexer();
        multiplexer.addProcessor(hud.stage);
        multiplexer.addProcessor(uiStage);
        Gdx.input.setInputProcessor(multiplexer);
        warmUpClickSound();
        startAmbientMusic();
    }

    @Override
    public void hide() {
    }

    @Override
    public void pause() {
    }

    @Override
    public void resume() {
    }

    @Override
    public void dispose() {
        uiStage.dispose();
        hud.dispose();
        if (assets.ambientMusic != null && assets.ambientMusic.isPlaying()) {
            assets.ambientMusic.stop();
        }
        if (hempEasterFont != null) {
            hempEasterFont.dispose();
        }
        if (hempEasterTex != null) {
            hempEasterTex.dispose();
        }
        if (whitePixel != null) {
            whitePixel.dispose();
        }
    }

    public void setMusicVolume(float volume) {
        this.musicVolume = clamp01(volume);
        if (assets.ambientMusic != null) {
            assets.ambientMusic.setVolume(this.musicVolume);
        }
    }

    public void setSfxVolume(float volume) {
        this.sfxVolume = clamp01(volume);
        gameState.setSfxVolume(this.sfxVolume);
    }

    public float getMusicVolume() {
        return musicVolume;
    }

    public float getSfxVolume() {
        return sfxVolume;
    }

    public boolean loadFromSave() {
        return gameState.loadFromFile();
    }

    private void drawScaledByHeight(Texture tex, int tilesHigh, int tileX, int tileY) {
        int w = tex.getWidth();
        int h = tex.getHeight();
        float scale = (tilesHigh * Constants.TILE_SIZE) / (float) h;
        float drawW = w * scale;
        float drawH = h * scale;

        batch.draw(tex, tileX * Constants.TILE_SIZE, tileY * Constants.TILE_SIZE, drawW, drawH);
    }

    private void drawAnimatedDecor(Animation<TextureRegion> animation, TextureRegion idleFrame, float gameTime,
            float tileX, float tileY, float widthTiles, float heightTiles, float animationOffset) {

        float cycleDuration = 5f; // toutes les 5s
        float wiggleDuration = 1f; // 1s d’animation

        float adjustedTime = gameTime + animationOffset;
        float timeInCycle = (adjustedTime % cycleDuration + cycleDuration) % cycleDuration;
        boolean wiggle = timeInCycle < wiggleDuration;

        float drawWidth = widthTiles * Constants.TILE_SIZE;
        float drawHeight = heightTiles * Constants.TILE_SIZE;

        TextureRegion frame = wiggle
                ? animation.getKeyFrame(timeInCycle, true)
                : idleFrame;

        batch.draw(frame, tileX * Constants.TILE_SIZE, tileY * Constants.TILE_SIZE, drawWidth, drawHeight);
    }

    private void showHempEasterOverlay() {
        if (uiStage == null) {
            return;
        }
        if (hempDialogBgTex == null) {
            hempDialogBgTex = new Texture(Gdx.files.internal("Figma/tooltip.png"));
        }
        if (hempEasterTex == null) {
            hempEasterTex = new Texture(Gdx.files.internal("farmer_hemp.png"));
        }
        if (hempEasterFont == null) {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = 22;
            hempEasterFont = gen.generateFont(param);
            gen.dispose();
        }

        if (hempEasterOverlay != null) {
            hempEasterOverlay.remove();
        }

        Image farmerImg = new Image(new TextureRegionDrawable(new TextureRegion(hempEasterTex)));
        float farmerScale = 0.595f; // -15% vs 0.7f
        farmerImg.setSize(farmerImg.getWidth() * farmerScale, farmerImg.getHeight() * farmerScale);
        float centerX = uiStage.getViewport().getWorldWidth() / 2f;
        float startY = uiStage.getViewport().getWorldHeight() * 0.18f;
        farmerImg.setPosition(
                centerX - farmerImg.getWidth() / 2f,
                startY + 80f);

        Label text = new Label(
                "Un nouveau business florissant !",
                new Label.LabelStyle(hempEasterFont, Color.valueOf("5A4630")));
        text.setWrap(true);
        text.setAlignment(Align.center);
        float labelWidth = farmerImg.getWidth();
        text.setWidth(labelWidth);
        text.setHeight(text.getPrefHeight());
        text.setPosition(
                centerX - labelWidth / 2f,
                farmerImg.getY() - text.getHeight() - 20f);

        hempEasterOverlay = new Group();
        hempEasterOverlay.setTouchable(Touchable.enabled);
        hempEasterOverlay.addActor(farmerImg);
        hempEasterOverlay.addActor(text);
        hempEasterOverlay.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hempEasterOverlay.remove();
            }
        });
        farmerImg.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hempEasterOverlay.remove();
            }
        });
        text.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                hempEasterOverlay.remove();
            }
        });

        uiStage.addActor(hempEasterOverlay);
    }

    private void renderFieldCrops(Field field, float gameTime) {
        Plant plant = field.getCurrentPlant();
        if (plant == null) {
            return;
        }
        ResourceType produceType = plant.getProduceType();
        int stage = determineStage(plant.getStage());
        Animation<TextureRegion> animation = getCropAnimationForStage(produceType, stage);
        TextureRegion idleFrame = getCropIdleFrameForStage(produceType, stage);
        if (animation == null || idleFrame == null) {
            return;
        }

        int fieldWidth = field.getTileWidth();
        int fieldHeight = field.getTileHeight();
        int blocksPerRow = Math.max(1, fieldWidth / CROP_BLOCK_WIDTH_TILES);
        int rows = Math.max(1, fieldHeight / CROP_BLOCK_HEIGHT_TILES);
        float offsetX = (fieldWidth - blocksPerRow * CROP_BLOCK_WIDTH_TILES) / 2f;
        float offsetY = (fieldHeight - rows * CROP_BLOCK_HEIGHT_TILES) / 2f;

        for (int row = 0; row < rows; row++) {
            for (int col = 0; col < blocksPerRow; col++) {
                float tileX = field.getTileX() + offsetX + col * CROP_BLOCK_WIDTH_TILES;
                float tileY = field.getTileY() + offsetY + row * CROP_BLOCK_HEIGHT_TILES;
                float animationOffset = col * 0.35f;
                drawAnimatedDecor(animation, idleFrame, gameTime, tileX, tileY,
                        CROP_BLOCK_WIDTH_TILES, CROP_BLOCK_HEIGHT_TILES, animationOffset);
            }
        }
    }

    private int determineStage(Plant.PlantState plantState) {
        return switch (plantState) {
            case READY -> 3;
            case GROWING -> 2;
            default -> 1;
        };
    }

    private Animation<TextureRegion> getCropAnimationForStage(ResourceType type, int stage) {
        return switch (type) {
            case WHEAT -> switch (stage) {
                case 1 -> assets.wheatStage1Animation;
                case 2 -> assets.wheatStage2Animation;
                default -> assets.wheatStage3Animation;
            };
            case CARROT -> switch (stage) {
                case 1 -> assets.carrotStage1Animation;
                case 2 -> assets.carrotStage2Animation;
                default -> assets.carrotStage3Animation;
            };
            case HEMP -> switch (stage) {
                case 1 -> assets.hempStage1Animation;
                case 2 -> assets.hempStage2Animation;
                default -> assets.hempStage3Animation;
            };
            default -> null;
        };
    }

    private TextureRegion getCropIdleFrameForStage(ResourceType type, int stage) {
        return switch (type) {
            case WHEAT -> switch (stage) {
                case 1 -> assets.wheatStage1Idle;
                case 2 -> assets.wheatStage2Idle;
                default -> assets.wheatStage3Idle;
            };
            case CARROT -> switch (stage) {
                case 1 -> assets.carrotStage1Idle;
                case 2 -> assets.carrotStage2Idle;
                default -> assets.carrotStage3Idle;
            };
            case HEMP -> switch (stage) {
                case 1 -> assets.hempStage1Idle;
                case 2 -> assets.hempStage2Idle;
                default -> assets.hempStage3Idle;
            };
            default -> null;
        };
    }

    // ---------- Météo ----------
    private void updateWeather(float delta) {
        float scaledDelta = delta * gameState.getTimeScale();
        if (scaledDelta <= 0f) {
            return;
        }

        if (raining) {
            rainTimer -= scaledDelta;
            handleStormLogic(scaledDelta);
            spawnRainDrops(scaledDelta);
            spawnAmbientSplashes(scaledDelta);
            gameState.applyRainWater(scaledDelta);
            if (rainTimer <= 0f) {
                stopRain();
            }
        } else {
            nextRainTimer -= scaledDelta;
            if (nextRainTimer <= 0f) {
                startRain();
            }
        }

        updateRainDrops(scaledDelta);
        updateRainSplashes(scaledDelta);
        updateLightnings(scaledDelta);
    }

    private void startRain() {
        raining = true;
        storming = false;
        rainTimer = randRange(RAIN_DURATION_MIN, RAIN_DURATION_MAX);
        rainSpawnAccumulator = 0f;
        stormCooldown = randRange(STORM_COOLDOWN_MIN, STORM_COOLDOWN_MAX);
    }

    private void stopRain() {
        raining = false;
        storming = false;
        rainTimer = 0f;
        stormTimer = 0f;
        lightningTimer = 0f;
        nextRainTimer = randRange(RAIN_GAP_MIN, RAIN_GAP_MAX);
    }

    private void handleStormLogic(float delta) {
        if (storming) {
            stormTimer -= delta;
            lightningTimer -= delta;
            if (lightningTimer <= 0f) {
                spawnLightning();
                lightningTimer = randRange(LIGHTNING_INTERVAL_MIN, LIGHTNING_INTERVAL_MAX);
            }
            if (stormTimer <= 0f) {
                storming = false;
                stormCooldown = randRange(STORM_COOLDOWN_MIN, STORM_COOLDOWN_MAX);
            }
        } else {
            stormCooldown -= delta;
            if (stormCooldown <= 0f) {
                startStorm();
            }
        }
    }

    private void startStorm() {
        storming = true;
        stormTimer = randRange(STORM_DURATION_MIN, STORM_DURATION_MAX);
        lightningTimer = 0f;
        playStormSound();
    }

    private void spawnRainDrops(float delta) {
        if (!raining || assets.rainDropRegion == null) {
            return;
        }
        float spawnRate = RAIN_SPAWN_RATE * (storming ? 1.4f : 1f);
        rainSpawnAccumulator += spawnRate * delta;
        while (rainSpawnAccumulator >= 1f) {
            rainSpawnAccumulator -= 1f;
            float x = randRange(0f, Constants.MAP_WIDTH * Constants.TILE_SIZE);
            float y = Constants.MAP_HEIGHT * Constants.TILE_SIZE + randRange(20f, 140f);
            float impactY = randRange(RAIN_SPLASH_MIN_Y, RAIN_SPLASH_MAX_Y);
            float speedY = randRange(RAIN_DROP_MIN_SPEED, RAIN_DROP_MAX_SPEED);
            float speedX = -randRange(140f, 240f);
            rainDrops.add(new RainDrop(x, y, speedX, speedY, impactY));
        }
    }

    private void updateRainDrops(float delta) {
        Iterator<RainDrop> it = rainDrops.iterator();
        while (it.hasNext()) {
            RainDrop drop = it.next();
            drop.update(delta);
            if (drop.y <= drop.impactY) {
                spawnSplash(drop.x, drop.impactY);
                it.remove();
            }
        }
    }

    private void updateRainSplashes(float delta) {
        Iterator<RainSplash> it = rainSplashes.iterator();
        while (it.hasNext()) {
            RainSplash splash = it.next();
            splash.update(delta);
            if (splash.isFinished()) {
                it.remove();
            }
        }
    }

    private void updateLightnings(float delta) {
        Iterator<Lightning> it = lightnings.iterator();
        while (it.hasNext()) {
            Lightning lightning = it.next();
            lightning.update(delta);
            if (lightning.isFinished()) {
                it.remove();
            }
        }
    }

    private void updateLightningFlash(float delta) {
        lightningFlashTimer = Math.max(0f, lightningFlashTimer - delta);
    }

    private void triggerLightningFlash() {
        lightningFlashTimer = LIGHTNING_FLASH_DURATION;
    }

    private void spawnSplash(float x, float y) {
        if (assets.rainSplashAnimation != null) {
            rainSplashes.add(new RainSplash(x, y));
        }
    }

    private void spawnAmbientSplashes(float delta) {
        if (!raining || assets.rainSplashAnimation == null) {
            return;
        }
        splashSpawnAccumulator += delta * RAIN_SPLASH_AMBIENT_RATE;
        while (splashSpawnAccumulator >= 1f) {
            splashSpawnAccumulator -= 1f;
            float x = randRange(0f, Constants.MAP_WIDTH * Constants.TILE_SIZE);
            float y = randRange(RAIN_SPLASH_MIN_Y, RAIN_SPLASH_MAX_Y);
            rainSplashes.add(new RainSplash(x, y));
        }
    }

    private void spawnLightning() {
        boolean hasAnimation = assets.lightningAnimation != null;
        if (hasAnimation) {
            float x = randRange(0f, Constants.MAP_WIDTH * Constants.TILE_SIZE - Constants.TILE_SIZE);
            float y = randRange(Constants.MAP_HEIGHT * Constants.TILE_SIZE * 0.4f,
                    Constants.MAP_HEIGHT * Constants.TILE_SIZE * 0.9f);
            lightnings.add(new Lightning(x, y));
        }
        triggerLightningFlash();
        playStormSound();
    }

    private void playStormSound() {
        if (storming) {
            if (windRandom.nextBoolean() && assets.storm1Sound != null) {
                assets.storm1Sound.play(sfxVolume);
            } else if (assets.storm2Sound != null) {
                assets.storm2Sound.play(sfxVolume);
            }
        }
    }

    private float getWeatherLightMultiplier() {
        if (storming) {
            return 0.8f;
        }
        if (raining) {
            return 0.9f;
        }
        return 1f;
    }

    private void drawWeatherSprites(float delta) {
        if (!raining && rainDrops.isEmpty() && rainSplashes.isEmpty() && lightnings.isEmpty()) {
            return;
        }
        for (RainDrop drop : rainDrops) {
            TextureRegion region = assets.rainDropRegion;
            if (region == null) {
                continue;
            }
            float w = region.getRegionWidth() * RAIN_DROP_SCALE;
            float h = region.getRegionHeight() * RAIN_DROP_SCALE;
            batch.draw(region, drop.x, drop.y, w / 2f, h / 2f, w, h, 1f, 1f, drop.angleDeg);
        }
        for (RainSplash splash : rainSplashes) {
            TextureRegion frame = assets.rainSplashAnimation.getKeyFrame(splash.stateTime, false);
            float w = frame.getRegionWidth() * RAIN_SPLASH_SCALE;
            float h = frame.getRegionHeight() * RAIN_SPLASH_SCALE;
            batch.draw(frame, splash.x - w / 2f, splash.y, w, h);
        }
        for (Lightning lightning : lightnings) {
            Animation<TextureRegion> anim = assets.lightningAnimation;
            if (anim == null) {
                continue;
            }
            TextureRegion frame = anim.getKeyFrame(lightning.stateTime, false);
            float w = frame.getRegionWidth() * lightning.scale;
            float h = frame.getRegionHeight() * lightning.scale;
            batch.draw(frame, lightning.x, lightning.y, w, h);
        }
    }

    private static class RainDrop {
        float x;
        float y;
        final float impactY;
        final float speedX;
        final float speedY;
        final float angleDeg;

        RainDrop(float x, float y, float speedX, float speedY, float impactY) {
            this.x = x;
            this.y = y;
            this.speedX = speedX;
            this.speedY = speedY;
            this.impactY = impactY;
            this.angleDeg = MathUtils.atan2(-speedY, speedX) * MathUtils.radiansToDegrees + 90f; 
        }

        void update(float delta) {
            x += speedX * delta;
            y -= speedY * delta;
        }
    }

    private class RainSplash {
        final float x;
        final float y;
        final float duration;
        float stateTime = 0f;

        RainSplash(float x, float y) {
            this.x = x;
            this.y = y;
            this.duration = assets.rainSplashAnimation != null ? assets.rainSplashAnimation.getAnimationDuration() : 0f;
        }

        void update(float delta) {
            stateTime += delta;
        }

        boolean isFinished() {
            return assets.rainSplashAnimation == null || stateTime >= duration;
        }
    }

    private class Lightning {
        final float x;
        final float y;
        final float duration;
        final float scale;
        float stateTime = 0f;

        Lightning(float x, float y) {
            this.x = x;
            this.y = y;
            this.duration = assets.lightningAnimation != null ? assets.lightningAnimation.getAnimationDuration() : 0f;
            this.scale = LIGHTNING_SCALE;
        }

        void update(float delta) {
            stateTime += delta;
        }

        boolean isFinished() {
            return assets.lightningAnimation == null || stateTime >= duration;
        }
    }

    // ---------- Effets de vent (feuilles) ----------
    private void updateWind(float delta) {
        float scaledDelta = delta * gameState.getTimeScale();
        if (scaledDelta <= 0f) {
            return;
        }

        windSpawnTimer -= scaledDelta;
        while (windSpawnTimer <= 0f) {
            spawnWindSprite();
            windSpawnTimer += randRange(WIND_MIN_SPAWN, WIND_MAX_SPAWN);
        }

        Iterator<WindSprite> it = windSprites.iterator();
        while (it.hasNext()) {
            WindSprite sprite = it.next();
            sprite.update(scaledDelta);
            if (sprite.isOffscreen()) {
                it.remove();
            }
        }
    }

    private void drawWindSprites(float delta) {
        for (WindSprite sprite : windSprites) {
            sprite.draw(batch);
        }
    }

    private void spawnWindSprite() {
        TextureRegion region = assets.leafRegions[windRandom.nextInt(assets.leafRegions.length)];

        float scale = randRange(WIND_MIN_SCALE, WIND_MAX_SCALE);
        float speed = randRange(WIND_MIN_SPEED, WIND_MAX_SPEED * 1.1f);
        speed *= -1f; // droite -> gauche

        float vy = randRange(-1f, 1f);
        float freqY = randRange(0.8f, 1.2f);
        float ampY = randRange(0.6f, 1.6f);
        float freqRot = randRange(1.6f, 2.8f);
        float baseAngular = randRange(45f, 65f);
        float extraAngular = randRange(70f, 130f);

        float visibleMaxX = Constants.MAP_WIDTH * Constants.TILE_SIZE + region.getRegionWidth() * scale;
        // Démarre juste à la limite de la zone de vie pour éviter l'élimination
        // immédiate
        // Démarre juste à la limite de la zone de vie pour éviter l'élimination
        // immédiate
        float startX = visibleMaxX;
        float startY = randRange(0f, WIND_AREA_HEIGHT - region.getRegionHeight() * scale);

        windSprites.add(new WindSprite(region, startX, startY, speed, vy, freqY, ampY, freqRot, baseAngular,
                extraAngular, scale));
    }

    private void drawIndicatorAbove(ABuilding building, Texture tex, float offsetY, float time) {
        if (building == null || tex == null) {
            return;
        }
        float tileSize = Constants.TILE_SIZE;
        float worldX = building.getTileX() * tileSize;
        float worldY = building.getTileY() * tileSize;
        float width = building.getTileWidth() * tileSize;
        float height = building.getTileHeight() * tileSize;

        float targetHeight = tileSize * 0.8f;
        float scale = targetHeight / tex.getHeight();
        float w = tex.getWidth() * scale;
        float h = tex.getHeight() * scale;

        float drawX = worldX + (width - w) / 2f;
        float bounce = MathUtils.sin(time * 2f) * tileSize * 0.12f;
        float drawY = worldY + height + offsetY + bounce;

        batch.draw(tex, drawX, drawY, w, h);
    }

    private void createWhitePixel() {
        Pixmap pixmap = new Pixmap(1, 1, Pixmap.Format.RGBA8888);
        pixmap.setColor(Color.WHITE);
        pixmap.fill();
        whitePixel = new Texture(pixmap);
        pixmap.dispose();
    }

    private float randRange(float min, float max) {
        return min + (float) Math.random() * (max - min);
    }

    private float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
    }

    // ---------- Dialogue d'introduction ----------
    private class IntroDialog {
        private static final float INITIAL_DISPLAY_DELAY = 0.6f;
        private final Stage stage;
        private final Image background;
        private final Label textLabel;
        private final List<String> messages;
        private int currentIndex = 0;
        private boolean active = true;
        private boolean visible = true;
        private boolean hasWateredField = false;
        private boolean pendingWaterAdvance = false;
        private boolean hasPlantedField = false;
        private boolean pendingPlantAdvance = false;
        private boolean hasAcceleratedTime = false;
        private boolean pendingAccelerateAdvance = false;
        private boolean harvestReady = false;
        private final BitmapFont textFont;
        private final GameState gameState;
        private boolean awaitingInitialDisplay = true;
        private float initialDelayTimer = INITIAL_DISPLAY_DELAY;

        IntroDialog(Stage stage, Assets assets, GameState gameState) {
            this.stage = stage;
            this.gameState = gameState;

            Texture bgTex = new Texture(Gdx.files.internal("Figma/tooltip.png"));
            background = new Image(new TextureRegionDrawable(new TextureRegion(bgTex)));
            float scale = 0.5f;
            background.setSize(bgTex.getWidth() * scale, bgTex.getHeight() * scale);
            background.setPosition(
                    (stage.getViewport().getWorldWidth() - background.getWidth()) / 2f,
                    20f);
            stage.addActor(background);

            textFont = createFont();
            textLabel = new Label("", new Label.LabelStyle(textFont, Color.valueOf("5A4630")));
            textLabel.setWrap(true);
            textLabel.setAlignment(Align.topLeft);
            float padding = 30f;
            float textHeight = background.getHeight() - padding * 2f - 60f;
            textLabel.setSize(background.getWidth() - padding * 2f - 275f, textHeight);
            textLabel.setPosition(background.getX() + padding + 275f, background.getY() + padding - 50f);
            stage.addActor(textLabel);

            TextFieldStyle fieldStyle = new TextFieldStyle();
            fieldStyle.font = textFont;
            fieldStyle.fontColor = Color.valueOf("5A4630");

            messages = Arrays.asList(
                    "Bienvenue à SunnySeeds ! \nTon grand-père t’a laissé sa ferme, un endroit calme où tout peut recommencer. Prends soin de tes terres, plante, arrose, récolte. . .",
                    "Clique sur ta maison pour accéder à la boutique, et achète des graines de blé. Elles te serviront pour démarrer tes cultures.",
                    "Super ! \nMaintenant, il faut arroser la terre pour pouvoir planter tes graines. Utilise le puit pour remplir ta réserve d'eau, puis arrose un champ.",
                    "Parfait ! Ton champ étant bien arrosé, séléctionne le en cliquant dessus puis choisis les graines que tu as acheté pour les planter.",
                    "Tu peux accélerer le temps en cliquant sur le bouton en haut à droite, à côté de l'horloge.\nAppuie sur la barre espace pour mettre en pause.",
                    "Ton blé est prêt ! Récolte-le en cliquant sur le champ, puis vends-le à la ferme pour gagner de l'argent. Tu peux voir tes stocks dans la grange.",
                    "Avec l'argent gagné, tu pourras acheter des graines plus variées, améliorer ta ferme, et bien plus encore.",
                    "Tu es maintenant prêt à commencer ta nouvelle vie de fermier ! Bonne chance et amuse-toi bien !");
            showCurrentMessage();
            hideDialogActors();
        }

        private BitmapFont createFont() {
            FreeTypeFontGenerator gen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));
            FreeTypeFontGenerator.FreeTypeFontParameter param = new FreeTypeFontGenerator.FreeTypeFontParameter();
            param.size = 22;
            BitmapFont font = gen.generateFont(param);
            gen.dispose();
            return font;
        }

        void update(float delta) {
            if (!active) {
                return;
            }
            if (awaitingInitialDisplay) {
                initialDelayTimer -= delta;
                if (initialDelayTimer <= 0f) {
                    awaitingInitialDisplay = false;
                    showDialogActors();
                } else {
                    return;
                }
            }
            if (pendingWaterAdvance && hasWateredField && canShowProgressDialog()) {
                pendingWaterAdvance = false;
                nextDialog();
                return;
            }
            if (pendingPlantAdvance && hasPlantedField && canShowProgressDialog()) {
                pendingPlantAdvance = false;
                nextDialog();
                return;
            }
            if (!harvestReady && hasAcceleratedTime && isHarvestReady()) {
                harvestReady = true;
                if (gameState != null) {
                    gameState.setTimeScale(1f);
                }
                if (currentIndex == 4) {
                    if (canShowProgressDialog()) {
                        nextDialog();
                    } else {
                        pendingAccelerateAdvance = true;
                    }
                }
                return;
            }
            if (pendingAccelerateAdvance && canShowProgressDialog()) {
                pendingAccelerateAdvance = false;
                nextDialog();
            }
        }

        boolean handleInput() {
            if (!active) {
                return false;
            }
            if (!visible) {
                return false;
            }
            if (Gdx.input.justTouched()) {
                if (currentIndex == 1 && !hasWheatSeeds()) {
                    hideDialogActors();
                    return true;
                }
                if (currentIndex == 2 && !hasWateredField) {
                    hideDialogActors();
                    pendingWaterAdvance = false;
                    return true;
                }
                if (currentIndex == 3 && !hasPlantedField) {
                    hideDialogActors();
                    pendingPlantAdvance = false;
                    return true;
                }
                if (currentIndex == 4 && !harvestReady) {
                    hideDialogActors();
                    pendingAccelerateAdvance = false;
                    return true;
                }
                nextDialog();
                return true;
            }
            return false;
        }

        private boolean hasWheatSeeds() {
            if (gameState == null || gameState.getBarn() == null) {
                return false;
            }
            return gameState.getBarn().getQuantity(ResourceType.WHEAT_SEED) > 0;
        }

        private boolean isHarvestReady() {
            if (gameState == null || gameState.getFields() == null) {
                return false;
            }
            for (Field[] column : gameState.getFields()) {
                if (column == null) {
                    continue;
                }
                for (Field field : column) {
                    if (field != null && field.canHarvest()) {
                        return true;
                    }
                }
            }
            return false;
        }

        private void nextDialog() {
            currentIndex++;
            pendingWaterAdvance = false;
            pendingPlantAdvance = false;
            pendingAccelerateAdvance = false;
            if (currentIndex >= messages.size()) {
                if (gameState != null) {
                    gameState.setTutorialCompleted(true);
                    gameState.saveToFile();
                }
                dispose();
                active = false;
                return;
            }
            showDialogActors();
            showCurrentMessage();
        }

        private void showCurrentMessage() {
            if (!messages.isEmpty() && currentIndex >= 0 && currentIndex < messages.size()) {
                textLabel.setText(messages.get(currentIndex));
            }
        }

        private boolean canShowProgressDialog() {
            if (gameState == null) {
                return true;
            }
            return gameState.getSelectedBuilding() == null;
        }

        boolean isActive() {
            return active;
        }

        public void advanceAfterSeedsIfNeeded() {
            if (!active) {
                return;
            }
            if (currentIndex == 1 && hasWheatSeeds()) {
                nextDialog();
            }
        }

        public void onFieldWatered() {
            hasWateredField = true;
            if (!active) {
                return;
            }
            if (currentIndex == 2) {
                if (canShowProgressDialog()) {
                    nextDialog();
                } else {
                    pendingWaterAdvance = true;
                }
            }
        }

        public void onFieldPlanted() {
            hasPlantedField = true;
            if (!active) {
                return;
            }
            if (currentIndex == 3) {
                if (canShowProgressDialog()) {
                    nextDialog();
                } else {
                    pendingPlantAdvance = true;
                }
            }
        }

        public void onTimeScaleChanged(float newScale) {
            if (newScale > 1f) {
                hasAcceleratedTime = true;
            }
        }

        private void dispose() {
            hideDialogActors();
            textFont.dispose();
        }

        private void hideDialogActors() {
            if (!visible) {
                return;
            }
            visible = false;
            background.remove();
            textLabel.remove();
        }

        private void showDialogActors() {
            if (visible) {
                return;
            }
            visible = true;
            stage.addActor(background);
            stage.addActor(textLabel);
        }
    }

    private static class WindSprite {
        private final TextureRegion region;
        private final float freqY;
        private final float ampY;
        private final float freqRot;
        private final float baseAngular;
        private final float extraAngular;
        private final float scale;
        private float x;
        private float y;
        private float vx;
        private float vy;
        private float time = 0f;
        private float angle = 0f;

        WindSprite(TextureRegion region, float x, float y, float vx, float vy, float freqY, float ampY,
                float freqRot, float baseAngular, float extraAngular, float scale) {
            this.region = region;
            this.x = x;
            this.y = y;
            this.vx = vx;
            this.vy = vy;
            this.freqY = freqY;
            this.ampY = ampY;
            this.freqRot = freqRot;
            this.baseAngular = baseAngular;
            this.extraAngular = extraAngular;
            this.scale = scale;
        }

        void update(float delta) {
            time += delta;
            x += vx * delta;
            y += vy * delta + (float) Math.sin(time * freqY) * ampY;
            float angularSpeed = baseAngular + (float) Math.sin(time * freqRot) * extraAngular;
            angle += angularSpeed * delta;
        }

        void draw(SpriteBatch batch) {
            float w = region.getRegionWidth() * scale;
            float h = region.getRegionHeight() * scale;
            float originX = w / 2f;
            float originY = h / 2f;
            batch.draw(region,
                    x, y,
                    originX, originY,
                    w, h,
                    1f, 1f,
                    angle);
        }

        boolean isOffscreen() {
            float maxX = Constants.MAP_WIDTH * Constants.TILE_SIZE + region.getRegionWidth() * scale;
            float minX = -region.getRegionWidth() * scale;
            return x < minX || x > maxX
                    || y < -region.getRegionHeight() * scale
                    || y > Constants.MAP_HEIGHT * Constants.TILE_SIZE + region.getRegionHeight() * scale;
        }
    }

}
