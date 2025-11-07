package com.valsara.sunnyseeds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;

public class Assets {

    public Texture grassTexture;
    public Texture millTexture;
    public Texture barnTexture;
    public Texture farmHouseTexture;
    public Texture wellTexture;
    public Texture field_wetTexture;
    public Texture field_dryTexture;
    public Texture silo_waterTexture;
    public Texture silo_wheatTexture;
    public Texture flower_blueTexture;
    public Texture flower_blue_LTexture;
    public Texture flower_blue_RTexture;
    public static Animation<TextureRegion> flowerBlueAnimation;

    public Assets() {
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
        TextureRegion[] flowerBlueFrames = new TextureRegion[] {
                new TextureRegion(flower_blueTexture),
                new TextureRegion(flower_blue_LTexture),
                new TextureRegion(flower_blue_RTexture)
        };

        flowerBlueAnimation = new Animation<>(0.3f, flowerBlueFrames);
        flowerBlueAnimation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);
    }

    public void dispose() {
        grassTexture.dispose();
        millTexture.dispose();
        barnTexture.dispose();
        farmHouseTexture.dispose();
        wellTexture.dispose();
        field_dryTexture.dispose();
        field_wetTexture.dispose();
        silo_waterTexture.dispose();
        silo_wheatTexture.dispose();
        flower_blueTexture.dispose();
        flower_blue_LTexture.dispose();
        flower_blue_RTexture.dispose();
    }
}
