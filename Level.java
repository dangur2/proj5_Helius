
import java.awt.Graphics2D;

public interface Level {
    void draw(Graphics2D g2, Camera camera);
    TileManager getCurrTileManager();
    WorldSpawn getCurrWorldSpawn();
}
