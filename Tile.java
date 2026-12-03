
import java.awt.image.BufferedImage;

public class Tile {
    public BufferedImage image;
    public String name;
    public boolean collision = false;
    public int tileSize = 32;
    public ItemType requiredTool;
    public int health;
    public int setTile;
    public TileType tileType;
}
