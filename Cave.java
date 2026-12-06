
import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Cave implements Level{
    private final TileManager tileManager;
    private final Random random;
    private final WorldSpawn worldSpawn;

    public Cave(GamePanel gamePanel, LevelManager levelManager, Random random, ItemCatalog itemCatalog, Player player){
        this.tileManager = new TileManager(gamePanel, null);
        this.worldSpawn = new WorldSpawn(tileManager, gamePanel, itemCatalog, player, levelManager);
        this.random = random;
        
        loadMap();
        loadResources();
    }
    public void loadResources(){
        worldSpawn.clearCave();
        System.out.println("clearing cave");
        worldSpawn.generateSpawns(List.of(7,8), List.of(7,8),List.of(0), 10, 30, 1,0);
        System.out.println("spawning cave resources");
    }

    private void loadMap() {
        try (InputStream is = getClass().getResourceAsStream("/assets/Maps/caveMap.txt");) {
            if (is == null) {
                System.out.println("map null");
            }
            BufferedReader br = new BufferedReader(new InputStreamReader(is));
            List<String> lines = new ArrayList<>();
            String line;
            while ((line = br.readLine()) != null) { 
                lines.add(line);
            }
            int mapRow = lines.size();
            int mapCol = lines.get(0).split(" ").length;
            tileManager.setMapSize(mapCol, mapRow);
            for (int i = 0; i < mapRow; i++) {
                String numbers[] = lines.get(i).trim().split(" ");
                for (int j = 0; j < mapCol; j++) {
                    int num = Integer.parseInt(numbers[j]);
                    tileManager.setMapTileNum(j, i, num);
                }
            }
            generateFlora(mapRow, mapCol);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void draw(Graphics2D g2, Camera camera) {
        tileManager.draw(g2, camera);
    }

    private void generateFlora(int mapRow, int mapCol) {
        for (int i = 0; i < mapRow; i++) {
            for (int j = 0; j < mapCol; j++) {
                if ((tileManager.getMapTileNum(j, i) == 50) && !tileManager.IsBlocked(j, i)) {
                    if (random.nextInt(15) == 0) {
                        if (random.nextInt(25) == 0) {
                            tileManager.setDecorationTileNum(j, i, 58); 
                        }
                    }
                }
                if (tileManager.getMapTileNum(j, i) == 56 && !tileManager.IsBlocked(j, i)) {
                    if (random.nextInt(15) == 0) {
                        if (random.nextInt(25) == 0) {
                            tileManager.setDecorationTileNum(j, i, 29);
                        }
                        if (random.nextInt(30) == 0) {
                            tileManager.setDecorationTileNum(j, i, 54);
                        }
                    }
                }
            }
        }
    }

    @Override
    public TileManager getCurrTileManager() {
        return tileManager;
    }

    @Override
    public WorldSpawn getCurrWorldSpawn() {
        return worldSpawn;
    }
}
