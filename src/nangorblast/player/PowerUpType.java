package nangorblast.player;

// efek tiap power-up ditaruh di enum-nya langsung
public enum PowerUpType {
    BOMB_UP('+') {
        @Override
        void applyTo(Player p) {
            p.increaseBombCapacity();
        }
    },
    FIRE_UP('f') {
        @Override
        void applyTo(Player p) {
            p.increaseBlastRange();
        }
    },
    SPEED_UP('s') {
        @Override
        void applyTo(Player p) {
            p.increaseSpeed();
        }
    },
    REMOTE_DETONATOR('r') {
        @Override
        void applyTo(Player p) {
            p.unlockRemote();
        }
    },
    HEART('h') {
        @Override
        void applyTo(Player p) {
            p.addLife();
        }
    };

    private final char symbol;

    PowerUpType(char symbol) {
        this.symbol = symbol;
    }

    public char symbol() {
        return symbol;
    }

    abstract void applyTo(Player p);

    // kalau map maker naruh power-up di map
    public static PowerUpType fromSymbol(char c) {
        for (PowerUpType t : values()) {
            if (t.symbol == c) {
                return t;
            }
        }
        throw new IllegalArgumentException("simbol power-up tidak dikenal: " + c);
    }
}
