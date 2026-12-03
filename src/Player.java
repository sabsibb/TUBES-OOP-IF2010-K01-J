
package model.entity;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Predicate;
import model.Position;
import model.Resettable;
import model.enums.BombType;
import model.enums.Direction;

/** Mengatur status, pergerakan, dan kemampuan Player. */
public final class Player extends Entity implements Resettable {
    private static final int START_LIVES = 3;
    private static final int MAX_LIVES = 5;
    private static final int MAX_CAPACITY = 3;
    private static final int MAX_RANGE = 5;
    private static final double BASE_SPEED = 4.0;          // tile per detik
    private static final double RESPAWN_INVULN = 1.5;      // detik

    private Direction direction;
    private int lives;
    private int bombCapacity;
    private int activeBombs;
    private int blastRange;
    private double speed;
    private double invulnerableTimer;
    private boolean remoteUnlocked;
    private BombType selectedBombType;
    private final Position spawnPoint;
    private double moveCooldown;
    private Object lastHitSource;

    public Player(Position spawn) {
        super(spawn);
        this.spawnPoint = spawn;
        reset();
    }

    @Override
    public void update(double dt) {
        if (dt < 0) {
            throw new IllegalArgumentException("dt tidak boleh negatif");
        }
        invulnerableTimer = Math.max(0, invulnerableTimer - dt);
        moveCooldown = Math.max(0, moveCooldown - dt);
    }

    /** Menggerakkan Player satu tile jika tidak terhalang dan cooldown selesai. */
    public boolean move(Direction d, Predicate<Position> blocked) {
        Objects.requireNonNull(d);
        Objects.requireNonNull(blocked);

        if (!isAlive()) {
            return false;
        }

        direction = d;
        if (moveCooldown > 0) {
            return false;
        }

        Position target = getPosition().step(d);
        if (blocked.test(target)) {
            return false;
        }

        setPosition(target);
        moveCooldown = 1.0 / speed;
        return true;
    }

    /** Mengurangi nyawa dan melakukan respawn jika Player masih hidup. */
    public boolean takeDamage(Object source) {
        if (!isAlive() || isInvulnerable()) {
            return false;
        }

        if (source != null && source == lastHitSource) {
            return false;
        }

        lastHitSource = source;
        lives--;

        if (lives <= 0) {
            setActive(false);
        } else {
            respawn(spawnPoint);
        }

        return true;
    }

    /** Mengembalikan Player ke posisi respawn. */
    public void respawn(Position at) {
        setPosition(Objects.requireNonNull(at));
        setActive(true);
        invulnerableTimer = RESPAWN_INVULN;
        moveCooldown = 0;
    }

    @Override
    public void reset() {
        setPosition(spawnPoint);
        setActive(true);
        direction = Direction.DOWN;
        lives = START_LIVES;
        bombCapacity = 1;
        activeBombs = 0;
        blastRange = 1;
        speed = BASE_SPEED;
        invulnerableTimer = 0;
        remoteUnlocked = false;
        selectedBombType = BombType.NORMAL;
        moveCooldown = 0;
        lastHitSource = null;
    }

    public boolean isAlive() {
        return isActive() && lives > 0;
    }

    public boolean isInvulnerable() {
        return invulnerableTimer > 0;
    }

    public boolean canPlaceBomb() {
        return isAlive() && activeBombs < bombCapacity;
    }

    public void onBombPlaced() {
        activeBombs++;
    }

    public void onBombExploded() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    /** Memilih jenis bomb yang tersedia. */
    public boolean selectBomb(BombType t) {
        if (t == null || (t == BombType.REMOTE && !remoteUnlocked)) {
            return false;
        }

        selectedBombType = t;
        return true;
    }

    /** Mengembalikan daftar jenis bomb yang tersedia. */
    public List<BombType> availableBombTypes() {
        List<BombType> types = new ArrayList<>(List.of(BombType.NORMAL, BombType.PUMPED));

        if (remoteUnlocked) {
            types.add(BombType.REMOTE);
        }

        return types;
    }

    public void addBombCapacity() {
        bombCapacity = Math.min(MAX_CAPACITY, bombCapacity + 1);
    }

    public void addBlastRange() {
        blastRange = Math.min(MAX_RANGE, blastRange + 1);
    }

    /** Menambah kecepatan hingga maksimal dua kali kecepatan awal. */
    public void addSpeed() {
        speed = Math.min(BASE_SPEED * 2.0, speed + BASE_SPEED * 0.5);
    }

    public void unlockRemote() {
        remoteUnlocked = true;
    }

    public void addLife() {
        lives = Math.min(MAX_LIVES, lives + 1);
    }

    public Direction getDirection() {
        return direction;
    }

    public int getLives() {
        return lives;
    }

    public int getBombCapacity() {
        return bombCapacity;
    }

    public int getActiveBombs() {
        return activeBombs;
    }

    public int getBlastRange() {
        return blastRange;
    }

    public double getSpeed() {
        return speed;
    }

    public BombType getSelectedBombType() {
        return selectedBombType;
    }

    public boolean isRemoteUnlocked() {
        return remoteUnlocked;
    }
}
