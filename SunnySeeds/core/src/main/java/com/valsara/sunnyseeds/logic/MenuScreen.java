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
        for (int y = 0; y < Constants.MAP_HEIGHT; y++) {
            for (int x = 0; x < Constants.MAP_WIDTH; x++) {
                batch.draw(assets.grassTexture, x * Constants.TILE_SIZE, y * Constants.TILE_SIZE, Constants.TILE_SIZE,
                        Constants.TILE_SIZE);
            }
        }
        batch.draw(clickToStart, 5 * Constants.TILE_SIZE, 5 * Constants.TILE_SIZE, 5 * Constants.TILE_SIZE,
                5 * Constants.TILE_SIZE);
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
