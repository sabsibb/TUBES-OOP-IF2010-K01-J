package nangorblast.world;

import nangorblast.core.Entity;
import nangorblast.core.Position;

public abstract class Tile {
    // merupakan superclass dari semua tipe tile, nantinya tile-tile khusus seperti Switch, Gate, LaserTrap akan mengextend class ini
    protected final Position position;

    protected Tile(Position position) {
        this.position = position;
    }

    public abstract boolean isWalkable();

    // kondisi tidak menghalangi ledakan (akan dioverride oleh GateTile)
    public boolean blocksExplosion() {
        return false;
    }

    // akan dipakai MapValidator nantinya
    // switchActive = true berarti semua Gate dianggap terbuka
    public boolean passableForValidation(boolean switchActive) {
        return isWalkable();
    }

    // dipanggil saat entitas masuk ke tile ini (akan dioverride oleh SwitchTile)
    public void onEnter(Entity e) {
    }

    public void update(double dt) {
    }

    public abstract char symbol();
}
