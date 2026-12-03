package nangorblast.enemy;

/** State CHASE: mendekati Player. Kembali ke PATROL kalau Player keluar dari jarak deteksi. */
public class PursueState implements ChaseEnemyState {

    @Override
    public void update(ChaseEnemy e, double dt) {
        if (!e.isPlayerInRange()) {
            e.setState(new PatrolState());
            return;
        }
        e.moveTowardPlayer(dt);
    }
}
