package nangorblast.world;

import nangorblast.core.Position;

public class ExitTile extends Tile {
    // pintu keluar, yaitu tanda ( X ) di dalam map
    public ExitTile(Position position) {
        super(position);
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public char symbol() {
        return 'X';
    }
}
