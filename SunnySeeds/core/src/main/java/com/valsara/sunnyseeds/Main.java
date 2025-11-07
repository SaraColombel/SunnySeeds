package com.valsara.sunnyseeds;

import com.badlogic.gdx.Game;
import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.utils.ScreenUtils;
import com.valsara.sunnyseeds.logic.MenuScreen;
import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.GL20;

/**
 * {@link com.badlogic.gdx.ApplicationListener} implementation shared by all
 * platforms.
 */
public class Main extends Game {
    private SpriteBatch batch;
    private Assets assets;

    @Override
    public void create() {
        batch = new SpriteBatch();

        assets = new Assets(); // charge les textures globales

        setScreen(new MenuScreen(this, assets));

        // this.setScreen(new GameScreen());
    }

    public SpriteBatch getBatch() {
        return this.batch;
    }

    @Override
    public void render() {
        super.render();

    }

    @Override
    public void dispose() {
        getScreen().dispose();
        assets.dispose();
        batch.dispose();
    }
}
