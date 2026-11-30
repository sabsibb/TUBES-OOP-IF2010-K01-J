package nangorblast.enemy;

import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.world.Tile;

public class SwitchTile extends Tile {

    private SecuritySystem system;

    public SwitchTile(Position pos) {
        super(pos);
    }

    public Position getPosition() {
        return position;
    }

    public void setSecuritySystem(SecuritySystem s) {
        this.system = s;
    }

    @Override
    public void onEnter(Entity e) {
        if (e instanceof Player && system != null) {
            system.activate();
        }
    }

    @Override
    public boolean isWalkable() {
        return true;
    }

    @Override
    public boolean blocksExplosion() {
        return false;
    }

    @Override
    public boolean passableForValidation(boolean switchActive) {
        return true;
    }

    @Override
    public char symbol() {
        return 'S';
    }
}
