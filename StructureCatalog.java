import java.awt.Rectangle;
import java.util.List;
import javax.imageio.ImageIO;

public class StructureCatalog {
    private final StructureType[] structure;
    public StructureCatalog(){
        structure = new StructureType[1];
        loadStructure();
    }

    private void loadStructure() {
        try {
            structure[0] = new StructureType();
            structure[0].sprite = ImageIO.read(getClass().getResourceAsStream("/assets/Structure/cave.png"));
            structure[0].name = "Cave";
            structure[0].collArea = new Rectangle(4,45,108,41);
            structure[0].enterArea = new Rectangle(45,86,33,12);
            structure[0].ySortOffset = 72;
            structure[0].spawnableTiles.addAll(List.of(0,4,33,34,35,36,37,38,39,40,41,42,43,44,45,46,47,48));

        } catch (Exception e) {
        }
    }
    public StructureType getStructure(int x){
        return structure[x];
    }
}
