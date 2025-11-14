package com.valsara.sunnyseeds.entities;

import com.badlogic.gdx.scenes.scene2d.Stage;

public interface IInspectable {
    void renderUI(Stage uiStage);

    void onClick();
}