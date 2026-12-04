package nangorblast.enemy;

/** Jeda 5 detik. Bila vulnerableWindow true, boss rentan pada 4 detik pertama. */
class CooldownState implements BossCycleState {

    private final boolean vulnerableWindow;
    private double elapsed;

    CooldownState(boolean vulnerableWindow) {
        this.vulnerableWindow = vulnerableWindow;
    }

    @Override
    public BossState id() {
        return BossState.COOLDOWN;
    }

    @Override
    public void enter(Boss boss) {
        elapsed = 0;
        boss.setVulnerable(vulnerableWindow);
    }

    @Override
    public void update(Boss boss, double dt) {
        elapsed += dt;
        if (vulnerableWindow && elapsed >= Boss.VULNERABLE_TIME) {
            boss.setVulnerable(false);
        }
        if (elapsed >= Boss.COOLDOWN_TIME) {
            boss.changeState(new WarningState());
        }
    }
}
