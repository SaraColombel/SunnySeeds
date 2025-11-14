package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.GL20;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.math.Vector2;

import java.util.Random;

import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.utils.viewport.ScreenViewport;
import com.valsara.sunnyseeds.Assets;
import com.valsara.sunnyseeds.Constants;
import com.valsara.sunnyseeds.Main;
import com.valsara.sunnyseeds.entities.ABuilding;
import com.valsara.sunnyseeds.entities.Barn;
import com.valsara.sunnyseeds.entities.Field;
import com.valsara.sunnyseeds.entities.ResourceType;
import com.valsara.sunnyseeds.HUD;

public class GameScreen implements Screen {

    private final Main game;
    private final Assets assets;
    private final SpriteBatch batch;
    private OrthographicCamera camera;
    private final GameState gameState;
    private float flowerTime = 0f;
    private Stage uiStage;
    private HUD hud;

    public GameScreen(Main game, Assets assets) {
        this.game = game;
        this.assets = assets;

        this.batch = game.getBatch();
        this.gameState = new GameState();

        Random random = new Random();
    }

    @Override
    public void render(float delta) {
        // gameState.update(delta);
        handleInput();
        gameState.update(delta);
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
            }
        }

        drawScaledByHeight(assets.millTexture, 3, 5, 11);
        drawScaledByHeight(assets.barnTexture, 4, 20, 11);
        drawScaledByHeight(assets.farmHouseTexture, 3, 13, 12);
        drawScaledByHeight(assets.wellTexture, 3, 16, 5);

        // drawScaledByHeight(assets.field_dryTexture, 4, 7, 1);
        // drawScaledByHeight(assets.field_dryTexture, 4, 19, 1);
        // drawScaledByHeight(assets.field_wetTexture, 4, 7, 6);
        // drawScaledByHeight(assets.field_wetTexture, 4, 19, 6);

        drawScaledByHeight(assets.silo_waterTexture, 3, 25, 12);
        drawScaledByHeight(assets.silo_wheatTexture, 3, 25, 11);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 10, 8, 1,
                1);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 5, 15, 1,
                1);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 2, 2, 1,
                1);
        drawAnimatedDecor(assets.flowerBlueAnimation, new TextureRegion(assets.flower_blueTexture), gameTime, 22, 13, 1,
                1);

        batch.end();
        hud.stage.act(delta);
        hud.stage.draw();

        uiStage.act(delta);
        uiStage.draw();
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {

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

            if (selected != null) {
                selected.renderUI(uiStage);
                System.out.println("Clicked on: " + selected.getName()
                        + " at tiles (" + tileX + ", " + tileY + ")");
            } else {
                System.out.println("Clicked on empty tile (" + tileX + ", " + tileY + ")");
            }
        }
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

        hud = new HUD(batch);

        uiStage = new Stage(new ScreenViewport());

        Gdx.input.setInputProcessor(uiStage);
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
            int tileX, int tileY, float widthTiles, float heightTiles) {

        float cycleDuration = 5f; // toutes les 5s
        float wiggleDuration = 1f; // 1s d’animation

        float timeInCycle = gameTime % cycleDuration;
        boolean wiggle = timeInCycle < wiggleDuration;

        float drawWidth = widthTiles * Constants.TILE_SIZE;
        float drawHeight = heightTiles * Constants.TILE_SIZE;

        TextureRegion frame = wiggle
                ? animation.getKeyFrame(timeInCycle, true)
                : idleFrame;

        batch.draw(frame, tileX * Constants.TILE_SIZE, tileY * Constants.TILE_SIZE, drawWidth, drawHeight);
    }
}
