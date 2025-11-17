package com.valsara.sunnyseeds.ui;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.graphics.Color;
import com.badlogic.gdx.graphics.Texture;
import com.badlogic.gdx.graphics.g2d.BitmapFont;
import com.badlogic.gdx.scenes.scene2d.Group;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.Touchable;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import com.badlogic.gdx.scenes.scene2d.ui.Image;
import com.badlogic.gdx.scenes.scene2d.ui.Label;
import com.badlogic.gdx.utils.Align;

/**
 * Utility to display short overlay messages in the UI.
 */
public final class MessageOverlay {

    private static Texture messageBgTex;

    private MessageOverlay() {
    }

    public static void show(Stage uiStage, String text, boolean success, BitmapFont font) {
        if (uiStage == null || text == null || text.isEmpty()) {
            return;
        }
        if (messageBgTex == null) {
            messageBgTex = new Texture(Gdx.files.internal("Figma/messageUI.png"));
        }

        Group overlay = new Group();
        Image bg = new Image(messageBgTex);
        float scale = 0.5f;
        bg.setSize(bg.getWidth() * scale, bg.getHeight() * scale);
        overlay.setSize(bg.getWidth(), bg.getHeight());
        overlay.addActor(bg);

        BitmapFont resolvedFont = font != null ? font : new BitmapFont();
        Label.LabelStyle style = new Label.LabelStyle(resolvedFont, success ? Color.valueOf("5A4630") : Color.RED);
        Label messageLabel = new Label(text, style);
        float padding = 10f;
        messageLabel.setWidth(bg.getWidth() - padding * 2 - 15f);
        messageLabel.setWrap(true);
        messageLabel.setAlignment(Align.center);
        messageLabel.invalidateHierarchy();
        float prefHeight = messageLabel.getPrefHeight();
        messageLabel.setHeight(prefHeight);

        float labelX = padding;
        float labelY = (bg.getHeight() - prefHeight) / 2f;
        messageLabel.setPosition(labelX, labelY);
        overlay.addActor(messageLabel);

        overlay.setTouchable(Touchable.disabled);
        overlay.getColor().a = 0f;

        float viewportWidth = uiStage.getViewport().getWorldWidth();
        float viewportHeight = uiStage.getViewport().getWorldHeight();
        float overlayX = (viewportWidth - bg.getWidth()) / 2f;
        float overlayY = viewportHeight * 0.1f - 20f;
        overlay.setPosition(overlayX, overlayY);

        overlay.addAction(Actions.sequence(
                Actions.fadeIn(0.2f),
                Actions.delay(2f),
                Actions.fadeOut(0.3f),
                Actions.removeActor()));

        uiStage.addActor(overlay);
    }
}
