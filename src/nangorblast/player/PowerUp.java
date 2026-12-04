package nangorblast.player;

import java.util.Objects;

import nangorblast.core.Position;

public final class PowerUp {

    private final Position position;
    private final PowerUpType type;
    private boolean active = true;

    public PowerUp(Position position, PowerUpType type) {
        this.position = Objects.requireNonNull(position, "position");
        this.type = Objects.requireNonNull(type, "type");
    }

    void collect(Player p) {
        if (!active) {
            return;
        }
        type.applyTo(p);
        active = false;
    }

    public Position getPosition() {
        return position;
    }

    public PowerUpType getType() {
        return type;
    }

    public boolean isActive() {
        return active;
    }

    public char symbol() {
        return type.symbol();
    }
}
