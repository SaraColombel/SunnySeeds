package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.graphics.g2d.SpriteBatch;
import com.badlogic.gdx.graphics.g2d.BitmapFont;

public interface IInspectable {
    void renderUI(SpriteBatch batch, BitmapFont font);

    void onClick();
}