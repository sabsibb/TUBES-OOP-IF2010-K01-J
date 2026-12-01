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


public abstract class Boss extends Enemy {

    private static final double WARNING_TIME = 1.0;
    private static final double COOLDOWN_TIME = 5.0;
    private static final double VULNERABLE_TIME = 4.0;

    private final int maxHealth;
    private int currentPhase = 1;
    private Direction direction = Direction.DOWN;
    private AttackPattern attackPattern;            
    private AttackPattern lastPattern;              
    private BossState state = BossState.COOLDOWN;
    private double stateTimer = COOLDOWN_TIME;      
    private boolean vulnerable = false;
    private int activationId = 0;                   
    private Object attackSource = new Object();     
    private final Set<Player> hitPlayers = new HashSet<>();

    protected Boss(Position start, int maxHealth, Game game) {
        super(start, maxHealth, 0.0, ScoreSource.TWIN_BOSS, game);   
        this.maxHealth = maxHealth;
    }

    protected abstract List<AttackPattern> patternsForPhase(int phase);

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }
        switch (state) {
            case COOLDOWN -> updateCooldown(dt);
            case WARNING -> updateWarning(dt);
            case ATTACKING -> updateAttacking(dt);
        }
    }

    @Override
    public void takeDamage(int amount) {
        if (!vulnerable) {
            return;
        }
        super.takeDamage(amount);
        updatePhase();
    }

    private void updateCooldown(double dt) {
        stateTimer -= dt;
        if (vulnerable && COOLDOWN_TIME - stateTimer >= VULNERABLE_TIME) {
            vulnerable = false;
        }
        if (stateTimer <= 0) {
            startWarning();
        }
    }

    private void updateWarning(double dt) {
        stateTimer -= dt;
        if (stateTimer <= 0) {
            startAttack();
        }
    }

    private void updateAttacking(double dt) {
        stateTimer -= dt;
        damagePlayersInArea();
        if (stateTimer <= 0) {
            startCooldown();
        }
    }

    private void startWarning() {
        Player target = findNearestPlayer();
        if (target == null) {
            return;   
        }
        vulnerable = false;
        attackPattern = chooseNextPattern();
        direction = directionToward(getPosition(), target.getPosition());
        attackPattern.lockTarget(game.getCurrentMap(), getPosition(), target.getPosition(), currentPhase);
        state = BossState.WARNING;
        stateTimer = WARNING_TIME;
    }

    private void startAttack() {
        state = BossState.ATTACKING;
        stateTimer = attackPattern.getActiveDuration();
        activationId++;
        attackSource = new Object();
        hitPlayers.clear();
        damagePlayersInArea();
    }

    private void startCooldown() {
        state = BossState.COOLDOWN;
        stateTimer = COOLDOWN_TIME;
        vulnerable = attackPattern.triggersVulnerability();
        lastPattern = attackPattern;
        attackPattern = null;
    }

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

    private void damagePlayersInArea() {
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
        return state;
    }

    public int getActivationId() {
        return activationId;
    }

    public List<Position> getWarningTiles() {
        if (isActive() && state == BossState.WARNING && attackPattern != null) {
            return List.copyOf(attackPattern.getTargetTiles());
        }
        return List.of();
    }

    public List<Position> getAttackTiles() {
        if (isActive() && state == BossState.ATTACKING && attackPattern != null) {
            return List.copyOf(attackPattern.getTargetTiles());
        }
        return List.of();
    }
}
