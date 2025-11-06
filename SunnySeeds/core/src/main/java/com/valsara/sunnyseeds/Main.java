package com.valsara.sunnyseeds;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.valsara.sunnyseeds.logic.GameScreen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Main extends Game {
    private SpriteBatch batch;
    private Texture image;
    private Texture grassTexture;
    private Texture millTexture;
    private Texture barnTexture;
    private Texture farmHouseTexture;
    private Texture wellTexture;
    private Texture field_wetTexture;
    private Texture field_dryTexture;
    private Texture silo_waterTexture;
    private Texture silo_wheatTexture;
    private Texture flower_blueTexture;
    private Texture flower_blue_LTexture;
    private Texture flower_blue_RTexture;

    private OrthographicCamera camera;
    // Constante de la map :
    private static final int TILE_SIZE = 64;
    private static final int MAP_WIDTH = 30; // en cases
    private static final int MAP_HEIGHT = 17; // en cases

    @Override
    public void create() {
        batch = new SpriteBatch();
        image = new Texture("libgdx.png");
        camera = new OrthographicCamera();
        camera.setToOrtho(false, MAP_WIDTH * TILE_SIZE, MAP_HEIGHT * TILE_SIZE);
        batch = new SpriteBatch();
        grassTexture = new Texture(Gdx.files.internal("grass.png"));
        millTexture = new Texture(Gdx.files.internal("mill.png"));
        barnTexture = new Texture(Gdx.files.internal("barn.png"));
        farmHouseTexture = new Texture(Gdx.files.internal("farmHouse.png"));
        wellTexture = new Texture(Gdx.files.internal("well.png"));
        field_dryTexture = new Texture(Gdx.files.internal("field_dry.png"));
        field_wetTexture = new Texture(Gdx.files.internal("field_wet.png"));
        silo_waterTexture = new Texture(Gdx.files.internal("silo_water.png"));
        silo_wheatTexture = new Texture(Gdx.files.internal("silo_wheat.png"));
        flower_blueTexture = new Texture(Gdx.files.internal("flower_blue.png"));
        flower_blue_LTexture = new Texture(Gdx.files.internal("flower_blue_L.png"));
        flower_blue_RTexture = new Texture(Gdx.files.internal("flower_blue_R.png"));

        this.setScreen(new GameScreen());
    }

    private void drawScaledByHeight(Texture tex, int tilesHigh, int tileX, int tileY) {
        int w = tex.getWidth();
        int h = tex.getHeight();
        float scale = (tilesHigh * TILE_SIZE) / (float) h;
        float drawW = w * scale;
        float drawH = h * scale;

        batch.draw(tex, tileX * TILE_SIZE, tileY * TILE_SIZE, drawW, drawH);
    }

    @Override
    public void render() {
        // Effacer l'écran
        Gdx.gl.glClearColor(0, 0, 0, 1);
        Gdx.gl.glClear(GL20.GL_COLOR_BUFFER_BIT);

        super.render();
        camera.update();
        batch.setProjectionMatrix(camera.combined);

        batch.begin();

        for (int y = 0; y < MAP_HEIGHT; y++) {
            for (int x = 0; x < MAP_WIDTH; x++) {
                batch.draw(grassTexture, x * TILE_SIZE, y * TILE_SIZE, TILE_SIZE, TILE_SIZE);
            }
        }
        drawScaledByHeight(millTexture, 3, 5, 11);
        drawScaledByHeight(barnTexture, 4, 20, 11);
        drawScaledByHeight(farmHouseTexture, 3, 13, 12);
        drawScaledByHeight(wellTexture, 3, 16, 5);
        drawScaledByHeight(field_dryTexture, 4, 7, 1);
        drawScaledByHeight(field_dryTexture, 4, 19, 1);
        drawScaledByHeight(field_wetTexture, 4, 7, 6);
        drawScaledByHeight(field_wetTexture, 4, 19, 6);
        drawScaledByHeight(silo_waterTexture, 3, 25, 12);
        drawScaledByHeight(silo_wheatTexture, 3, 25, 11);

        batch.end();
    }

    @Override
    public void dispose() {
        batch.dispose();
        image.dispose();
    }
}
