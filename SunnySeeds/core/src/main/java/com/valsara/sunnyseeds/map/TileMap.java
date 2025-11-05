package com.valsara.sunnyseeds.map;

public class TileMap {

    private static final int TILE_SIZE = 64;   // taille en pixels
    private static final int WIDTH = 30;       // colonnes
    private static final int HEIGHT = 17;      // lignes

    private final TileType[][] tiles;

    public TileMap() {
        tiles = new TileType[HEIGHT][WIDTH];
        generateBasicMap();
    }

    private void generateBasicMap() {
        // Remplir toute la map d'herbe
        for (int y = 0; y < HEIGHT; y++) {
            for (int x = 0; x < WIDTH; x++) {
                tiles[y][x] = TileType.GRASS;
            }
        }

        // Exemple de petit chemin horizontal
        for (int x = 5; x < 20; x++) {
            tiles[10][x] = TileType.PATH;
        }

        // Exemple : placer une "maison" de 2x2 tiles
        tiles[12][15] = TileType.HOUSE;
        tiles[12][16] = TileType.HOUSE;
        tiles[13][15] = TileType.HOUSE;
        tiles[13][16] = TileType.HOUSE;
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
