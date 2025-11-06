package com.valsara.sunnyseeds.map;

import com.valsara.sunnyseeds.Constants;

public class TileMap {

    private final TileType[][] tiles;

    public TileMap() {
        tiles = new TileType[Constants.MAP_HEIGHT][Constants.MAP_WIDTH];
    }

    public TileType[][] getTiles() {
        return tiles;
    }

    public int getWidth() {
        return Constants.MAP_WIDTH;
    }

    public int getHeight() {
        return Constants.MAP_HEIGHT;
    }

    public static int getTileSize() {
        return Constants.TILE_SIZE;
    }
}
