package nangorblast.enemy;

public class PatrolState implements ChaseEnemyState {

    @Override
    public void update(ChaseEnemy e, double dt) {
        if (e.isPlayerInRange()) {
            e.setState(new PursueState());
            return;
        }
        e.moveAlongRoute(dt);
    }
}
