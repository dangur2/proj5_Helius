import java.awt.Rectangle;
import java.util.List;
import javax.imageio.ImageIO;

public class MobCatalog {
    EntityMob[] mob;
    private final ItemCatalog itemCatalog;
    public MobCatalog(ItemCatalog itemCatalog){
        this.itemCatalog = itemCatalog;
        mob = new EntityMob[1];
        loadMobs();
    }

    private void loadMobs() {
        try {
            mob[0] = new EntityMob();
            mob[0].collArea = new Rectangle(4,3,46,16);
            mob[0].damage = 7;
            mob[0].health = 50;
            mob[0].height = 21;
            mob[0].speed = 2;
            mob[0].width = 51;
            mob[0].left1 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_left1.png"));
            mob[0].left2 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_left2.png"));
            mob[0].left3 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_left3.png"));
            mob[0].left4 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_left4.png"));
            mob[0].right1 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_right1.png"));
            mob[0].right2 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_right2.png"));
            mob[0].right3 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_right3.png"));
            mob[0].right4 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_right4.png"));
            mob[0].idle1 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_idle1.png"));
            mob[0].idle2 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_idle2.png"));
            mob[0].idle3 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_idle3.png"));
            mob[0].idle4 = ImageIO.read(getClass().getResourceAsStream("/assets/Animation/hog_idle4.png"));
            mob[0].mobDrops = List.of(itemCatalog.getItem(31), itemCatalog.getItem(33)); //unikt svärd/unik iron/ben?
            mob[0].dropQuantity = 1;
            mob[0].spawnableTiles.addAll(List.of(TileType.CAVE));
            mob[0].ySort = 14;
            mob[0].aggroRange = 256;
            mob[0].attackRange = 32;

        } catch (Exception e) {
        }
    }
    public EntityMob getMob(int x){
        return mob[x];
    }
}
