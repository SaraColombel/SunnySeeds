package com.valsara.sunnyseeds.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.graphics.g2d.TextureRegion;
import com.badlogic.gdx.graphics.g2d.freetype.FreeTypeFontGenerator;
import com.badlogic.gdx.scenes.scene2d.Actor;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.InputEvent;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.scenes.scene2d.ui.Slider;
import com.badlogic.gdx.scenes.scene2d.utils.ChangeListener;
import com.badlogic.gdx.scenes.scene2d.utils.ClickListener;
import com.badlogic.gdx.scenes.scene2d.utils.TextureRegionDrawable;
import com.badlogic.gdx.utils.Align;
import com.valsara.sunnyseeds.logic.GameScreen;
import com.valsara.sunnyseeds.logic.GameState;

/**
 * Simple parameters window with volume sliders, save and quit buttons.
 */
public final class ParametersMenu {

    private static Texture backgroundTex;
    private static Texture sliderBgTex;
    private static Texture sliderFillTex;
    private static Texture knobTex;
    private static Texture saveTex;
    private static Texture quitTex;

    private static BitmapFont titleFont;
    private static BitmapFont labelFont;

    private ParametersMenu() {
    }

    public static void show(Stage uiStage, GameScreen gameScreen, GameState gameState) {
        if (uiStage == null || gameScreen == null || gameState == null) {
            return;
        }

        ensureAssets();

        Group root = new Group();

        Image bg = new Image(backgroundTex);
        float scale = 0.5f;
        bg.setSize(bg.getWidth() * scale, bg.getHeight() * scale);
        root.setSize(bg.getWidth(), bg.getHeight());
        root.addActor(bg);

        Label title = new Label("Paramètres", new Label.LabelStyle(titleFont, Color.valueOf("5A4630")));
        title.setAlignment(Align.center);
        centerHorizontally(title, bg.getWidth(), bg.getHeight() - 80f);
        root.addActor(title);

        float sliderScale = 0.32f;
        Slider.SliderStyle sliderStyle = buildSliderStyle(sliderScale);
        float sliderWidth = bg.getWidth() * 0.6f;
        float sliderHeight = sliderBgTex.getHeight() * sliderScale;
        float sliderX = (bg.getWidth() - sliderWidth) / 2f;
        float firstSliderY = bg.getHeight() - 230f;
        float sliderSpacing = sliderHeight + 90f;

        addSlider(root, sliderStyle, sliderX, firstSliderY, sliderWidth, sliderHeight,
                "Musique", gameScreen.getMusicVolume(), value -> gameScreen.setMusicVolume(value));

        addSlider(root, sliderStyle, sliderX, firstSliderY - sliderSpacing, sliderWidth, sliderHeight,
                "Effets sonores", gameScreen.getSfxVolume(), value -> gameScreen.setSfxVolume(value));

        float buttonScale = 0.35f;
        Image saveButton = new Image(saveTex);
        saveButton.setSize(saveButton.getWidth() * buttonScale, saveButton.getHeight() * buttonScale);
        saveButton.setPosition((bg.getWidth() - saveButton.getWidth()) / 2f, 60f);
        root.addActor(saveButton);
        saveButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                boolean success = gameState.saveToFile();
                MessageOverlay.show(uiStage,
                        success ? "Partie sauvegardée." : "Échec de la sauvegarde.",
                        success,
                        labelFont);
            }
        });

        Image quitButton = new Image(quitTex);
        quitButton.setSize(quitButton.getWidth() * buttonScale, quitButton.getHeight() * buttonScale);
        quitButton.setPosition((bg.getWidth() - quitButton.getWidth()) / 2f, 5f);
        root.addActor(quitButton);
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Label closeLabel = new Label("X", new Label.LabelStyle(labelFont, Color.valueOf("5A4630")));
        closeLabel.pack();
        closeLabel.setPosition(bg.getWidth() - closeLabel.getWidth() - 70f,
                bg.getHeight() - closeLabel.getHeight() - 50f);
        closeLabel.setTouchable(Touchable.enabled);
        root.addActor(closeLabel);
        closeLabel.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                uiStage.clear();
            }
        });

        centerRoot(uiStage, root);
        uiStage.addActor(root);
    }

    private static void addSlider(Group root,
            Slider.SliderStyle style,
            float x,
            float y,
            float width,
            float height,
            String labelText,
            float initialValue,
            VolumeConsumer consumer) {
        Label label = new Label(labelText, new Label.LabelStyle(labelFont, Color.valueOf("5A4630")));
        label.pack();
        label.setAlignment(Align.center);
        float labelX = x + (width - label.getWidth()) / 2f;
        label.setPosition(labelX, y + height + 18f);
        root.addActor(label);

        Slider slider = new Slider(0f, 1f, 0.01f, false, style);
        slider.setSize(width, height);
        slider.setPosition(x, y);
        slider.setValue(initialValue);
        slider.addListener(new ChangeListener() {
            @Override
            public void changed(ChangeEvent event, Actor actor) {
                consumer.accept(slider.getValue());
            }
        });

        root.addActor(slider);
    }

    private static void ensureAssets() {
        if (backgroundTex == null) {
            backgroundTex = new Texture(Gdx.files.internal("Figma/bg.png"));
        }
        if (sliderBgTex == null) {
            sliderBgTex = new Texture(Gdx.files.internal("sound_bar.png"));
        }
        if (sliderFillTex == null) {
            sliderFillTex = new Texture(Gdx.files.internal("sound_bar_full.png"));
        }
        if (knobTex == null) {
            knobTex = new Texture(Gdx.files.internal("knob.png"));
        }
        if (saveTex == null) {
            saveTex = new Texture(Gdx.files.internal("Save.png"));
        }
        if (quitTex == null) {
            quitTex = new Texture(Gdx.files.internal("Quitter.png"));
        }
        if (titleFont == null || labelFont == null) {
            FreeTypeFontGenerator regularGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Regular.ttf"));
            FreeTypeFontGenerator boldGen = new FreeTypeFontGenerator(Gdx.files.internal("fonts/Nunito-Bold.ttf"));

            FreeTypeFontGenerator.FreeTypeFontParameter titleParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
            titleParam.size = 42;
            titleFont = boldGen.generateFont(titleParam);

            FreeTypeFontGenerator.FreeTypeFontParameter labelParam = new FreeTypeFontGenerator.FreeTypeFontParameter();
            labelParam.size = 26;
            labelFont = regularGen.generateFont(labelParam);

            regularGen.dispose();
            boldGen.dispose();
        }
    }

    private static Slider.SliderStyle buildSliderStyle(float scale) {
        TextureRegionDrawable backgroundDrawable = new TextureRegionDrawable(new TextureRegion(sliderBgTex));
        backgroundDrawable.setMinSize(sliderBgTex.getWidth() * scale, sliderBgTex.getHeight() * scale);

        TextureRegionDrawable fillDrawable = new TextureRegionDrawable(new TextureRegion(sliderFillTex));
        fillDrawable.setMinSize(sliderFillTex.getWidth() * scale, sliderFillTex.getHeight() * scale);

        TextureRegionDrawable knobDrawable = new TextureRegionDrawable(new TextureRegion(knobTex));
        knobDrawable.setMinSize(knobTex.getWidth() * scale, knobTex.getHeight() * scale);

        Slider.SliderStyle style = new Slider.SliderStyle();
        style.background = backgroundDrawable;
        style.knobBefore = fillDrawable;
        style.knobAfter = backgroundDrawable;
        style.knob = knobDrawable;
        return style;
    }

    private static void centerRoot(Stage stage, Group root) {
        float viewportWidth = stage.getViewport().getWorldWidth();
        float viewportHeight = stage.getViewport().getWorldHeight();
        float x = (viewportWidth - root.getWidth()) / 2f;
        float y = (viewportHeight - root.getHeight()) / 2f;
        root.setPosition(x, y);
    }

    private static void centerHorizontally(Label label, float parentWidth, float y) {
        label.pack();
        float x = (parentWidth - label.getWidth()) / 2f;
        label.setPosition(x, y);
    }

    @FunctionalInterface
    private interface VolumeConsumer {
        void accept(float value);
    }
}
