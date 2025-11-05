package com.valsara.sunnyseeds.map;

public enum TileType {
    GRASS("grass", 0),
    PATH("path", 1),
    FIELD("field", 2),
    HOUSE("house", 3);

    private final String name;
    private final int id;

    TileType(String name, int id) {
        this.name = name;
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public int getId() {
        return id;
    }
}