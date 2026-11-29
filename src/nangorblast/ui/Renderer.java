package nangorblast.ui;

import nangorblast.engine.Game;

// penampil game
// nanti: ada versi terminal dan GUI (B01)
public interface Renderer {
    void render(Game game);

    void close();
}