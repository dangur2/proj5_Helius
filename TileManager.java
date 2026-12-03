
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.util.ArrayList;
import java.util.Random;

public class TileManager {

    private final Tile[] tile;
    private final GamePanel gp;
    private int mapTileNum[][];
    private int decorationTileNum[][];
    private final TileCatalog tc = new TileCatalog();
    private final Random random = new Random(); //kolla fixa isblocked och hasbridge till cols
    private boolean isBlocked[][];
    private boolean hasBridge[][];
    private int mapCol;
    private int mapRow;

    public TileManager(GamePanel gp, MapType mapType) {
        this.gp = gp;
        tile = new Tile[15];
    }

    public int getWorldSizeX() {
        return mapCol;
    }

    public int getWorldSizeY() {
        return mapRow;
    }

    public void setMapSize(int mapCol, int mapRow) {
        this.mapCol = mapCol;
        this.mapRow = mapRow;
        mapTileNum = new int[mapCol][mapRow];
        decorationTileNum = new int[mapCol][mapRow];
        isBlocked = new boolean[mapCol * gp.tileSize][mapRow * gp.tileSize];
        hasBridge = new boolean[mapCol][mapRow];
    }

    public void setMapTileNum(int x, int y, int tileID) {
        mapTileNum[x][y] = tileID;
    }

    public void setDecorationTileNum(int x, int y, int tileID) {
        decorationTileNum[x][y] = tileID;
    }

    public void setIsBlocked(Rectangle collision) {
        for (int i = (int) collision.getY(); i < (int) collision.getY() + (int) collision.getHeight(); i++) {
            for (int j = (int) collision.getX(); j < (int) collision.getX() + (int) collision.getWidth(); j++) {
                isBlocked[j][i] = true;
            }
        }
    }

    public void removeIsBlocked(Rectangle collision) {
        for (int i = (int) collision.getY(); i < (int) collision.getY() + (int) collision.getHeight(); i++) {
            for (int j = (int) collision.getX(); j < (int) collision.getX() + (int) collision.getWidth(); j++) {
                isBlocked[j][i] = false;
            }
        }
    }

    public void setBridge(int x, int y) {
        if (x > 0 && x < gp.worldCol && y > 0 && y < gp.worldRow) {
            hasBridge[x][y] = true;
        }

    }

    public void removeBridge(int x, int y) {
        if (x > 0 && x < gp.worldCol && y > 0 && y < gp.worldRow) {
            hasBridge[x][y] = false;
        }
    }

    public boolean isBridge(int x, int y) {
        if (x < gp.worldCol && x > 0 && y > 0 && y < gp.worldRow) {
            return hasBridge[x][y] == true;
        }
        return false;
    }

    public boolean IsBlocked(int x, int y) {
        return isBlocked[x][y] == true;
    }

    public Tile getTileNum(int x, int y) {
        return tc.getTile(mapTileNum[(int) x][(int) y]);
    }

    public int getMapTileNum(int x, int y) {
        return mapTileNum[x][y];
    }

    public boolean isWaterTile(int x, int y) {
        return tc.isWaterTile(getTileNum(x, y));
    }

    public boolean isSolid(double worldX, double worldY) { //kolla om bron disablear hitbox för t.ex. furniture
        //kollar bounds åt spelaren, sålänge den inte överskrider världstorleken
        if (worldX < 0 || worldY < 0 || worldX >= mapCol * gp.tileSize || worldY >= mapRow * gp.tileSize) {
            return true;
        }
        if (isBridge((int) worldX / gp.tileSize, (int) worldY / gp.tileSize)) {
            return false;
        }
        return tc.getTile(mapTileNum[(int) worldX / gp.tileSize][(int) worldY / gp.tileSize]).collision || IsBlocked((int) worldX, (int) worldY);
    }

    public void setTile(int x, int y, int toTile) {
        if (x < gp.worldCol && x > 0 && y > 0 && y < gp.worldRow) {
            mapTileNum[x][y] = toTile;
            decorationTileNum[x][y] = 0;
        }
    }

    //kollar collision åt spelaren
    public boolean canStandAt(double x, double y, Rectangle Hitbox) {
        double leftX = x + Hitbox.x;
        double rightX = leftX + Hitbox.width - 1;
        double topY = y + Hitbox.y;
        double bottomY = topY + Hitbox.height - 1;

        //true om någon av hörnen inte nuddar en solid tile
        return !(isSolid(leftX, topY) || isSolid(rightX, topY) || isSolid(leftX, bottomY) || isSolid(rightX, bottomY));
    }

    public Point findFreePosition() {
        int worldPadding = 4;
        for (int i = 0; i < 500; i++) {
            int x = random.nextInt(worldPadding, mapCol - worldPadding) * gp.tileSize;
            int y = random.nextInt(worldPadding, mapRow - worldPadding) * gp.tileSize;
            if (!(isSolid(x, y))) {
                return new Point(x, y);
            }
        }
        return null;
    }

    private boolean smoothAgainst(int[] smoothAgainst, int tile) {
        for (int i : smoothAgainst) {
            if (i == tile) {
                return true;
            }
        }
        return false;
    }

    public void smoothMap() {
        int[][] tilesToSwap = new int[mapCol][mapRow];
        int[][] tilesToSmooth = new int[mapCol][mapRow];
        ArrayList<TileSmoothing> smoothingTiles = new ArrayList<>();
        smoothingTiles.add(new TileSmoothing(1, 3, new int[]{3}, 24, 23, 21, 22, 25, 26, 27, 28));
        smoothingTiles.add(new TileSmoothing(0, 3, new int[]{3}, 33, 34, 35, 36, 38, 37, 39, 40));
        smoothingTiles.add(new TileSmoothing(4, 0, new int[]{0}, 41, 42, 43, 44, 45, 46, 47, 48));
        for (int i = 0; i < gp.worldRow; i++) {
            for (int j = 0; j < gp.worldCol; j++) {
                int currTile = mapTileNum[j][i];
                for (TileSmoothing t : smoothingTiles) {
                    if (currTile != t.getBaseTile()) {
                        continue;
                    }
                    if (j > 0 && j < (gp.worldCol - 1) && i > 0 && i < (gp.worldRow - 1)) {
                        int[] borders = {
                            mapTileNum[j - 1][i - 1], //nw : 0
                            mapTileNum[j + 1][i - 1], //ne : 1
                            mapTileNum[j - 1][i + 1], //sw : 2
                            mapTileNum[j + 1][i + 1], //se : 3
                            mapTileNum[j + 1][i], //e : 4
                            mapTileNum[j - 1][i], //w : 5
                            mapTileNum[j][i + 1], //s : 6
                            mapTileNum[j][i - 1], //n : 7
                        };
                        if (smoothAgainst(t.getSmoothAgainst(), borders[7]) && smoothAgainst(t.getSmoothAgainst(), borders[6]) && smoothAgainst(t.getSmoothAgainst(), borders[5]) && smoothAgainst(t.getSmoothAgainst(), borders[4])) { //north, south, west
                            tilesToSmooth[j][i] = t.getToTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[7]) && smoothAgainst(t.getSmoothAgainst(), borders[6]) && smoothAgainst(t.getSmoothAgainst(), borders[5])) { //north, south, west
                            tilesToSmooth[j][i] = t.getToTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[7]) && smoothAgainst(t.getSmoothAgainst(), borders[6]) && smoothAgainst(t.getSmoothAgainst(), borders[4])) {
                            tilesToSmooth[j][i] = t.getToTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[5]) && smoothAgainst(t.getSmoothAgainst(), borders[6]) && smoothAgainst(t.getSmoothAgainst(), borders[4])) {
                            tilesToSmooth[j][i] = t.getToTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[5]) && smoothAgainst(t.getSmoothAgainst(), borders[7]) && smoothAgainst(t.getSmoothAgainst(), borders[4])) {
                            tilesToSmooth[j][i] = t.getToTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[7]) && smoothAgainst(t.getSmoothAgainst(), borders[6])) { //north south
                            tilesToSmooth[j][i] = t.getToTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[4]) && smoothAgainst(t.getSmoothAgainst(), borders[5])) { //east west
                            tilesToSmooth[j][i] = t.getToTile();
                        }
                    }
                }
            }
        }
        for (int z = 0; z < gp.worldRow; z++) {
            for (int y = 0; y < gp.worldCol; y++) {
                if (tilesToSmooth[y][z] != 0) {
                    setTile(y, z, tilesToSmooth[y][z]);
                }
            }
        }
        for (int k = 0; k < gp.worldRow; k++) {
            for (int l = 0; l < gp.worldCol; l++) {
                int currTile = mapTileNum[l][k];
                for (TileSmoothing t : smoothingTiles) {
                    if (currTile != t.getBaseTile()) {
                        continue;
                    }
                    if (l > 0 && l < (gp.worldCol - 1) && k > 0 && k < (gp.worldRow - 1)) {
                        int[] borders = {
                            mapTileNum[l - 1][k - 1], //nw : 0
                            mapTileNum[l + 1][k - 1], //ne : 1
                            mapTileNum[l - 1][k + 1], //sw : 2
                            mapTileNum[l + 1][k + 1], //se : 3
                            mapTileNum[l + 1][k], //e : 4
                            mapTileNum[l - 1][k], //w : 5
                            mapTileNum[l][k + 1], //s : 6
                            mapTileNum[l][k - 1], //n : 7
                        };
                        if (smoothAgainst(t.getSmoothAgainst(), borders[5]) && smoothAgainst(t.getSmoothAgainst(), borders[7])) { //west north
                            tilesToSwap[l][k] = t.getNwTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[4]) && smoothAgainst(t.getSmoothAgainst(), borders[7])) { //east north
                            tilesToSwap[l][k] = t.getNeTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[4]) && smoothAgainst(t.getSmoothAgainst(), borders[6])) { // east south
                            tilesToSwap[l][k] = t.getSeTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[5]) && smoothAgainst(t.getSmoothAgainst(), borders[6])) { //west south
                            tilesToSwap[l][k] = t.getSwTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[5])) { //w
                            tilesToSwap[l][k] = t.getwTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[4])) { //e
                            tilesToSwap[l][k] = t.geteTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[7])) { //n
                            tilesToSwap[l][k] = t.getnTile();
                        } else if (smoothAgainst(t.getSmoothAgainst(), borders[6])) { //s
                            tilesToSwap[l][k] = t.getsTile();
                        }
                    }
                }
            }
        }
        for (int z = 0; z < gp.worldRow; z++) {
            for (int y = 0; y < gp.worldCol; y++) {
                if (tilesToSwap[y][z] != 0) {
                    setTile(y, z, tilesToSwap[y][z]);
                }
            }
        }
    }

    public void draw(Graphics2D g2, Camera camera) {

        int startCol = Math.max(0, (int) camera.getTx() / gp.tileSize);
        int endCol = Math.min(mapCol, ((int) camera.getTx() + gp.screenSizeX) / gp.tileSize + 1);
        int startRow = Math.max(0, (int) camera.getTy() / gp.tileSize);
        int endRow = Math.min(mapRow, ((int) camera.getTy() + gp.screenSizeY) / gp.tileSize + 1);

        for (int i = startRow; i < endRow; i++) {
            for (int j = startCol; j < endCol; j++) {
                //normala tiles
                g2.drawImage(tc.getTile(mapTileNum[j][i]).image, (j * (gp.tileSize) - (int) camera.getTx()), (i * (gp.tileSize) - (int) camera.getTy()), gp.tileSize, gp.tileSize, null);
                //dekoration över, som blommor
                if (decorationTileNum[j][i] != 0) {
                    g2.drawImage(tc.getTile(decorationTileNum[j][i]).image, (j * (gp.tileSize) - (int) camera.getTx()), (i * (gp.tileSize) - (int) camera.getTy()), gp.tileSize, gp.tileSize, null);
                }
            }
        }
    }

    public boolean canResourceSpawn(ArrayList<TileType> spawnableTiles, Tile selectedTile) {
        for (TileType i : spawnableTiles) {
            if (selectedTile.tileType == i) {
                return true;
            }
        }
        return false;
    }

    public boolean canResourceSpawn(ArrayList<TileType> spawnableTiles, Rectangle spawnArea) {
        int startCol = (int) spawnArea.getX() / gp.tileSize;
        int startRow = (int) spawnArea.getY() / gp.tileSize;
        int endCol = (int) (spawnArea.getX() + spawnArea.getWidth() -1)/gp.tileSize;
        int endRow = (int) (spawnArea.getY() + spawnArea.getHeight() -1)/gp.tileSize;
        for (int j = startRow; j <= endRow; j++) {
            for (int z = startCol; z <= endCol; z++) {
                Tile selectedTile = getTileNum(z, j);
                if (!canResourceSpawn(spawnableTiles, selectedTile)) {
                    System.out.println("spawnable tiles "+spawnableTiles);
                    System.out.println("nekade tiles: "+selectedTile.name);
                    return false;
                }
            }
        }
        return true;
    }
}
