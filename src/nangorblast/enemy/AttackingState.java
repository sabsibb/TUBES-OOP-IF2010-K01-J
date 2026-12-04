package nangorblast.enemy;

/** Serangan aktif selama durasi pola; tiap pemain terkena maksimal sekali per aktivasi. */
class AttackingState implements BossCycleState {

    private double elapsed;
    private double duration;

    @Override
    public BossState id() {
        return BossState.ATTACKING;
    }

    @Override
    public void enter(Boss boss) {
        elapsed = 0;
        duration = boss.beginAttack();
    }

    @Override
    public void update(Boss boss, double dt) {
        elapsed += dt;
        boss.damagePlayersInArea();
        if (elapsed >= duration) {
            boolean vulnerableNext = boss.finishAttack();
            boss.changeState(new CooldownState(vulnerableNext));
        }
    }
}
