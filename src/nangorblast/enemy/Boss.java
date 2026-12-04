package nangorblast.enemy;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import nangorblast.core.Direction;
import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.player.Player;
import nangorblast.player.ScoreSource;

/**
 * Kerangka boss (F05.3.1) untuk Cerberus dan Altair.
 * B05: siklus serang memakai State pattern (BossCycleState); Boss bergantung
 * pada interface AttackPattern dan BossCycleState, bukan kelas konkret.
 */
public abstract class Boss extends Enemy {

    static final double WARNING_TIME = 1.0;
    static final double COOLDOWN_TIME = 5.0;
    static final double VULNERABLE_TIME = 4.0;

    private final int maxHealth;
    private int currentPhase = 1;
    private Direction direction = Direction.DOWN;
    private AttackPattern attackPattern;
    private AttackPattern lastPattern;
    private BossCycleState cycle;
    private boolean vulnerable = false;
    private int activationId = 0;
    private Object attackSource = new Object();
    private final Set<Player> hitPlayers = new HashSet<>();

    protected Boss(Position start, int maxHealth, Game game) {
        super(start, maxHealth, 0.0, ScoreSource.TWIN_BOSS, game);
        this.maxHealth = maxHealth;
        changeState(new CooldownState(false));
    }

    protected abstract List<AttackPattern> patternsForPhase(int phase);

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }
        cycle.update(this, dt);
    }

    @Override
    public void takeDamage(int amount) {
        if (!vulnerable) {
            return;
        }
        super.takeDamage(amount);
        updatePhase();
    }

    // ---- dipakai oleh kelas state (package-private) ----

    void changeState(BossCycleState next) {
        this.cycle = next;
        next.enter(this);
    }

    void setVulnerable(boolean v) {
        this.vulnerable = v;
    }

    /** @return false bila tidak ada pemain hidup yang bisa dijadikan target. */
    boolean beginWarning() {
        Player target = findNearestPlayer();
        if (target == null) {
            return false;
        }
        vulnerable = false;
        attackPattern = chooseNextPattern();
        direction = directionToward(getPosition(), target.getPosition());
        attackPattern.lockTarget(game.getCurrentMap(), getPosition(), target.getPosition(), currentPhase);
        return true;
    }

    /** @return durasi serangan aktif (detik). */
    double beginAttack() {
        activationId++;
        attackSource = new Object();
        hitPlayers.clear();
        damagePlayersInArea();
        return attackPattern.getActiveDuration();
    }

    /** @return true bila boss rentan pada cooldown berikutnya. */
    boolean finishAttack() {
        boolean vulnerableNext = attackPattern.triggersVulnerability();
        lastPattern = attackPattern;
        attackPattern = null;
        return vulnerableNext;
    }

    void damagePlayersInArea() {
        if (attackPattern == null) {
            return;
        }
        List<Position> area = attackPattern.getTargetTiles();
        for (Player p : game.getPlayers()) {
            if (!p.isAlive() || hitPlayers.contains(p)) {
                continue;
            }
            if (area.contains(p.getPosition()) && p.takeDamage(attackSource)) {
                hitPlayers.add(p);
            }
        }
    }

    // ---- internal ----

    private AttackPattern chooseNextPattern() {
        List<AttackPattern> candidates = new ArrayList<>(patternsForPhase(currentPhase));
        if (candidates.isEmpty()) {
            throw new IllegalStateException("Boss tidak punya pola serangan di fase " + currentPhase);
        }
        if (candidates.size() > 1) {
            candidates.remove(lastPattern);
        }
        return candidates.get(game.getRandom().nextInt(candidates.size()));
    }

    private void updatePhase() {
        if (isActive() && currentPhase == 1 && health <= maxHealth / 2) {
            currentPhase = 2;
        }
    }

    private static Direction directionToward(Position from, Position to) {
        int dr = to.row() - from.row();
        int dc = to.col() - from.col();
        if (Math.abs(dr) >= Math.abs(dc)) {
            return dr >= 0 ? Direction.DOWN : Direction.UP;
        }
        return dc >= 0 ? Direction.RIGHT : Direction.LEFT;
    }

    // ---- getter ----

    public boolean isVulnerable() {
        return vulnerable;
    }

    public int getCurrentPhase() {
        return currentPhase;
    }

    public int getMaxHealth() {
        return maxHealth;
    }

    public Direction getDirection() {
        return direction;
    }

    public BossState getState() {
        return cycle.id();
    }

    public int getActivationId() {
        return activationId;
    }

    public List<Position> getWarningTiles() {
        if (isActive() && cycle.id() == BossState.WARNING && attackPattern != null) {
            return List.copyOf(attackPattern.getTargetTiles());
        }
        return List.of();
    }

    public List<Position> getAttackTiles() {
        if (isActive() && cycle.id() == BossState.ATTACKING && attackPattern != null) {
            return List.copyOf(attackPattern.getTargetTiles());
        }
        return List.of();
    }
}
