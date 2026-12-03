package nangorblast.enemy;

import java.util.HashSet;
import java.util.Set;
import nangorblast.core.Position;
import nangorblast.player.Player;
import nangorblast.world.Tile;


public class LaserTrapTile extends Tile {

    private boolean active = true;
    private boolean warning = false;
    private int activationId = 0;
    private Object hitSource = new Object();               
    private final Set<Player> hitPlayers = new HashSet<>();

    public LaserTrapTile(Position pos) {
        super(pos);
    }

    public Position getPosition() {
        return position;
    }

    public void activate(int id) {
        active = true;
        warning = false;
        activationId = id;
        hitSource = new Object();
        hitPlayers.clear();
    }

    public void deactivate() {
        active = false;
        warning = false;
    }

    public void startWarning() {
        if (!active) {
            warning = true;
        }
    }

    public boolean tryDamage(Player p) {
        if (!active || hitPlayers.contains(p)) {
            return false;
        }
        boolean damaged = p.takeDamage(hitSource);
        if (damaged) {
            hitPlayers.add(p);
        }
        return damaged;
    }

    public boolean isActive() {
        return active;
    }

    public boolean isWarning() {
        return warning;
    }

    public int getActivationId() {
        return activationId;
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
        return active ? 'L' : 'l';
    }
}
