
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class StructureType {
    public BufferedImage sprite;
    public String name;
    public Rectangle collArea;
    public Rectangle enterArea;
    public int ySortOffset;
    public ArrayList<TileType> spawnableTiles = new ArrayList<>();
}
