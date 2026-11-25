
import java.awt.Graphics2D;
import java.util.Random;

public class LevelManager {
    private LevelType currLevel;
    private final Cave cave;
    private final OverWorld overWorld;
    private final Random random = new Random();

    public LevelManager(GamePanel gamePanel, MapType mapType, ItemCatalog itemCatalog, Player player){
        this.overWorld = new OverWorld(gamePanel, this, random, itemCatalog, player);
        this.cave = new Cave(gamePanel, this, random, itemCatalog, player);
        currLevel = LevelType.OVERWORLD;
    }
    public void setLevel(LevelType level){
        currLevel = level;
    }

    public LevelType getCurrLevel(){
        return currLevel;
    }
    public WorldSpawn getCurrWorldSpawn(){
        WorldSpawn currWorldSpawn = null;
        switch(currLevel){
            case OVERWORLD -> currWorldSpawn = overWorld.getCurrWorldSpawn();
            case CAVE -> currWorldSpawn = cave.getCurrWorldSpawn();
        }
        return currWorldSpawn;
    }
    public TileManager getCurrTileManager(){
        TileManager currTileManager = null;
        switch(currLevel){
            case OVERWORLD -> currTileManager = overWorld.getCurrTileManager();
            case CAVE -> currTileManager = cave.getCurrTileManager();
        }
        return currTileManager;
    }
    public void draw(Graphics2D g2, Camera camera){
        switch (currLevel) {
            case OVERWORLD -> overWorld.draw(g2, camera);
            case CAVE -> cave.draw(g2, camera);
        }
    }
}
