package nangorblast.enemy;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.player.Player;
import nangorblast.player.ScoreSource;


public class ChaseEnemy extends Enemy {

    public static final int DETECTION_RANGE = 3;      
    private static final double CHASE_SPEED = 2.0;    

    private final PatrolRoute route;
    private ChaseEnemyState state = new PatrolState();

    public ChaseEnemy(Position start, PatrolRoute route, Game game) {
        super(start, 1, CHASE_SPEED, ScoreSource.NORMAL_ENEMY, game);
        this.route = route;
    }

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }
        state.update(this, dt);
        checkContact();
    }

    public void setState(ChaseEnemyState s) {
        this.state = s;
    }

    public ChaseEnemyState getState() {
        return state;
    }

    public boolean isPlayerInRange() {
        Player nearest = findNearestPlayer();
        return nearest != null && distance(getPosition(), nearest.getPosition()) <= DETECTION_RANGE;
    }

    public void moveAlongRoute(double dt) {
        if (!readyToMove(dt)) {
            return;
        }
        PathFinder.nextStep(getPosition(), route.currentTarget(getPosition()), this::canMoveTo)
                .ifPresent(this::tryMoveTo);
    }

    public void moveTowardPlayer(double dt) {
        if (!readyToMove(dt)) {
            return;
        }
        Player target = findNearestPlayer();
        if (target == null) {
            return;
        }
        PathFinder.nextStep(getPosition(), target.getPosition(), this::canMoveTo)
                .ifPresent(this::tryMoveTo);
    }
}
