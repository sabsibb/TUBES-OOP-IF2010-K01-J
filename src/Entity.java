/** Kelas dasar semua objek yang punya posisi di grid (Player, Enemy, Boss, dst). */
public abstract class Entity implements Updatable {
    private Position position;
    private boolean active = true;

    protected Entity(Position start) {
        this.position = start;
    }

    public Position getPosition() {
        return position;
    }

    protected void setPosition(Position p) {
        this.position = p;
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
