package nangorblast.world;

import nangorblast.core.Position;
import nangorblast.player.BombType;

public abstract class Block {
    // dasar block, implementasi untuk fitur F04.1 
    private final Position position;
    private boolean active = true;

    protected Block(Position position) {
        this.position = position;
    }

    public Position getPosition() {
        return position;
    }

    public boolean isActive() {
        return active;
    }

    protected void deactivate() {
        active = false;
    }

    // dipanggil saat block terkena ledakan, bernilai true kalau block hancur
    public abstract boolean onHit(BombType type); // ini masih nunggu @jevon yah temen-temen

    public abstract char symbol();
}