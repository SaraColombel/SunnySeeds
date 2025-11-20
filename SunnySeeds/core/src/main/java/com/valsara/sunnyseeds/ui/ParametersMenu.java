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

    private static final float BG_SCALE = 0.6f;
    private static final float TITLE_TOP_MARGIN = 60f;
    private static final float SLIDER_SCALE = 0.15f;
    private static final float SLIDER_WIDTH_RATIO = 0.7f;
    private static final float FIRST_SLIDER_TOP_MARGIN = 420f;
    private static final float SLIDER_VERTICAL_GAP = 180f;
    private static final float SAVE_BUTTON_SCALE = 0.45f;
    private static final float QUIT_BUTTON_SCALE = 0.4f;
    private static final float SAVE_BUTTON_BOTTOM_MARGIN = 150f;
    private static final float BUTTON_HORIZONTAL_PADDING = 0f;
    private static final float QUIT_BUTTON_GAP = 18f;

    private ParametersMenu() {
    }

    public static void show(Stage uiStage, GameScreen gameScreen, GameState gameState) {
        if (uiStage == null || gameScreen == null || gameState == null) {
            return;
        }

        ensureAssets();

        Group root = new Group();

        Image bg = new Image(backgroundTex);
        bg.setSize(bg.getWidth() * BG_SCALE, bg.getHeight() * BG_SCALE);
        root.setSize(bg.getWidth(), bg.getHeight());
        root.addActor(bg);

        Label title = new Label("Paramètres", new Label.LabelStyle(titleFont, Color.valueOf("5A4630")));
        title.setAlignment(Align.center);
        centerHorizontally(title, bg.getWidth(), bg.getHeight() - TITLE_TOP_MARGIN);
        root.addActor(title);

        Slider.SliderStyle sliderStyle = buildSliderStyle(SLIDER_SCALE);
        float sliderWidth = bg.getWidth() * SLIDER_WIDTH_RATIO;
        float sliderHeight = sliderBgTex.getHeight() * SLIDER_SCALE;
        float sliderX = (bg.getWidth() - sliderWidth) / 2f;
        float firstSliderY = bg.getHeight() - FIRST_SLIDER_TOP_MARGIN;
        float sliderSpacing = SLIDER_VERTICAL_GAP;

        addSlider(root, sliderStyle, sliderX, firstSliderY, sliderWidth, sliderHeight,
                "Musique", gameScreen.getMusicVolume(), value -> gameScreen.setMusicVolume(value));

        addSlider(root, sliderStyle, sliderX, firstSliderY - sliderSpacing, sliderWidth, sliderHeight,
                "Effets sonores", gameScreen.getSfxVolume(), value -> gameScreen.setSfxVolume(value));

        Image saveButton = new Image(saveTex);
        saveButton.setSize(saveButton.getWidth() * SAVE_BUTTON_SCALE, saveButton.getHeight() * SAVE_BUTTON_SCALE);
        float saveButtonX = ((bg.getWidth() - saveButton.getWidth()) / 2f) + BUTTON_HORIZONTAL_PADDING;
        float saveButtonY = SAVE_BUTTON_BOTTOM_MARGIN;
        saveButton.setPosition(saveButtonX, saveButtonY);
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
        quitButton.setSize(quitButton.getWidth() * QUIT_BUTTON_SCALE, quitButton.getHeight() * QUIT_BUTTON_SCALE);
        float quitButtonX = ((bg.getWidth() - quitButton.getWidth()) / 2f) + BUTTON_HORIZONTAL_PADDING;
        float quitButtonY = saveButtonY - quitButton.getHeight() - QUIT_BUTTON_GAP;
        quitButton.setPosition(quitButtonX, quitButtonY);
        root.addActor(quitButton);
        quitButton.addListener(new ClickListener() {
            @Override
            public void clicked(InputEvent event, float x, float y) {
                Gdx.app.exit();
            }
        });

        Label closeLabel = new Label("X", new Label.LabelStyle(labelFont, Color.valueOf("5A4630")));
        closeLabel.pack();
        closeLabel.setPosition(bg.getWidth() - closeLabel.getWidth() - 45f,
                bg.getHeight() - closeLabel.getHeight() - 30f);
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
        label.setPosition(labelX, y + height + 20f);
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
            backgroundTex = new Texture(Gdx.files.internal("Figma/UI.png"));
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
