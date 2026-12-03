
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

public class WorldSpawn {

    private final ResourceCatalog resourceCatalog;
    private final RandomSpawnCatalog randomSpawnCatalog;
    private final FurnitureCatalog furnitureCatalog;
    private final StructureCatalog structureCatalog;
    private final MobCatalog mobCatalog;
    private final TileManager tm;
    private final Random r = new Random();
    private final ArrayList<PlacedItem> groundItemsSpawn = new ArrayList<>();
    private final ArrayList<PlacedItem> resourceDrop = new ArrayList<>();
    private final HashMap<Point, PlacedResource> groundResourceSpawn = new HashMap<>();
    private final HashMap<Point, PlacedFurniture> placedFurniture = new HashMap<>();
    private final HashMap<Point, PlacedStructure> placedStructure = new HashMap<>();
    private final HashMap<Point, PlacedMob> spawnedMob = new HashMap<>();
    private PlacedFurniture selectedFurniture;
    private final GamePanel gp;
    private final Player player;
    private final FurnaceRecipeCatalog furnaceRecipeCatalog;
    private final LevelManager levelManager;

    public WorldSpawn(TileManager tm, GamePanel gp, ItemCatalog itemCatalog, Player player, LevelManager levelManager) {
        this.tm = tm;
        this.gp = gp;
        this.structureCatalog = new StructureCatalog();
        this.resourceCatalog = new ResourceCatalog(itemCatalog);
        this.randomSpawnCatalog = new RandomSpawnCatalog(itemCatalog);
        this.furnitureCatalog = new FurnitureCatalog(itemCatalog);
        this.furnaceRecipeCatalog = new FurnaceRecipeCatalog(itemCatalog);
        this.mobCatalog = new MobCatalog(itemCatalog);
        this.player = player;
        this.levelManager = levelManager;
    }

    public void tick(double dt) {
        for (Point i : placedFurniture.keySet()) {
            placedFurniture.get(i).tick(dt);
        }
        for (Point i : spawnedMob.keySet()) {
            spawnedMob.get(i).update(player.x, player.y, player);
        }
    }

    public void generateSpawns(List<Integer> resourceTypes, List<Integer> itemTypes, List<Integer> mobType, int resourceAmount, int itemAmount, int mobAmount, int caveAmount) {
        generateCaveSpawn(caveAmount);
        generateItemsSpawns(itemAmount, itemTypes);
        generateResourceSpawns(resourceAmount, resourceTypes);
        generateMobSpawns(mobAmount, mobType);
    }

    public void Interact(int targetCol, int targetRow, Item selectedItem) {
        selectedFurniture = placedFurniture.get(new Point(targetCol * gp.tileSize, targetRow * gp.tileSize));

        if (selectedFurniture == null) {
            return;
        }

        selectedFurniture.Interact(player, selectedItem);
    }

    private boolean isOccupied(int col, int row) {
        for (PlacedItem i : groundItemsSpawn) {
            if (col == i.getBounds().getX() && row == i.getBounds().getY()) {
                return true;
            }
        }
        for (Point j : groundResourceSpawn.keySet()) {
            if (col == j.getX() && row == j.getY()) {
                return true;
            }
        }
        for (Point z : placedFurniture.keySet()) {
            if (col == z.getX() && row == z.getY()) {
                return true;
            }
        }
        for (Point z : placedStructure.keySet()) {
            if (col == z.getX() && row == z.getY()) {
                return true;
            }
        }
        return false;
    }

    private Point findSpawnPosition(ArrayList<TileType> spawnableTiles) { //fixa kolla hela resourcens bredd
        for (int i = 0; i < 500; i++) {
            Point spawn = tm.findFreePosition();
            if (spawn == null) {
                System.out.println("spawn pos null");
                return null;
            }
            Tile selectedTile = tm.getTileNum((int) spawn.getX() / gp.tileSize, (int) spawn.getY() / gp.tileSize);
            if (!isOccupied((int) spawn.getX(), (int) spawn.getY()) && tm.canResourceSpawn(spawnableTiles, selectedTile)) {
                return spawn;
            }
        }
        return null;
    }

    private Point findSpawnPosition(ArrayList<TileType> spawnableTiles, Rectangle collArea) { //fixa kolla hela resourcens bredd
        for (int i = 0; i < 500; i++) {
            Point spawn = tm.findFreePosition();
            if (spawn == null) {
                System.out.println("spawn pos null");
                return null;
            }
            Rectangle spawnArea = new Rectangle((int) spawn.getX() + (int) collArea.getX(), (int) spawn.getY() + (int) collArea.getY(), (int) collArea.getWidth(), (int) collArea.getHeight());
            if (!isOccupied((int) spawn.getX(), (int) spawn.getY()) && tm.canResourceSpawn(spawnableTiles, spawnArea)) {
                return spawn;
            }
        }
        return null;
    }

    public boolean PlaceFurniture(int x, int y, Item selectedItem) {
        PlacedFurniture currentFurniture = null;
        if (!isOccupied(x * gp.tileSize, y * gp.tileSize)) {
            if (selectedItem.getItemType().equals(ItemType.FURNITURE)) {
                switch (selectedItem.getItemName()) {
                    case "Furnace" -> {
                        currentFurniture = new Furnace(furnitureCatalog.getFurniture(0), furnaceRecipeCatalog, x * gp.tileSize, y * gp.tileSize);
                    }
                    case "Chest" -> {
                        currentFurniture = new Chest(furnitureCatalog.getFurniture(1), x * gp.tileSize, y * gp.tileSize);
                    }
                    case "Bridge" -> {
                        currentFurniture = new Bridge(furnitureCatalog.getFurniture(2), x * gp.tileSize, y * gp.tileSize);
                    }
                }
            }
            if (currentFurniture != null && currentFurniture.getFurniture().name.equals("Bridge")) {
                if (!tm.isWaterTile(x, y)) {
                    return false;
                }
                placedFurniture.put(new Point(x * gp.tileSize, y * gp.tileSize), currentFurniture);
                tm.setBridge(x, y);
                return true;
            } else if (currentFurniture != null) {
                placedFurniture.put(new Point(x * gp.tileSize, y * gp.tileSize), currentFurniture);
                tm.setIsBlocked(currentFurniture.getCollArea());
                return true;
            }
        }
        return false;
    }

    private void generateMobSpawns(int amount, List<Integer> mobTypes) {
        for (int i = 0; i < amount; i++) {
            EntityMob mob = mobCatalog.getMob(mobTypes.get(r.nextInt(0, mobTypes.size())));
            Point currPoint = findSpawnPosition(mob.spawnableTiles);
            if (currPoint == null) {
                System.out.println("no pos");
                continue;
            }
            PlacedMob currMob = new PlacedMob(mob, currPoint);
            spawnedMob.put(currPoint, currMob);
        }
    }

    private void generateResourceSpawns(int amount, List<Integer> resourceTypes) {
        for (int i = 0; i < amount; i++) {
            ResourceType resource = resourceCatalog.getResource(resourceTypes.get(r.nextInt(0, resourceTypes.size())));
            Point currPoint = findSpawnPosition(resource.spawnableTiles, resource.collArea);
            if (currPoint == null) {
                System.out.println("no pos for " + resource.name);
                continue;
            }
            PlacedResource groundResource = new PlacedResource(resource, currPoint);
            groundResourceSpawn.put(currPoint, groundResource);
            tm.setIsBlocked(groundResource.getCollArea());
        }
    }

    private void generateItemsSpawns(int amount, List<Integer> itemTypes) {
        for (int i = 0; i < amount; i++) {
            ItemSpawn item = getItemWeightSum(randomSpawnCatalog, itemTypes);
            Item currItem = item.item;
            Point currPoint = findSpawnPosition(item.spawnableTiles);
            PlacedItem itemSpawn = new PlacedItem(currItem, currPoint);
            groundItemsSpawn.add(itemSpawn);
        }
    }

    private ItemSpawn getItemWeightSum(RandomSpawnCatalog randomSpawnCatalog, List<Integer> itemTypes) {
        int weightSum = 0;
        for (int i = 0; i < itemTypes.size(); i++) {
            weightSum += randomSpawnCatalog.getItem(itemTypes.get(i)).spawnWeigth;
        }
        int randomWeight = r.nextInt(weightSum);
        int currSum = 0;
        for (int i = 0; i < itemTypes.size(); i++) {
            currSum += randomSpawnCatalog.getItem(itemTypes.get(i)).spawnWeigth;
            if (randomWeight < currSum) {
                return randomSpawnCatalog.getItem(itemTypes.get(i));
            }
        }
        return null;
    }

    private void generateCaveSpawn(int amount) {
        for (int i = 0; i < amount; i++) {
            StructureType structure = structureCatalog.getStructure(0);
            Point currPoint = findSpawnPosition(structure.spawnableTiles, structure.collArea);
            if (currPoint == null) {
                System.out.println("failed pos for cave");
                currPoint = new Point(50,50);
            }
            System.out.println(currPoint);
            PlacedStructure structureSpawn = new PlacedStructure(structure, currPoint);
            placedStructure.put(currPoint, structureSpawn);
            tm.setIsBlocked(structureSpawn.getCollArea());
        }
    }

    public boolean swordAttack(int targetCol, int targetRow, int dmg) {
        Rectangle hitTile = new Rectangle(targetCol * gp.tileSize, targetRow * gp.tileSize, gp.tileSize, gp.tileSize);
        for (Point i : spawnedMob.keySet()) {
            if (hitTile.intersects(spawnedMob.get(i).getCollArea())) {
                spawnedMob.get(i).takeDamage(dmg);
                gp.playSound(SoundEffect.MOBHURT);
                if (spawnedMob.get(i).getHealth() < 1) {
                    for (Item item : spawnedMob.get(i).getDrop()) {
                        dropItem(item, spawnedMob.get(i).getDropQuantity(), (int) spawnedMob.get(i).getCollArea().getX()/gp.tileSize, (int) spawnedMob.get(i).getCollArea().getY()/gp.tileSize);
                        System.out.println("spawned "+item.getItemName()+" at: "+(int) spawnedMob.get(i).getCollArea().getX()/gp.tileSize+" "+(int) spawnedMob.get(i).getCollArea().getY()/gp.tileSize);
                    }
                    spawnedMob.remove(i);
                }
                return true;
            }
        }
        return false;
    }

    public boolean hitResource(int targetCol, int targetRow, ItemType playerTool, int toolDamage) {
        Rectangle hitTile = new Rectangle(targetCol * gp.tileSize, targetRow * gp.tileSize, gp.tileSize, gp.tileSize);
        for (Point i : groundResourceSpawn.keySet()) {
            if (groundResourceSpawn.get(i).getResource().requiredTool == playerTool && hitTile.intersects(groundResourceSpawn.get(i).getCollArea())) {
                groundResourceSpawn.get(i).setHealth(-toolDamage);
                if (groundResourceSpawn.get(i).getHealth() < 1) {
                    gp.playSound(SoundEffect.RESOURCEBREAK);
                    dropItem(groundResourceSpawn.get(i).getDrop(), groundResourceSpawn.get(i).getDropAmount(), targetCol, targetRow);
                    tm.removeIsBlocked(groundResourceSpawn.get(i).getCollArea());
                    groundResourceSpawn.remove(i);
                    break;
                }
                return true;
            }
        }
        for (Point i : placedFurniture.keySet()) {
            if (placedFurniture.get(i).getFurniture().requiredTool == playerTool && hitTile.intersects(placedFurniture.get(i).getCollArea()) && placedFurniture.get(i).isEmpty()) {
                placedFurniture.get(i).setHealth(-toolDamage);
                if (placedFurniture.get(i).getHealth() < 1) {
                    if (placedFurniture.get(i).getFurniture().name.equals("Bridge")) {
                        tm.removeBridge(targetCol, targetRow);
                        if (!tm.isWaterTile(targetCol, targetRow)) {
                            dropFurniture(placedFurniture.get(i), targetCol, targetRow);
                            break;
                        }
                    }
                    gp.playSound(SoundEffect.RESOURCEBREAK);
                    tm.removeIsBlocked(placedFurniture.get(i).getCollArea());
                    placedFurniture.remove(i);
                    break;
                }
                return true;
            }
        }
        return false;
    }

    private void dropItem(Item item, int amount, int dropCol, int dropRow) {
        for (int i = 0; i < amount; i++) {
            resourceDrop.add(new PlacedItem(item, new Point(dropCol * 32 + r.nextInt(-32, 32), dropRow * 32 + r.nextInt(-32, 32))));
        }
    }

    private void dropFurniture(PlacedFurniture furniture, int dropCol, int dropRow) {
        resourceDrop.add(new PlacedItem(furniture.getFurniture().drop, new Point(dropCol * 32 + r.nextInt(-32, 32), dropRow * 32 + r.nextInt(-32, 32))));
    }

    public boolean handleCollision(Player player, GamePanel gp, int mouseX, int mouseY, boolean isRightClickPressed) {
        for (PlacedItem i : groundItemsSpawn) {
            if (i.getBounds().intersects(player.getCollison()) && isHoverGroundItem(mouseX, mouseY) && isRightClickPressed) {
                gp.playSound(SoundEffect.PICKUP);
                player.getInventory().addCopyOf(i.getItem());
                groundItemsSpawn.remove(i);
                return true;
            }
        }
        for (Point i : placedStructure.keySet()) {
            if (placedStructure.get(i).getEnterArea().intersects(player.getCollison())) {
                levelManager.changeLevel(LevelType.CAVE, player);
                return true;
            }
        }
        for (PlacedItem i : resourceDrop) {
            if (i.getBounds().intersects(player.getCollison())) {
                gp.playSound(SoundEffect.PICKUP);
                player.getInventory().addCopyOf(i.getItem());
                resourceDrop.remove(i);
                return true;
            }
        }
        if (levelManager.getCurrLevel() == LevelType.CAVE && levelManager.getCurrTileManager().getMapTileNum((int) player.getX() / gp.tileSize, (int) player.getY() / gp.tileSize) == 55 || levelManager.getCurrTileManager().getMapTileNum((int) player.getX() / gp.tileSize, (int) player.getY() / gp.tileSize) == 57) {
            levelManager.changeLevel(LevelType.OVERWORLD, player);
            return true;
        }
        return false;
    }
    public void clearCave(){
        spawnedMob.clear();
        groundItemsSpawn.clear();
        groundResourceSpawn.clear();
    }
    public Chest getChest() {
        if (selectedFurniture != null) {
            return selectedFurniture.CurrentChest();
        }
        return null;
    }

    public HashMap<Point, PlacedFurniture> getPlacedFurniture() {
        return placedFurniture;
    }

    public HashMap<Point, PlacedResource> getGroundResources() {
        return groundResourceSpawn;
    }

    public HashMap<Point, PlacedStructure> getPlacedStructures() {
        return placedStructure;
    }

    public HashMap<Point, PlacedMob> getSpawnedMob() {
        return spawnedMob;
    }
    public boolean isHoverGroundItem(int mouseX, int mouseY){
        for (PlacedItem i : groundItemsSpawn) {
            if (i.getCollArea().contains(mouseX, mouseY)) {
                return true;
            }
        }
        return false;
    }

    public void draw(Graphics2D g2, Camera camera) {
        for (PlacedItem i : resourceDrop) {
            g2.drawImage(i.getItem().getHeldIcon(), (int) i.getBounds().getX() - (int) camera.getTx(), (int) i.getBounds().getY() - (int) camera.getTy(), null);
        }
        for (PlacedItem i : groundItemsSpawn) {
            g2.drawImage(i.getItem().getHeldIcon(), (int) i.getBounds().getX() - (int) camera.getTx(), (int) i.getBounds().getY() - (int) camera.getTy(), null);
            // g2.setColor(Color.red);
            // g2.drawRect((int) i.getBounds().getX() - (int) camera.getTx(), (int) i.getBounds().getY() - (int)camera.getTy(), (int) i.getBounds().getWidth(), (int) i.getBounds().getHeight());
            // g2.setColor(Color.blue);
            // g2.drawRect((int) i.getCollArea().getX() - (int) camera.getTx(), (int) i.getCollArea().getY() - (int)camera.getTy(), (int) i.getCollArea().getWidth(), (int) i.getCollArea().getHeight());
        }
    }
}
