package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.InputMultiplexer;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;
import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.math.MathUtils;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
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

public class GameScreen implements Screen {

    private final Main game;
    private final Assets assets;
    private final SpriteBatch batch;
    private OrthographicCamera camera;
    private final GameState gameState;
    private Stage uiStage;
    private HUD hud;
    private static final int CROP_BLOCK_WIDTH_TILES = 1;
    private static final int CROP_BLOCK_HEIGHT_TILES = 1;
    private float musicVolume = 1f;
    private float sfxVolume = 1f;
    private boolean timePaused = false;
    private float prevTimeScale = 1f;
    private final List<WindSprite> windSprites = new ArrayList<>();
    private final Random windRandom = new Random();
    private float windSpawnTimer = 0f;
    private static final float WIND_MIN_SPAWN = 0.08f;
    private static final float WIND_MAX_SPAWN = 0.2f;
    private static final float WIND_MIN_SPEED = 130f;
    private static final float WIND_MAX_SPEED = 220f;
    private static final float WIND_MIN_SCALE = 0.05f; // ajustable par la suite
    private static final float WIND_MAX_SCALE = 0.1f; // ajustable par la suite
    private static final float WIND_AREA_HEIGHT = Constants.MAP_HEIGHT * Constants.TILE_SIZE;

    public GameScreen(Main game, Assets assets) {
        this.game = game;
        this.assets = assets;

        this.batch = game.getBatch();
        this.gameState = new GameState();
        this.gameState.setAssets(assets);
        this.gameState.setSfxVolume(sfxVolume);
    }

    @Override
    public void render(float delta) {
        // gameState.update(delta);
        handleInput();
        gameState.update(delta);
        updateWind(delta);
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
        float light = getWorldLightMultiplier();
        batch.setColor(light, light, light, 1f);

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
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 29f, 13f,
                1,
                1, 1.8f);
        drawScaledByHeight(assets.rockbig2Texture, 2, 2, 5);
        drawScaledByHeight(assets.treeTexture, 3, 3, 14);
        drawScaledByHeight(assets.treeTexture, 4, 17, 13);
        drawScaledByHeight(assets.tree2Texture, 5, 2, 4);
        drawScaledByHeight(assets.rockbig1Texture, 2, 28, 2);

        Well well = gameState.getWell();
        if (well != null
                && assets.indicatorWellTexture != null
                && well.getCurrentWater() >= well.getMaxWater()) {
            drawIndicatorAbove(well, assets.indicatorWellTexture, 8f, gameTime);
        }
        drawWindSprites(delta);

        batch.end();
        batch.setColor(Color.WHITE);
        hud.stage.act(delta);
        hud.stage.draw();

        uiStage.act(delta);
        uiStage.draw();
    }

    private void handleInput() {
        handleSpacePause();
        if (Gdx.input.justTouched()) {
            playClickSound();

            // est-ce qu'on clique sur l'UI ?
            Vector2 stageCoords = uiStage.screenToStageCoordinates(
                    new Vector2(Gdx.input.getX(), Gdx.input.getY()));
            Actor hit = uiStage.hit(stageCoords.x, stageCoords.y, true);
            if (hit != null) {
                // Clique sur l'interface
                // On laisse les ClickListener de Scene2D faire leur boulot
                System.out.println("Clicked on UI: " + hit.getClass().getSimpleName());
                return;
            }
            // Clique sur la map
            Vector3 worldPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(worldPos);

            int tileX = (int) (worldPos.x / Constants.TILE_SIZE);
            int tileY = (int) (worldPos.y / Constants.TILE_SIZE);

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

    private void handleSpacePause() {
        if (Gdx.input.isKeyJustPressed(Input.Keys.SPACE)) {
            if (timePaused) {
                gameState.setTimeScale(prevTimeScale > 0f ? prevTimeScale : 1f);
                timePaused = false;
            } else {
                prevTimeScale = gameState.getTimeScale();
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
            default -> null;
        };
    }

    // ---------- Effets de vent (feuilles / tumbleweed) ----------
    private void updateWind(float delta) {
        windSpawnTimer -= delta;
        while (windSpawnTimer <= 0f) {
            spawnWindSprite();
            windSpawnTimer += randRange(WIND_MIN_SPAWN, WIND_MAX_SPAWN);
        }

        Iterator<WindSprite> it = windSprites.iterator();
        while (it.hasNext()) {
            WindSprite sprite = it.next();
            sprite.update(delta);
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
        boolean tumbleweed = windRandom.nextFloat() < 0.05f; // beaucoup moins fréquent
        TextureRegion region = tumbleweed ? assets.tumbleweedRegion
                : assets.leafRegions[windRandom.nextInt(assets.leafRegions.length)];

        float scale = randRange(WIND_MIN_SCALE, WIND_MAX_SCALE);
        float speed = tumbleweed ? randRange(WIND_MIN_SPEED * 0.7f, WIND_MAX_SPEED)
                : randRange(WIND_MIN_SPEED, WIND_MAX_SPEED * 1.1f);
        speed *= -1f; // droite -> gauche

        float vy = tumbleweed ? randRange(-2f, 2f) : randRange(-1f, 1f);
        float freqY = tumbleweed ? randRange(0.4f, 0.8f) : randRange(0.8f, 1.2f);
        float ampY = tumbleweed ? randRange(0.3f, 1f) : randRange(0.6f, 1.6f);
        float freqRot = tumbleweed ? randRange(2.4f, 3.6f) : randRange(1.6f, 2.8f);
        float baseAngular = tumbleweed ? randRange(90f, 140f) : randRange(45f, 65f);
        float extraAngular = tumbleweed ? randRange(15f, 30f) : randRange(70f, 130f);

        float startX = Constants.MAP_WIDTH * Constants.TILE_SIZE + region.getRegionWidth() * scale + 10f;
        float startY = tumbleweed
                ? randRange(0f, Constants.TILE_SIZE * 1.2f)
                : randRange(0f, WIND_AREA_HEIGHT - region.getRegionHeight() * scale);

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

    private float randRange(float min, float max) {
        return min + (float) Math.random() * (max - min);
    }

    private float clamp01(float v) {
        return Math.max(0f, Math.min(1f, v));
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
