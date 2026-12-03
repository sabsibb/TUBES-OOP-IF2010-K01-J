package nangorblast.player;

import java.util.Objects;

import nangorblast.core.Direction;
import nangorblast.core.Entity;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.world.GameMap;

// index 0 = P1, 1 = P2 (co-op)
public class Player extends Entity {

    public static final double BASE_SPEED = 4.0; // tile/detik
    public static final int START_LIVES = 3;
    public static final int MAX_LIVES = 5;
    public static final int START_CAPACITY = 1;
    public static final int MAX_CAPACITY = 3;
    public static final int START_RANGE = 1;
    public static final int MAX_RANGE = 5;
    public static final double INVULNERABLE_TIME = 1.5;
    private static final double SPEED_STEP = BASE_SPEED * 0.5;
    private static final double MAX_SPEED = BASE_SPEED * 2.0;

    private final int index;
    private final Position spawn;
    private Direction direction = Direction.DOWN;
    private int lives = START_LIVES;
    private int bombCapacity = START_CAPACITY;
    private int activeBombs;
    private int blastRange = START_RANGE;
    private double speed = BASE_SPEED;
    private boolean remoteUnlocked;
    private BombType selectedBomb = BombType.NORMAL;

    private double invulnerableTimer;
    private double moveCooldown;
    private boolean waitingRespawn;
    private Object lastDamageSource;

    public Player(int index, Position spawn) {
        super(spawn);
        if (index < 0 || index >= Game.MAX_PLAYERS) {
            throw new IllegalArgumentException("index pemain harus 0.." + (Game.MAX_PLAYERS - 1) + ", dapat " + index);
        }
        this.index = index;
        this.spawn = spawn;
    }

    @Override
    public void update(double dt) {
        if (dt < 0 || Double.isNaN(dt)) {
            throw new IllegalArgumentException("dt tidak valid: " + dt);
        }
        if (!isAlive()) {
            return;
        }
        invulnerableTimer = Math.max(0, invulnerableTimer - dt);
        moveCooldown = Math.max(0, moveCooldown - dt);
    }

    // arah hadap tetep ganti walaupun ga bisa jalan, kepake buat kick
    public void move(Direction d, Game game) {
        Objects.requireNonNull(d, "direction");
        Objects.requireNonNull(game, "game");
        if (!isAlive() || waitingRespawn) {
            return;
        }
        direction = d;
        if (moveCooldown > 0) {
            return;
        }
        Position next = getPosition().step(d);
        GameMap map = game.getCurrentMap();
        if (!map.isWalkable(next)
                || game.getBombSystem().hasBombAt(next)
                || game.getEnemyManager().isOccupied(next)) {
            return;
        }
        setPosition(next);
        moveCooldown = 1.0 / speed;
        map.getTile(next).onEnter(this);
    }

    // source = penanda 1 serangan, biar serangan yang sama ga ngurangin nyawa 2x
    public boolean takeDamage(Object source) {
        Objects.requireNonNull(source, "source");
        if (!isAlive() || isInvulnerable() || source == lastDamageSource) {
            return false;
        }
        lastDamageSource = source;
        lives--;
        if (lives == 0) {
            setActive(false);
            return true;
        }
        // langsung kebal biar ga kena lagi di tick yang sama
        invulnerableTimer = INVULNERABLE_TIME;
        waitingRespawn = true;
        return true;
    }

    // posisi respawn dicari Game karena Game yang tau tile mana yang lagi kepake
    public void respawnAt(Position p) {
        Objects.requireNonNull(p, "position");
        if (!waitingRespawn) {
            return;
        }
        setPosition(p);
        direction = Direction.DOWN;
        moveCooldown = 0;
        waitingRespawn = false;
        invulnerableTimer = INVULNERABLE_TIME;
    }

    // Normal -> Pumped -> Remote (kalau udah punya detonator) -> Normal
    void cycleBombType() {
        selectedBomb = switch (selectedBomb) {
            case NORMAL -> BombType.PUMPED;
            case PUMPED -> remoteUnlocked ? BombType.REMOTE : BombType.NORMAL;
            case REMOTE -> BombType.NORMAL;
        };
    }

    boolean canPlaceBomb() {
        return isAlive() && !waitingRespawn && activeBombs < bombCapacity;
    }

    void onBombPlaced() {
        activeBombs++;
    }

    void onBombFinished() {
        activeBombs = Math.max(0, activeBombs - 1);
    }

    void increaseBombCapacity() {
        bombCapacity = Math.min(MAX_CAPACITY, bombCapacity + 1);
    }

    void increaseBlastRange() {
        blastRange = Math.min(MAX_RANGE, blastRange + 1);
    }

    void increaseSpeed() {
        speed = Math.min(MAX_SPEED, speed + SPEED_STEP);
    }

    void unlockRemote() {
        remoteUnlocked = true;
    }

    void addLife() {
        lives = Math.min(MAX_LIVES, lives + 1);
    }

    public boolean isAlive() {
        return lives > 0;
    }

    public boolean isInvulnerable() {
        return invulnerableTimer > 0;
    }

    public boolean isWaitingRespawn() {
        return waitingRespawn;
    }

    public int getIndex() {
        return index;
    }

    public Position getSpawn() {
        return spawn;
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

    public boolean hasRemoteDetonator() {
        return remoteUnlocked;
    }

    public BombType getSelectedBombType() {
        return selectedBomb;
    }

    public char symbol() {
        return index == 0 ? 'P' : 'Q';
    }
}
