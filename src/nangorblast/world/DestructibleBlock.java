package nangorblast.world;

import nangorblast.core.Position;
import nangorblast.player.BombType;

// block bersimbol D, hancur kalau terkena ledakan, setelah itu tilenya bisa dilalui
public class DestructibleBlock extends Block {
    public DestructibleBlock(Position position) {
        super(position);
    }

    @Override
    public boolean onHit(BombType type) {
        if (!isActive()) {
            return false;
        }
        deactivate();
        return true;
    }

    @Override
    public char symbol() {
        return 'D';
    }
}