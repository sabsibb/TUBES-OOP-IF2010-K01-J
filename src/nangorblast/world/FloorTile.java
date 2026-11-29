package nangorblast.world;

import nangorblast.core.Position;

public class FloorTile extends Tile {
    // lantai biasa, yaitu titik ( . ) di dalam map. juga dipakai di bawah block dan titik spawn
    public FloorTile(Position position) {
        super(position);
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public char symbol() {
        return '.';
    }
}