package com.valsara.sunnyseeds;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.Animation;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.audio.Sound;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.files.FileHandle;

public class Assets {

    public Texture grassTexture;
    public Texture millTexture;
    public Texture barnTexture;
    public Texture farmHouseTexture;
    public Texture farmHouseLevel2Texture;
    public Texture millRuinTexture;
    public Texture wellTexture;
    public Texture field_wetTexture;
    public Texture field_dryTexture;
    public Texture silo_waterTexture;
    public Texture silo_wheatTexture;
    public Texture flower_blueTexture;
    public Texture flower_blue_LTexture;
    public Texture flower_blue_RTexture;
    public Texture flower_orangeTexture;
    public Texture flower_orange_LTexture;
    public Texture flower_orange_RTexture;
    public Texture flower_yellowTexture;
    public Texture flower_yellow_LTexture;
    public Texture flower_yellow_RTexture;
    public Texture flower_yellow2Texture;
    public Texture flower_yellow2_LTexture;
    public Texture flower_yellow2_RTexture;
    public Animation<TextureRegion> flowerBlueAnimation;
    public Animation<TextureRegion> flowerOrangeAnimation;
    public Animation<TextureRegion> flowerYellowAnimation;
    public Animation<TextureRegion> flowerYellow2Animation;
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
    public Texture carrotStage1LeftTexture;
    public Texture carrotStage1CenterTexture;
    public Texture carrotStage1RightTexture;
    public Texture carrotStage2LeftTexture;
    public Texture carrotStage2CenterTexture;
    public Texture carrotStage2RightTexture;
    public Texture carrotStage3LeftTexture;
    public Texture carrotStage3CenterTexture;
    public Texture carrotStage3RightTexture;
    public Texture hempStage1LeftTexture;
    public Texture hempStage1CenterTexture;
    public Texture hempStage1RightTexture;
    public Texture hempStage2LeftTexture;
    public Texture hempStage2CenterTexture;
    public Texture hempStage2RightTexture;
    public Texture hempStage3LeftTexture;
    public Texture hempStage3CenterTexture;
    public Texture hempStage3RightTexture;
    public Texture leaf1Texture;
    public Texture leaf2Texture;
    public Texture leaf3Texture;
    public Texture leaf4Texture;
    public Texture rainDropTexture;
    public Texture splash1Texture;
    public Texture splash2Texture;
    public Texture splash3Texture;
    public Texture splash4Texture;
    public Texture storm1Texture;
    public Texture storm2Texture;
    public Texture storm3Texture;
    public Texture storm4Texture;
    public Texture treeTexture;
    public Texture tree2Texture;
    public Texture rockbig1Texture;
    public Texture rockbig2Texture;
    public Texture SunnySeedsTexture;
    public Texture bush1Texture;
    public Texture bushpotTexture;
    public Texture parameters;
    public Sound clickSound;
    private static final String[] CLICK_SOUND_CANDIDATES = { "click.mp3", "click.wav", "click.ogg" };

    public Animation<TextureRegion> wheatStage1Animation;
    public Animation<TextureRegion> wheatStage2Animation;
    public Animation<TextureRegion> wheatStage3Animation;
    public Animation<TextureRegion> carrotStage1Animation;
    public Animation<TextureRegion> carrotStage2Animation;
    public Animation<TextureRegion> carrotStage3Animation;
    public Animation<TextureRegion> hempStage1Animation;
    public Animation<TextureRegion> hempStage2Animation;
    public Animation<TextureRegion> hempStage3Animation;
    public TextureRegion wheatStage1Idle;
    public TextureRegion wheatStage2Idle;
    public TextureRegion wheatStage3Idle;
    public TextureRegion carrotStage1Idle;
    public TextureRegion carrotStage2Idle;
    public TextureRegion carrotStage3Idle;
    public TextureRegion hempStage1Idle;
    public TextureRegion hempStage2Idle;
    public TextureRegion hempStage3Idle;
    public TextureRegion wheatDeadFrame;
    public TextureRegion[] leafRegions;
    public TextureRegion rainDropRegion;
    public Animation<TextureRegion> rainSplashAnimation;
    public Animation<TextureRegion> lightningAnimation;
    public Music ambientMusic;
    public Sound barnSelectSound;
    public Sound homeSelectSound;
    public Sound plantingSound;
    public Sound wheatHarvestSound;
    public Sound vegetableHarvestSound;
    public Sound wellSound;
    public Sound wateringSound;
    public Sound wellSelectSound;
    public Sound upgradeSound;
    public Sound buySound;
    public Sound sellSound;
    public Texture indicatorHarvestTexture;
    public Texture indicatorWellTexture;
    public Texture indicatorFlourTexture;
    public Sound storm1Sound;
    public Sound storm2Sound;
    public Sound rainSound;

    public Assets() {
        grassTexture = new Texture(Gdx.files.internal("grass.png"));
        millTexture = new Texture(Gdx.files.internal("mill.png"));
        millRuinTexture = new Texture(Gdx.files.internal("mill_ruin.png"));
        barnTexture = new Texture(Gdx.files.internal("barn.png"));
        farmHouseTexture = new Texture(Gdx.files.internal("farmHouse.png"));
        farmHouseLevel2Texture = new Texture(Gdx.files.internal("farmHouse_2.png"));
        wellTexture = new Texture(Gdx.files.internal("well.png"));
        field_dryTexture = new Texture(Gdx.files.internal("field_dry.png"));
        field_wetTexture = new Texture(Gdx.files.internal("field_wet.png"));
        silo_waterTexture = new Texture(Gdx.files.internal("silo_water.png"));
        silo_wheatTexture = new Texture(Gdx.files.internal("silo_wheat.png"));
        flower_blueTexture = new Texture(Gdx.files.internal("flower_blue.png"));
        flower_blue_LTexture = new Texture(Gdx.files.internal("flower_blue_L.png"));
        flower_blue_RTexture = new Texture(Gdx.files.internal("flower_blue_R.png"));
        flower_orangeTexture = new Texture(Gdx.files.internal("flower_orange.png"));
        flower_orange_LTexture = new Texture(Gdx.files.internal("flower_orange_left1.png"));
        flower_orange_RTexture = new Texture(Gdx.files.internal("flower_orange_right1.png"));
        flower_yellowTexture = new Texture(Gdx.files.internal("flower_yellow.png"));
        flower_yellow_LTexture = new Texture(Gdx.files.internal("flower_yellow_left1.png"));
        flower_yellow_RTexture = new Texture(Gdx.files.internal("flower_yellow_right1.png"));
        flower_yellow2Texture = new Texture(Gdx.files.internal("flower_yellow_2.png"));
        flower_yellow2_LTexture = new Texture(Gdx.files.internal("flower_yellow2_left1.png"));
        flower_yellow2_RTexture = new Texture(Gdx.files.internal("flower_yellow2_right1.png"));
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
        carrotStage1LeftTexture = new Texture(Gdx.files.internal("carrot_1_left1.png"));
        carrotStage1CenterTexture = new Texture(Gdx.files.internal("carrot_1.png"));
        carrotStage1RightTexture = new Texture(Gdx.files.internal("carrot_1_right1.png"));
        carrotStage2LeftTexture = new Texture(Gdx.files.internal("carrot_2_left1.png"));
        carrotStage2CenterTexture = new Texture(Gdx.files.internal("carrot_2.png"));
        carrotStage2RightTexture = new Texture(Gdx.files.internal("carrot_2_right1.png"));
        carrotStage3LeftTexture = new Texture(Gdx.files.internal("carrot_3_left1.png"));
        carrotStage3CenterTexture = new Texture(Gdx.files.internal("carrot_3.png"));
        carrotStage3RightTexture = new Texture(Gdx.files.internal("carrot_3_right1.png"));
        hempStage1LeftTexture = new Texture(Gdx.files.internal("hemp_left1.png"));
        hempStage1CenterTexture = new Texture(Gdx.files.internal("hemp.png"));
        hempStage1RightTexture = new Texture(Gdx.files.internal("hemp_right1.png"));
        hempStage2LeftTexture = new Texture(Gdx.files.internal("hemp_2_left1.png"));
        hempStage2CenterTexture = new Texture(Gdx.files.internal("hemp_2.png"));
        hempStage2RightTexture = new Texture(Gdx.files.internal("hemp_2_right1.png"));
        hempStage3LeftTexture = new Texture(Gdx.files.internal("hemp_3_left1.png"));
        hempStage3CenterTexture = new Texture(Gdx.files.internal("hemp_3.png"));
        hempStage3RightTexture = new Texture(Gdx.files.internal("hemp_3_right1.png"));
        leaf1Texture = new Texture(Gdx.files.internal("leaf_1.png"));
        leaf2Texture = new Texture(Gdx.files.internal("leaf_2.png"));
        leaf3Texture = new Texture(Gdx.files.internal("leaf_3.png"));
        leaf4Texture = new Texture(Gdx.files.internal("leaf_4.png"));
        rainDropTexture = new Texture(Gdx.files.internal("goutte.png"));
        splash1Texture = new Texture(Gdx.files.internal("splash_1.png"));
        splash2Texture = new Texture(Gdx.files.internal("splash_2.png"));
        splash3Texture = new Texture(Gdx.files.internal("splash_3.png"));
        splash4Texture = new Texture(Gdx.files.internal("splash_4.png"));
        storm1Texture = loadTextureIfExists("storm_1.png");
        storm2Texture = loadTextureIfExists("storm_2.png");
        storm3Texture = loadTextureIfExists("storm_3.png");
        storm4Texture = loadTextureIfExists("storm_4.png");
        treeTexture = new Texture(Gdx.files.internal("tree.png"));
        tree2Texture = new Texture(Gdx.files.internal("tree2.png"));
        rockbig1Texture = new Texture(Gdx.files.internal("rock_big1.png"));
        rockbig2Texture = new Texture(Gdx.files.internal("rock_big2.png"));
        SunnySeedsTexture = new Texture(Gdx.files.internal("SunnySeeds.png"));
        bush1Texture = new Texture(Gdx.files.internal("bush1.png"));
        bushpotTexture = new Texture(Gdx.files.internal("bush_pot.png"));
        parameters = new Texture(Gdx.files.internal("parameters.png"));

        clickSound = loadClickSound();
        ambientMusic = loadMusic("Song 1.wav");
        barnSelectSound = loadSound("barn.wav");
        homeSelectSound = loadSound("home.wav");
        plantingSound = loadSound("planting.wav");
        wheatHarvestSound = loadSound("wheat_harvestin.wav");
        vegetableHarvestSound = loadSound("vegetable_harvestin.wav");
        wellSound = loadSound("well.wav");
        wateringSound = loadSound("watering.wav");
        wellSelectSound = loadSound("well_selected.wav");
        upgradeSound = loadSound("upgrade.wav");
        buySound = loadSound("buy.wav");
        sellSound = loadSound("sell.wav");
        indicatorHarvestTexture = new Texture(Gdx.files.internal("Figma/icon/indicateurRecolter.png"));
        indicatorWellTexture = new Texture(Gdx.files.internal("Figma/icon/indicateurEau.png"));
        indicatorFlourTexture = new Texture(Gdx.files.internal("Figma/icon/indicateurFarine.png"));
        storm1Sound = loadSound("storm_1.wav");
        storm2Sound = loadSound("storm_2.wav");
        rainSound = loadSound("rain.wav");



        TextureRegion[] flowerBlueFrames = new TextureRegion[] {
                new TextureRegion(flower_blueTexture),
                new TextureRegion(flower_blue_LTexture),
                new TextureRegion(flower_blue_RTexture)
        };

        flowerBlueAnimation = new Animation<>(0.3f, flowerBlueFrames);
        flowerBlueAnimation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);
        TextureRegion[] flowerOrangeFrames = new TextureRegion[] {
                new TextureRegion(flower_orangeTexture),
                new TextureRegion(flower_orange_LTexture),
                new TextureRegion(flower_orange_RTexture)
        };
        flowerOrangeAnimation = new Animation<>(0.3f, flowerOrangeFrames);
        flowerOrangeAnimation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion[] flowerYellowFrames = new TextureRegion[] {
                new TextureRegion(flower_yellowTexture),
                new TextureRegion(flower_yellow_LTexture),
                new TextureRegion(flower_yellow_RTexture)
        };
        flowerYellowAnimation = new Animation<>(0.3f, flowerYellowFrames);
        flowerYellowAnimation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion[] flowerYellow2Frames = new TextureRegion[] {
                new TextureRegion(flower_yellow2Texture),
                new TextureRegion(flower_yellow2_LTexture),
                new TextureRegion(flower_yellow2_RTexture)
        };
        flowerYellow2Animation = new Animation<>(0.3f, flowerYellow2Frames);
        flowerYellow2Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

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

        TextureRegion carrotStage1Left = new TextureRegion(carrotStage1LeftTexture);
        TextureRegion carrotStage1Center = new TextureRegion(carrotStage1CenterTexture);
        TextureRegion carrotStage1Right = new TextureRegion(carrotStage1RightTexture);
        carrotStage1Idle = carrotStage1Center;
        carrotStage1Animation = new Animation<>(0.25f, carrotStage1Left, carrotStage1Center, carrotStage1Right);
        carrotStage1Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion carrotStage2Left = new TextureRegion(carrotStage2LeftTexture);
        TextureRegion carrotStage2Center = new TextureRegion(carrotStage2CenterTexture);
        TextureRegion carrotStage2Right = new TextureRegion(carrotStage2RightTexture);
        carrotStage2Idle = carrotStage2Center;
        carrotStage2Animation = new Animation<>(0.2f, carrotStage2Left, carrotStage2Center, carrotStage2Right);
        carrotStage2Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion carrotStage3Left = new TextureRegion(carrotStage3LeftTexture);
        TextureRegion carrotStage3Center = new TextureRegion(carrotStage3CenterTexture);
        TextureRegion carrotStage3Right = new TextureRegion(carrotStage3RightTexture);
        carrotStage3Idle = carrotStage3Center;
        carrotStage3Animation = new Animation<>(0.15f, carrotStage3Left, carrotStage3Center, carrotStage3Right);
        carrotStage3Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion hempStage1Left = new TextureRegion(hempStage1LeftTexture);
        TextureRegion hempStage1Center = new TextureRegion(hempStage1CenterTexture);
        TextureRegion hempStage1Right = new TextureRegion(hempStage1RightTexture);
        hempStage1Idle = hempStage1Center;
        hempStage1Animation = new Animation<>(0.25f, hempStage1Left, hempStage1Center, hempStage1Right);
        hempStage1Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion hempStage2Left = new TextureRegion(hempStage2LeftTexture);
        TextureRegion hempStage2Center = new TextureRegion(hempStage2CenterTexture);
        TextureRegion hempStage2Right = new TextureRegion(hempStage2RightTexture);
        hempStage2Idle = hempStage2Center;
        hempStage2Animation = new Animation<>(0.2f, hempStage2Left, hempStage2Center, hempStage2Right);
        hempStage2Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        TextureRegion hempStage3Left = new TextureRegion(hempStage3LeftTexture);
        TextureRegion hempStage3Center = new TextureRegion(hempStage3CenterTexture);
        TextureRegion hempStage3Right = new TextureRegion(hempStage3RightTexture);
        hempStage3Idle = hempStage3Center;
        hempStage3Animation = new Animation<>(0.15f, hempStage3Left, hempStage3Center, hempStage3Right);
        hempStage3Animation.setPlayMode(Animation.PlayMode.LOOP_PINGPONG);

        wheatDeadFrame = new TextureRegion(wheatDeadTexture);

        leafRegions = new TextureRegion[] {
                new TextureRegion(leaf1Texture),
                new TextureRegion(leaf2Texture),
                new TextureRegion(leaf3Texture),
                new TextureRegion(leaf4Texture)
        };
        rainDropRegion = new TextureRegion(rainDropTexture);
        rainSplashAnimation = new Animation<>(0.08f, new TextureRegion[] {
                new TextureRegion(splash1Texture),
                new TextureRegion(splash2Texture),
                new TextureRegion(splash3Texture),
                new TextureRegion(splash4Texture)
        });
        rainSplashAnimation.setPlayMode(Animation.PlayMode.NORMAL);
        lightningAnimation = buildLightningAnimation();
    }

    public void dispose() {
        grassTexture.dispose();
        millTexture.dispose();
        barnTexture.dispose();
        farmHouseTexture.dispose();
        farmHouseLevel2Texture.dispose();
        millRuinTexture.dispose();
        wellTexture.dispose();
        field_dryTexture.dispose();
        field_wetTexture.dispose();
        silo_waterTexture.dispose();
        silo_wheatTexture.dispose();
        flower_blueTexture.dispose();
        flower_blue_LTexture.dispose();
        flower_blue_RTexture.dispose();
        disposeTexture(flower_orangeTexture);
        disposeTexture(flower_orange_LTexture);
        disposeTexture(flower_orange_RTexture);
        disposeTexture(flower_yellowTexture);
        disposeTexture(flower_yellow_LTexture);
        disposeTexture(flower_yellow_RTexture);
        disposeTexture(flower_yellow2Texture);
        disposeTexture(flower_yellow2_LTexture);
        disposeTexture(flower_yellow2_RTexture);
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
        carrotStage1LeftTexture.dispose();
        carrotStage1CenterTexture.dispose();
        carrotStage1RightTexture.dispose();
        carrotStage2LeftTexture.dispose();
        carrotStage2CenterTexture.dispose();
        carrotStage2RightTexture.dispose();
        carrotStage3LeftTexture.dispose();
        carrotStage3CenterTexture.dispose();
        carrotStage3RightTexture.dispose();
        hempStage1LeftTexture.dispose();
        hempStage1CenterTexture.dispose();
        hempStage1RightTexture.dispose();
        hempStage2LeftTexture.dispose();
        hempStage2CenterTexture.dispose();
        hempStage2RightTexture.dispose();
        hempStage3LeftTexture.dispose();
        hempStage3CenterTexture.dispose();
        hempStage3RightTexture.dispose();
        leaf1Texture.dispose();
        leaf2Texture.dispose();
        leaf3Texture.dispose();
        leaf4Texture.dispose();
        rainDropTexture.dispose();
        splash1Texture.dispose();
        splash2Texture.dispose();
        splash3Texture.dispose();
        splash4Texture.dispose();
        rockbig1Texture.dispose();
        rockbig2Texture.dispose();
        bush1Texture.dispose();
        bushpotTexture.dispose();
        parameters.dispose();
        disposeTexture(storm1Texture);
        disposeTexture(storm2Texture);
        disposeTexture(storm3Texture);
        disposeTexture(storm4Texture);
        if (clickSound != null) {
            clickSound.dispose();
        }
        if (ambientMusic != null) {
            ambientMusic.dispose();
        }
        disposeSound(barnSelectSound);
        disposeSound(homeSelectSound);
        disposeSound(plantingSound);
        disposeSound(wheatHarvestSound);
        disposeSound(vegetableHarvestSound);
        disposeSound(wellSound);
        disposeSound(wateringSound);
        disposeSound(wellSelectSound);
        disposeSound(upgradeSound);
        disposeSound(buySound);
        disposeSound(sellSound);
        disposeSound(storm1Sound);
        disposeSound(storm2Sound);
        disposeSound(rainSound);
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

    private Music loadMusic(String fileName) {
        try {
            FileHandle handle = Gdx.files.internal(fileName);
            if (handle.exists()) {
                return Gdx.audio.newMusic(handle);
            }
        } catch (Exception e) {
            Gdx.app.log("Assets", "Failed to load music: " + fileName);
        }
        return null;
    }

    private Texture loadTextureIfExists(String fileName) {
        FileHandle handle = Gdx.files.internal(fileName);
        return handle.exists() ? new Texture(handle) : null;
    }

    private Animation<TextureRegion> buildLightningAnimation() {
        Texture[] frames = new Texture[] { storm1Texture, storm2Texture, storm3Texture, storm4Texture };
        int available = 0;
        for (Texture tex : frames) {
            if (tex != null) {
                available++;
            }
        }
        if (available == 0) {
            return null;
        }
        TextureRegion[] regions = new TextureRegion[available];
        int idx = 0;
        for (Texture tex : frames) {
            if (tex != null) {
                regions[idx++] = new TextureRegion(tex);
            }
        }
        Animation<TextureRegion> anim = new Animation<>(0.08f, regions);
        anim.setPlayMode(Animation.PlayMode.NORMAL);
        return anim;
    }

    private Sound loadSound(String fileName) {
        try {
            FileHandle handle = Gdx.files.internal(fileName);
            if (handle.exists()) {
                return Gdx.audio.newSound(handle);
            }
        } catch (Exception e) {
            Gdx.app.log("Assets", "Failed to load sound: " + fileName);
        }
        return null;
    }

    private void disposeSound(Sound sound) {
        if (sound != null) {
            sound.dispose();
        }
    }

    private void disposeTexture(Texture texture) {
        if (texture != null) {
            texture.dispose();
        }
    }
}
