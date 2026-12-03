
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.List;

public class EntityMob {
    public double x,y;
    public Rectangle collArea;
    public int speed;
    public int damage, aggroRange, attackRange;
    public enum direction {IDLE,LEFT,RIGHT}
    public enum AI {IDLE,CHASE,ATTACK}
    public direction moveDir;
    public AI mobState;
    public int health;
    public int width, height;
    public boolean moving;
    public BufferedImage idle1,idle2,idle3,idle4,left1,left2,left3,left4,right1,right2,right3,right4;
    public List<Item> mobDrops = new ArrayList<>();
    public int dropQuantity;
    public ArrayList<TileType> spawnableTiles = new ArrayList<>();
    public int ySort;
}
