
package model.enums;
import model.entity.Player;

// Jenis power-up dan efek masing-masing saat digunakan Player.
public enum PowerUpType {
    BOMB_UP {
        @Override
        public void apply(Player p) {
            p.addBombCapacity();
        }
    },

    FIRE_UP {
        @Override
        public void apply(Player p) {
            p.addBlastRange();
        }
    },

    SPEED_UP {
        @Override
        public void apply(Player p) {
            p.addSpeed();
        }
    },

    REMOTE_DETONATOR {
        @Override
        public void apply(Player p) {
            p.unlockRemote();
        }
    },

    HEART {
        @Override
        public void apply(Player p) {
            p.addLife();
        }
    };
    public abstract void apply(Player p);

    // Mengambil simbol power-up yang digunakan pada file peta.
    public char symbol() {
        return switch (this) {
            case BOMB_UP -> '+';
            case FIRE_UP -> 'f';
            case SPEED_UP -> 's';
            case REMOTE_DETONATOR -> 'r';
            case HEART -> 'h';
        };
    }
}
