
import java.awt.Graphics2D;
import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class Cave implements Level{
    private final GamePanel gamePanel;
    private final TileManager tileManager;
    private final Random random;
    private final WorldSpawn worldSpawn;
    private final LevelManager levelManager;

    public Cave(GamePanel gamePanel, LevelManager levelManager, Random random, ItemCatalog itemCatalog, Player player){
        this.gamePanel = gamePanel;
        this.tileManager = new TileManager(gamePanel, null);
        this.worldSpawn = new WorldSpawn(tileManager, gamePanel, itemCatalog, player, levelManager);
        this.random = random;
        this.levelManager = levelManager;
        
        loadMap();
    }

    private void loadMap() {
        try (InputStream is = getClass().getResourceAsStream("/Assets/Maps/caveMap.txt");) {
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
                            // tileManager.setDecorationTileNum(j, i, 10); //poppy
                        }
                    }
                }

                if (tileManager.getMapTileNum(j, i) == 4 && !tileManager.IsBlocked(j, i)) {
                    if (random.nextInt(15) == 0) {
                        if (random.nextInt(15) == 0) {
                            // tileManager.setDecorationTileNum(j, i, 30);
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
