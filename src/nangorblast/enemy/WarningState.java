package nangorblast.enemy;

/** Peringatan 1 detik; pola, arah, dan target dikunci saat state dimulai. */
class WarningState implements BossCycleState {

    private double elapsed;

    @Override
    public BossState id() {
        return BossState.WARNING;
    }

    @Override
    public void enter(Boss boss) {
        elapsed = 0;
        if (!boss.beginWarning()) {                    // tidak ada pemain hidup
            boss.changeState(new CooldownState(false));
        }
    }

    @Override
    public void update(Boss boss, double dt) {
        elapsed += dt;
        if (elapsed >= Boss.WARNING_TIME) {
            boss.changeState(new AttackingState());
        }
    }
}
