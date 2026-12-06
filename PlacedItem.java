
import java.awt.Rectangle;
import java.awt.geom.Point2D;

public class PlacedItem {

    private final Item item;
    private final Rectangle bounds;
    private final Rectangle collArea;

    public PlacedItem(Item item, Point2D location){
        this.item = item;
        this.bounds = new Rectangle((int) location.getX(), (int) location.getY(), 32,32);
        this.collArea = new Rectangle((int) location.getX()+4, (int) location.getY()+4, 24,24);
    }

    public Item getItem() {
        return item;
    }

    public Rectangle getBounds() {
        return bounds;
    }
    public Rectangle getCollArea(){
        return collArea;
    }
}
