package com.valsara.sunnyseeds.map;

public class TileMap {

    private static final int TILE_SIZE = 64;   // taille en pixels
    private static final int WIDTH = 30;       // colonnes
    private static final int HEIGHT = 17;      // lignes

    private final TileType[][] tiles;

    public TileMap() {
        tiles = new TileType[HEIGHT][WIDTH];
    }

    public TileType[][] getTiles() {
        return tiles;
    }

    public int getWidth() {
        return WIDTH;
    }

    public int getHeight() {
        return HEIGHT;
    }

    public static int getTileSize() {
        return TILE_SIZE;
    }
}
