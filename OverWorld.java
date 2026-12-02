
import java.awt.Graphics2D;
import java.util.List;
import java.util.Random;

public class OverWorld implements Level{
    private final GamePanel gamePanel;
    private final LevelManager levelManager;
    private final TileManager tileManager;
    private final Random random;
    private final WorldSpawn worldSpawn;

    public OverWorld(GamePanel gamePanel, LevelManager levelManager, Random random, ItemCatalog itemCatalog, Player player){
        this.gamePanel = gamePanel;
        this.levelManager = levelManager;
        this.random = random;
        this.tileManager = new TileManager(gamePanel, MapType.GENERATED);
        this.worldSpawn = new WorldSpawn(tileManager, gamePanel, itemCatalog, player, levelManager);

        tileManager.setMapSize(gamePanel.worldCol, gamePanel.worldRow);
        generativeMap();
        tileManager.smoothMap();
        worldSpawn.generateSpawns(List.of(0,1,2,3,4,5,6), List.of(0,1,2,3,4,5,6,7), List.of(), 40, 100, 0,1);
        generateFlora();
    }

    private void generativeMap() {
        int spacing = 10;
        int gridCols = (gamePanel.worldCol / spacing) + 2; //dela upp världen i en mindre rutnät: var tioende tile har en random siffra, som "flaggor"
        int gridRows = (gamePanel.worldRow / spacing) + 2;
        double grid[][] = new double[gridCols][gridRows];

        for (int a = 0; a < gridRows; a++) {
            for (int b = 0; b < gridCols; b++) {
                grid[b][a] = random.nextDouble(); //sätter en random 0-1 siffra på varje "flagga" i världen
            }
        }
        for (int i = 0; i < gamePanel.worldRow; i++) {
            for (int j = 0; j < gamePanel.worldCol; j++) {
                int a = j / spacing; //vilken ruta den aktuella tilen tillhör i det mindre 9x9
                int b = i / spacing;

                //detta räknar ut tilens nuvarande position till flaggan, från 0 till 1. 0 = vänster flagga, 0.9 = höger flagga
                double tx = (j % spacing) / (double) spacing;  //2 % 10 = 2 / 10 = 0.2, alltså värdet på tilen i korrelation mellan vänster och höger flagga. 
                double ty = (i % spacing) / (double) spacing;  // samma som ovan för Y

                //linear interpolation
                double top = lerp(grid[a][b], grid[a + 1][b], tx); //rutans övre kant, som blandar värde mellan vänster och höger flagga
                double bottom = lerp(grid[a][b + 1], grid[a + 1][b + 1], tx); //rutans undre kant, gör samma sak
                double value = lerp(top, bottom, ty); //blandar övre och undre kanten för att mjukt värde

                if (value < 0.32) {
                    tileManager.setMapTileNum(j, i, 1); //vatten
                } else if (value < 0.40) {
                    tileManager.setMapTileNum(j, i, 3);//sand
                } else if (value < 0.85) {
                    tileManager.setMapTileNum(j, i, 0);//gräs
                } else {
                    tileManager.setMapTileNum(j, i, 4);//jord
                }
            }
        }
    }
    private double lerp(double a, double b, double t) {
        return a + (b - a) * t; //Linjär interpolation för att räkna ut ett värde mellan punkt A och punkt B.
        //T finns för att bestämma hur långt vi kommit mellan A och B. T:0 = A, T:0.5 = halvvägs till B, T:1 = B
    }
    private void generateFlora() {
        for (int i = 0; i < gamePanel.worldRow; i++) {
            for (int j = 0; j < gamePanel.worldCol; j++) {
                if ((tileManager.getMapTileNum(j, i) == 0 || tileManager.getMapTileNum(j, i) == 16 || tileManager.getMapTileNum(j, i) == 17 || tileManager.getMapTileNum(j, i) == 18) && !tileManager.IsBlocked(j, i)) {
                    if (random.nextInt(15) == 0) {
                        if (random.nextInt(25) == 0) {
                            tileManager.setDecorationTileNum(j, i, 10); //poppy
                        }
                        if (random.nextInt(5) == 0) {
                            tileManager.setDecorationTileNum(j, i, 13); //grass1
                        }
                        if (random.nextInt(10) == 0) {
                            tileManager.setDecorationTileNum(j, i, 14); //grass2
                        }
                        if (random.nextInt(8) == 0) {
                            tileManager.setDecorationTileNum(j, i, 15); //grass3
                        }
                        if (random.nextInt(12) == 0) {
                            tileManager.setDecorationTileNum(j, i, 19); //grass3
                        }
                        if (random.nextInt(15) == 0) {
                            tileManager.setDecorationTileNum(j, i, 20); //grass3
                        }
                        if (random.nextInt(50) == 0) {
                            tileManager.setDecorationTileNum(j, i, 11); //poppypatch
                        }
                        if (random.nextInt(20) == 0) {
                            tileManager.setDecorationTileNum(j, i, 7); //rose
                        }
                        if (random.nextInt(50) == 0) {
                            tileManager.setDecorationTileNum(j, i, 8);//rosepatch
                        }
                        if (random.nextInt(40) == 0) {
                            tileManager.setDecorationTileNum(j, i, 9); //leaves
                        }
                        if (random.nextInt(50) == 0) {
                            tileManager.setDecorationTileNum(j, i, 12); //leaves
                        }
                    }
                }
                if (tileManager.getMapTileNum(j, i) == 1) {
                    if (random.nextInt(15) == 0) {
                        if (random.nextInt(5) == 0) {
                            tileManager.setDecorationTileNum(j, i, 29);
                        }
                        if (random.nextInt(40) == 0) {
                            tileManager.setDecorationTileNum(j, i, 52);
                        }
                        if (random.nextInt(35) == 0) {
                            tileManager.setDecorationTileNum(j, i, 53);
                        }
                        if (random.nextInt(45) == 0) {
                            tileManager.setDecorationTileNum(j, i, 54);
                        }
                    }
                }
                if (tileManager.getMapTileNum(j, i) == 3 && !tileManager.IsBlocked(j, i)) {
                    if (random.nextInt(15) == 0) {
                        if (random.nextInt(15) == 0) {
                            tileManager.setDecorationTileNum(j, i, 30);
                        }
                        if (random.nextInt(16) == 0) {
                            tileManager.setDecorationTileNum(j, i, 31);
                        }
                        if (random.nextInt(17) == 0) {
                            tileManager.setDecorationTileNum(j, i, 32);
                        }
                    }
                }
            }
        }
    }

    @Override
    public void draw(Graphics2D g2, Camera camera) {
        tileManager.draw(g2, camera);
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
