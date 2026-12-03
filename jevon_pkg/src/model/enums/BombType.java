package model.enums;

// Jenis bomb yang dapat dipilih Player.
public enum BombType {
    NORMAL, PUMPED, REMOTE;

    public String displayName() {
        return switch (this) {
            case NORMAL -> "Normal Bomb";
            case PUMPED -> "Pumped Bomb";
            case REMOTE -> "Remote Bomb";
        };
    }
}
