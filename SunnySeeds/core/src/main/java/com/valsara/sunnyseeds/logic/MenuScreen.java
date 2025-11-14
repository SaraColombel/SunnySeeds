package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.valsara.sunnyseeds.Assets;
import com.valsara.sunnyseeds.Constants;
import com.valsara.sunnyseeds.Main;

public class MenuScreen implements Screen {

    private final Main game;
    private final Assets assets;
    private final SpriteBatch batch;
    private OrthographicCamera camera;
    public Texture clickToStart;
    public Texture SunnySeedsTexture;

    public MenuScreen(Main game, Assets assets) {
        this.game = game;
        this.assets = assets;
        this.batch = game.getBatch();
    }

    @Override
    public void render(float delta) {

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        if (Gdx.input.isTouched() || Gdx.input.isKeyJustPressed(Input.Keys.ANY_KEY)) {
            game.setScreen(new GameScreen(game, assets));
            return;
        }

        ScreenUtils.clear(0, 0, 0, 1); // optionnel mais propre

        batch.begin();
        float screenWidth = Constants.MAP_WIDTH * Constants.TILE_SIZE;
        float screenHeight = Constants.MAP_HEIGHT * Constants.TILE_SIZE;
        float buttonSize = 5 * Constants.TILE_SIZE;
        float centeredX = (screenWidth - buttonSize) / 2f;
        float centeredY = (screenHeight - buttonSize) / 2f - Constants.TILE_SIZE; // leave room for logo
        float logoWidth = buttonSize * 1.5f;
        float logoHeight = logoWidth * (assets.SunnySeedsTexture.getHeight()
                / (float) assets.SunnySeedsTexture.getWidth());
        float logoX = (screenWidth - logoWidth) / 2f;
        float logoY = centeredY + buttonSize + Constants.TILE_SIZE;
        for (int y = 0; y < Constants.MAP_HEIGHT; y++) {
            for (int x = 0; x < Constants.MAP_WIDTH; x++) {
                batch.draw(assets.grassTexture, x * Constants.TILE_SIZE, y * Constants.TILE_SIZE, Constants.TILE_SIZE,
                        Constants.TILE_SIZE);
            }
        }
        batch.draw(assets.SunnySeedsTexture, logoX, logoY, logoWidth, logoHeight);
        batch.draw(clickToStart, centeredX, centeredY, buttonSize, buttonSize);

        batch.end();

    }

    @Override
    public void resize(int width, int height) {
        camera.setToOrtho(false, width, height);
    }

    @Override
    public void show() {
        // Camera simple en mode ortho
        camera = new OrthographicCamera();
        camera.setToOrtho(false, Constants.MAP_WIDTH * Constants.TILE_SIZE, Constants.MAP_HEIGHT * Constants.TILE_SIZE);
        clickToStart = new Texture(Gdx.files.internal("clickToStart.png"));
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
        batch.dispose();
    }

}
