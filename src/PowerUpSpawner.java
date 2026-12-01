
package manager;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import java.util.Optional;
import java.util.Random;
import model.Position;
import model.Resettable;
import model.entity.Player;
import model.enums.PowerUpType;
import model.powerup.PowerUp;

/** Mengatur spawn, penempatan, dan pengambilan Power-Up. */
public final class PowerUpSpawner implements Resettable {
    private final List<PowerUp> powerUps = new ArrayList<>();
    private final Random random;
    private static final double DROP_CHANCE = 0.30;

    public PowerUpSpawner() { this(new Random()); }

    /** Constructor dengan Random untuk keperluan testing. */
    public PowerUpSpawner(Random random) { this.random = random; }

    /** Spawn Power-Up saat block hancur. */
    public Optional<PowerUp> onBlockDestroyed(Position pos) {
        if (random.nextDouble() >= DROP_CHANCE) return Optional.empty();
        PowerUpType[] types = PowerUpType.values();
        return Optional.of(placeFixed(pos, types[random.nextInt(types.length)]));
    }

    /** Menempatkan Power-Up pada posisi tertentu. */
    public PowerUp placeFixed(Position pos, PowerUpType t) {
        PowerUp p = new PowerUp(pos, t);
        powerUps.add(p);
        return p;
    }

    /** Mengambil Power-Up saat Player berada di posisinya. */
    public Optional<PowerUp> collectFor(Player p) {
        if (!p.isAlive()) return Optional.empty();
        for (Iterator<PowerUp> it = powerUps.iterator(); it.hasNext(); ) {
            PowerUp pu = it.next();
            if (pu.isActive() && pu.getPosition().equals(p.getPosition())) {
                pu.applyTo(p);
                it.remove();
                return Optional.of(pu);
            }
        }
        return Optional.empty();
    }

    @Override public void reset() { powerUps.clear(); }
    public List<PowerUp> getPowerUps() { return List.copyOf(powerUps); }
}
