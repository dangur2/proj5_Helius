
import java.awt.Point;
import java.awt.Rectangle;



public class PlacedStructure{

    private final StructureType structure;
    private final int ySort;
    private final Rectangle collArea;
    private final Rectangle enterArea;
    
    public PlacedStructure(StructureType structure, Point location) {
        this.structure = structure;
        this.collArea = new Rectangle((int) structure.collArea.getX()+(int)location.getX(), (int)structure.collArea.getY()+(int)location.getY(),(int)structure.collArea.getWidth(),(int)structure.collArea.getHeight());
        this.enterArea = new Rectangle((int) structure.enterArea.getX()+(int)location.getX(), (int)structure.enterArea.getY()+(int)location.getY(),(int)structure.enterArea.getWidth(),(int)structure.enterArea.getHeight());
        this.ySort = structure.ySortOffset;
    }
    public int getSpriteX(){
        return (int) (collArea.getX() + collArea.getWidth()/2 - structure.sprite.getWidth() / 2);
    }
    public StructureType getStructure(){
        return structure;
    }

    public int getYSort() {
        return ySort;
    }

    public Rectangle getCollArea() {
        return collArea;
    }

    public Rectangle getEnterArea() {
        return enterArea;
    }
}


