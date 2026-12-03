package nangorblast.enemy;

import nangorblast.core.Position;
import nangorblast.engine.Game;
import nangorblast.player.ScoreSource;

public class PatrolEnemy extends Enemy {

    private static final double PATROL_SPEED = 1.5;   

    private final PatrolRoute route;

    public PatrolEnemy(Position start, PatrolRoute route, Game game) {
        super(start, 1, PATROL_SPEED, ScoreSource.NORMAL_ENEMY, game);
        this.route = route;
    }

    @Override
    public void update(double dt) {
        if (!isActive()) {
            return;
        }
        if (readyToMove(dt)) {
            PathFinder.nextStep(getPosition(), route.currentTarget(getPosition()), this::canMoveTo)
                    .ifPresent(this::tryMoveTo);
        }
        checkContact();
    }
}
