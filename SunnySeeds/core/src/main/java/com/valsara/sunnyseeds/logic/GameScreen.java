package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.math.Vector3;
import com.valsara.sunnyseeds.entities.ABuilding;

public class GameScreen implements Screen {

    private static final int TILE_SIZE = 64;

    private final GameState gameState;
    private final OrthographicCamera camera;
    private final SpriteBatch batch;

    public GameScreen() {
        this.gameState = new GameState();

        // Camera simple en mode ortho
        camera = new OrthographicCamera();
        camera.setToOrtho(false, 1920, 1080);

        batch = new SpriteBatch();
    }

    @Override
    public void render(float delta) {
        handleInput();
        gameState.update(delta);
    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            Vector3 worldPos = new Vector3(Gdx.input.getX(), Gdx.input.getY(), 0);
            camera.unproject(worldPos);

            int tileX = (int) (worldPos.x / TILE_SIZE);
            int tileY = (int) (worldPos.y / TILE_SIZE);

            gameState.selectBuildingAt(tileX, tileY);

            ABuilding selected = gameState.getSelectedBuilding();
            if (selected != null) {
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
    }

    @Override
    public void show() {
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
