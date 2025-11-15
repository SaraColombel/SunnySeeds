package com.valsara.sunnyseeds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.files.FileHandle;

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
    public Animation<TextureRegion> flowerBlueAnimation;
    public Texture wheatStage1LeftTexture;
    public Texture wheatStage1CenterTexture;
    public Texture wheatStage1RightTexture;
    public Texture wheatStage2LeftTexture;
    public Texture wheatStage2CenterTexture;
    public Texture wheatStage2RightTexture;
    public Texture wheatStage3LeftTexture;
    public Texture wheatStage3CenterTexture;
    public Texture wheatStage3RightTexture;
    public Texture wheatDeadTexture;
    public Texture treeTexture;
    public Texture tree2Texture;
    public Texture rockbig1Texture;
    public Texture rockbig2Texture;
    public Texture SunnySeedsTexture;
    public Sound clickSound;
    private static final String[] CLICK_SOUND_CANDIDATES = { "click.mp3", "click.wav", "click.ogg" };

    public Animation<TextureRegion> wheatStage1Animation;
    public Animation<TextureRegion> wheatStage2Animation;
    public Animation<TextureRegion> wheatStage3Animation;
    public TextureRegion wheatStage1Idle;
    public TextureRegion wheatStage2Idle;
    public TextureRegion wheatStage3Idle;
    public TextureRegion wheatDeadFrame;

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
        wheatStage1LeftTexture = new Texture(Gdx.files.internal("wheat_1_left1.png"));
        wheatStage1CenterTexture = new Texture(Gdx.files.internal("wheat_1.png"));
        wheatStage1RightTexture = new Texture(Gdx.files.internal("wheat_1_right1.png"));
        wheatStage2LeftTexture = new Texture(Gdx.files.internal("wheat_2_left1.png"));
        wheatStage2CenterTexture = new Texture(Gdx.files.internal("wheat_2.png"));
        wheatStage2RightTexture = new Texture(Gdx.files.internal("wheat_2_right1.png"));
        wheatStage3LeftTexture = new Texture(Gdx.files.internal("wheat_3_left1.png"));
        wheatStage3CenterTexture = new Texture(Gdx.files.internal("wheat_3.png"));
        wheatStage3RightTexture = new Texture(Gdx.files.internal("wheat_3_right1.png"));
        wheatDeadTexture = new Texture(Gdx.files.internal("wheat_dead_3.png"));
        treeTexture = new Texture(Gdx.files.internal("tree.png"));
        tree2Texture = new Texture(Gdx.files.internal("tree2.png"));
        rockbig1Texture = new Texture(Gdx.files.internal("rock_big1.png"));
        rockbig2Texture = new Texture(Gdx.files.internal("rock_big2.png"));
        SunnySeedsTexture = new Texture(Gdx.files.internal("SunnySeeds.png"));
        clickSound = loadClickSound();



        TextureRegion[] flowerBlueFrames = new TextureRegion[] {
                new TextureRegion(flower_blueTexture),
                new TextureRegion(flower_blue_LTexture),
                new TextureRegion(flower_blue_RTexture)
        };

        flowerBlueAnimation = new Animation<>(0.3f, flowerBlueFrames);
        flowerBlueAnimation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion wheatStage1Left = new TextureRegion(wheatStage1LeftTexture);
        TextureRegion wheatStage1Center = new TextureRegion(wheatStage1CenterTexture);
        TextureRegion wheatStage1Right = new TextureRegion(wheatStage1RightTexture);
        wheatStage1Idle = wheatStage1Center;
        wheatStage1Animation = new Animation<>(0.25f, wheatStage1Left, wheatStage1Center, wheatStage1Right);
        wheatStage1Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion wheatStage2Left = new TextureRegion(wheatStage2LeftTexture);
        TextureRegion wheatStage2Center = new TextureRegion(wheatStage2CenterTexture);
        TextureRegion wheatStage2Right = new TextureRegion(wheatStage2RightTexture);
        wheatStage2Idle = wheatStage2Center;
        wheatStage2Animation = new Animation<>(0.2f, wheatStage2Left, wheatStage2Center, wheatStage2Right);
        wheatStage2Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion wheatStage3Left = new TextureRegion(wheatStage3LeftTexture);
        TextureRegion wheatStage3Center = new TextureRegion(wheatStage3CenterTexture);
        TextureRegion wheatStage3Right = new TextureRegion(wheatStage3RightTexture);
        wheatStage3Idle = wheatStage3Center;
        wheatStage3Animation = new Animation<>(0.15f, wheatStage3Left, wheatStage3Center, wheatStage3Right);
        wheatStage3Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        wheatDeadFrame = new TextureRegion(wheatDeadTexture);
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
        wheatStage1LeftTexture.dispose();
        wheatStage1CenterTexture.dispose();
        wheatStage1RightTexture.dispose();
        wheatStage2LeftTexture.dispose();
        wheatStage2CenterTexture.dispose();
        wheatStage2RightTexture.dispose();
        wheatStage3LeftTexture.dispose();
        wheatStage3CenterTexture.dispose();
        wheatStage3RightTexture.dispose();
        wheatDeadTexture.dispose();
        if (clickSound != null) {
            clickSound.dispose();
        }
    }

    private Sound loadClickSound() {
        for (String candidate : CLICK_SOUND_CANDIDATES) {
            FileHandle handle = Gdx.files.internal(candidate);
            if (handle.exists()) {
                return Gdx.audio.newSound(handle);
            }
        }
        Gdx.app.log("Assets", "No click sound found (expected one of click.mp3|click.wav|click.ogg).");
        return null;
    }
}
