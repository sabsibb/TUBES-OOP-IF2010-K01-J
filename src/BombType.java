package model.enums;

/** Jenis bomb yang dapat dipilih Player. */
public enum BombType {
    NORMAL("Normal Bomb"),
    PUMPED("Pumped Bomb"),
    REMOTE("Remote Bomb");

    private final String displayName;

    BombType(String displayName) {
        this.displayName = displayName;
    }

    public String displayName() {
        return displayName;
    }
}