import java.util.List;

public class RandomSpawnCatalog{

    private final ItemSpawn[] groundItems;
    private final ItemCatalog itemCatalog;
    
    public RandomSpawnCatalog(ItemCatalog itemCatalog){
        groundItems = new ItemSpawn[9];
        this.itemCatalog = itemCatalog;
        loadGroundItems();
    }

    private void loadGroundItems() {
        try {
            groundItems[0] = new ItemSpawn();
            groundItems[0].item = itemCatalog.getItem(0);
            groundItems[0].spawnWeigth = 10;
            groundItems[0].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[1] = new ItemSpawn();
            groundItems[1].item = itemCatalog.getItem(1);
            groundItems[1].spawnWeigth = 10;
            groundItems[1].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[2] = new ItemSpawn();
            groundItems[2].item = itemCatalog.getItem(2);
            groundItems[2].spawnWeigth = 10;
            groundItems[2].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[3] = new ItemSpawn();
            groundItems[3].item = itemCatalog.getItem(3);
            groundItems[3].spawnWeigth = 10;
            groundItems[3].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[4] = new ItemSpawn();
            groundItems[4].item = itemCatalog.getItem(4);
            groundItems[4].spawnWeigth = 10;
            groundItems[4].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[5] = new ItemSpawn();
            groundItems[5].item = itemCatalog.getItem(5);
            groundItems[5].spawnWeigth = 10;
            groundItems[5].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[6] = new ItemSpawn();
            groundItems[6].item = itemCatalog.getItem(6);
            groundItems[6].spawnWeigth = 45;
            groundItems[6].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT));

            groundItems[7] = new ItemSpawn();
            groundItems[7].item = itemCatalog.getItem(7);
            groundItems[7].spawnWeigth = 45;
            groundItems[7].spawnableTiles.addAll(List.of(TileType.GRASS, TileType.DIRT, TileType.CAVE));

            groundItems[8] = new ItemSpawn();
            groundItems[8].item = itemCatalog.getItem(34);
            groundItems[8].spawnWeigth = 15;
            groundItems[8].spawnableTiles.addAll(List.of(TileType.CAVE));

        } catch (Exception e) {}
    }

    public ItemSpawn getItem(int x){
        return groundItems[x];
    }
    public int getSize(){
        return groundItems.length;
    }
}
