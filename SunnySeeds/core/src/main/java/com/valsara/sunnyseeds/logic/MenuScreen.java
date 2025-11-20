package com.valsara.sunnyseeds.logic;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Input;
import com.badlogic.gdx.Screen;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.files.FileHandle;
import com.badlogic.gdx.math.Rectangle;
import com.badlogic.gdx.math.Vector3;
import com.badlogic.gdx.utils.ScreenUtils;
import com.valsara.sunnyseeds.Assets;
import com.valsara.sunnyseeds.Constants;
import com.valsara.sunnyseeds.Main;

public class MenuScreen implements Screen {

    private final Main game;
    private final Assets assets;
    private final SpriteBatch batch;
    private OrthographicCamera camera;
    private Texture newGameTexture;
    private Texture loadTexture;
    private final Rectangle newGameBounds = new Rectangle();
    private final Rectangle loadBounds = new Rectangle();
    private final Vector3 touchVector = new Vector3();
    private float newGameX, newGameY, newGameWidth, newGameHeight;
    private float loadX, loadY, loadWidth, loadHeight;
    private static final float BUTTON_SCALE = 0.44f;
    private static final float NEW_GAME_VERTICAL_OFFSET = 40f;
    private static final float BUTTON_SPACING = 30f;

    public MenuScreen(Main game, Assets assets) {
        this.game = game;
        this.assets = assets;
        this.batch = game.getBatch();
    }

    @Override
    public void render(float delta) {

        float screenWidth = Constants.MAP_WIDTH * Constants.TILE_SIZE;
        float screenHeight = Constants.MAP_HEIGHT * Constants.TILE_SIZE;
        float buttonSize = 5 * Constants.TILE_SIZE;
        float centeredY = (screenHeight - buttonSize) / 2f - Constants.TILE_SIZE; // leave room for logo

        updateButtonLayout(screenWidth, centeredY);

        camera.update();
        batch.setProjectionMatrix(camera.combined);

        handleInput();

        ScreenUtils.clear(0, 0, 0, 1); // optionnel mais propre

        batch.begin();
        float logoWidth = buttonSize * 1.5f * 1.25f;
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

        batch.draw(newGameTexture, newGameX, newGameY, newGameWidth, newGameHeight);
        batch.draw(loadTexture, loadX, loadY, loadWidth, loadHeight);

        batch.end();

    }

    private void handleInput() {
        if (Gdx.input.justTouched()) {
            touchVector.set(Gdx.input.getX(), Gdx.input.getY(), 0f);
            camera.unproject(touchVector);
            if (newGameBounds.contains(touchVector.x, touchVector.y)) {
                startNewGame();
            } else if (loadBounds.contains(touchVector.x, touchVector.y)) {
                loadSavedGame();
            }
        }
    }

    private void startNewGame() {
        System.out.println("[MenuScreen] Nouvelle partie sélectionnée");
        GameState.deleteSaveFile();
        game.setScreen(new GameScreen(game, assets));
    }

    private void loadSavedGame() {
        FileHandle saveFile = Gdx.files.local(GameState.getDefaultSaveFileName());
        if (!saveFile.exists()) {
            System.out.println("[MenuScreen] Impossible de charger : fichier introuvable (" + saveFile.path() + ")");
            return;
        }
        if (saveFile.length() == 0) {
            System.out.println("[MenuScreen] Impossible de charger : fichier vide (" + saveFile.file().getAbsolutePath()
                    + ")");
            return;
        }
        System.out.println("[MenuScreen] Charger une partie sélectionné (" + saveFile.file().getAbsolutePath() + ")");
        GameScreen newScreen = new GameScreen(game, assets);
        boolean loaded = newScreen.loadFromSave();
        if (!loaded) {
            GameState.deleteSaveFile();
            System.out.println("[MenuScreen] Échec du chargement, partie nouvelle démarrée");
        }
        game.setScreen(newScreen);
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
        newGameTexture = new Texture(Gdx.files.internal("nouvelle_partie.png"));
        loadTexture = new Texture(Gdx.files.internal("charger.png"));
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
        if (newGameTexture != null) {
            newGameTexture.dispose();
        }
        if (loadTexture != null) {
            loadTexture.dispose();
        }
    }

    private void updateButtonLayout(float screenWidth, float centeredY) {
        if (newGameTexture == null || loadTexture == null) {
            return;
        }
        newGameWidth = newGameTexture.getWidth() * BUTTON_SCALE;
        newGameHeight = newGameTexture.getHeight() * BUTTON_SCALE;
        loadWidth = loadTexture.getWidth() * BUTTON_SCALE;
        loadHeight = loadTexture.getHeight() * BUTTON_SCALE;
        newGameX = (screenWidth - newGameWidth) / 2f;
        loadX = (screenWidth - loadWidth) / 2f;
        newGameY = centeredY + NEW_GAME_VERTICAL_OFFSET;
        loadY = newGameY - loadHeight - BUTTON_SPACING;
        newGameBounds.set(newGameX, newGameY, newGameWidth, newGameHeight);
        loadBounds.set(loadX, loadY, loadWidth, loadHeight);
    }

}
