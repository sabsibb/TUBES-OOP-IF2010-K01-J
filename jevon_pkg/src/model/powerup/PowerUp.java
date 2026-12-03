
package model.powerup;
import model.Position;
import model.entity.Entity;
import model.entity.Player;
import model.enums.PowerUpType;

// Power-up yang bisa diambil Player untuk mendapatkan efek tertentu.
public final class PowerUp extends Entity {
    private final PowerUpType type;

    public PowerUp(Position at, PowerUpType t) {
        super(at);
        this.type = t;
    }

    public PowerUpType getType() {
        return type;
    }

    // Memberikan efek power-up lalu menghilangkannya dari map.
    public void applyTo(Player p) {
        if (!isActive()) {
            return;
        }
        type.apply(p);
        setActive(false);
    }

    // Power-up tidak memiliki proses update khusus.
    @Override
    public void update(double dt) {
    }
}
