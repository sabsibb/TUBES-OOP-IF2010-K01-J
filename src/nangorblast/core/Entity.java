package nangorblast.core;

import java.util.Objects;

/** Induk Player, Enemy, Bomb, dan Explosion. */
public abstract class Entity implements Updatable {

    private Position position;
    private boolean active = true;

    protected Entity(Position start) {
        this.position = Objects.requireNonNull(start, "start");
    }

    public Position getPosition() {
        return position;
    }

    protected void setPosition(Position p) {
        this.position = Objects.requireNonNull(p, "position");
    }

    public boolean isActive() {
        return active;
    }

    protected void setActive(boolean a) {
        this.active = a;
    }

    @Override
    public abstract void update(double dt);
}
