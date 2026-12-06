
import java.awt.Dimension;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.util.ArrayList;
import java.util.Comparator;
import javax.swing.JPanel;

public class GamePanel extends JPanel implements ClickListener {

    public final int tileSize = 32;
    public final int screenCol = 800 / tileSize;
    public final int screenRow = 480 / tileSize;
    public final int screenSizeX = screenCol * tileSize;
    public final int screenSizeY = screenRow * tileSize;
    public final int worldCol = 150;
    public final int worldRow = 150;
    public final int worldSizeX = worldCol * tileSize;
    public final int worldSizeY = worldRow * tileSize;

    private final KeyHandler kh;
    private final Player player;
    private final Camera camera;
    private final HudView hudView;
    private WorldSpawn currWorldSpawn;
    private final PlayerHealthView playerHealthView;
    private final GameEngine gameEngine;
    private final PauseMenuView pauseMenu;
    private final MouseHandler mouseHandler;
    private final InventoryViewManager inventoryViewManager;
    private final ItemCatalog itemCatalog;
    private final LevelManager levelManager;
    private volatile ArrayList<RenderObjects> ySort = new ArrayList<>();
    private TileManager currTileManager;
    private final LoseMenuView loseMenuView;
    private int scrollNum = 0;

    public GamePanel(MapType mapType, MouseHandler mh, GameEngine ge) {
        this.gameEngine = ge;
        this.mouseHandler = mh;

        this.itemCatalog = new ItemCatalog();
        this.player = new Player(this,ge);
        this.camera = new Camera(worldSizeX, worldSizeY, screenSizeX, screenSizeY);
        this.playerHealthView = new PlayerHealthView();
        this.hudView = new HudView(player, this);
        this.pauseMenu = new PauseMenuView(ge);
        this.inventoryViewManager = new InventoryViewManager(player.getInventory(), itemCatalog);
        this.kh = new KeyHandler(ge, hudView, inventoryViewManager);
        this.levelManager = new LevelManager(this, mapType, itemCatalog, player, camera);
        this.loseMenuView = new LoseMenuView(ge);
        
        this.addKeyListener(kh);
        this.addMouseListener(mh);
        this.addMouseMotionListener(mh);
        this.addMouseWheelListener(mh);

        setPreferredSize(new Dimension(screenSizeX, screenSizeY));
    }

    public void setRenderObjects(){
        ArrayList<RenderObjects> newySort = new ArrayList<>();
        for (Point i : currWorldSpawn.getGroundResources().keySet()) {
            newySort.add(new RenderObjects((int) currWorldSpawn.getGroundResources().get(i).getySort()+(int)i.getY(), i, currWorldSpawn.getGroundResources().get(i)));
        }
        for (Point i : currWorldSpawn.getPlacedFurniture().keySet()) {
            newySort.add(new RenderObjects((int) i.getY()+(int)currWorldSpawn.getPlacedFurniture().get(i).getYsort(), i, currWorldSpawn.getPlacedFurniture().get(i)));
        }
        for (Point i : currWorldSpawn.getPlacedStructures().keySet()) {
            newySort.add(new RenderObjects((int) i.getY()+(int)currWorldSpawn.getPlacedStructures().get(i).getYSort(), i, currWorldSpawn.getPlacedStructures().get(i)));
        }
        for (Point i : currWorldSpawn.getSpawnedMob().keySet()) {
            newySort.add(new RenderObjects((int) i.getY()+(int)currWorldSpawn.getSpawnedMob().get(i).getYSort(), i, currWorldSpawn.getSpawnedMob().get(i)));
        }
        newySort.add(new RenderObjects((int) player.getY()+player.getPlayerY(), null, player));
        newySort.sort(Comparator.comparingInt(r -> r.getY()));
        ySort = newySort;
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        levelManager.draw(g2, camera);
        if (currWorldSpawn != null) {
            currWorldSpawn.draw(g2, camera);
        }
        ySort.forEach(i -> {
            if (i.getObject() instanceof Player) {
                player.draw(g2, camera);
            } else if (i.getObject() instanceof PlacedFurniture currFur){
                currFur.draw(g2, camera, (int) i.getLocation().getX(), (int) i.getLocation().getY());
            } else if (i.getObject() instanceof PlacedResource resource){
                g2.drawImage(resource.getResource().image, (int) resource.getSpriteX() - (int)camera.getTx(), (int) i.getLocation().getY() - (int) camera.getTy(), null);
            } else if (i.getObject() instanceof PlacedStructure structure){
                g2.drawImage(structure.getStructure().sprite, (int) structure.getSpriteX() - (int)camera.getTx(), (int) i.getLocation().getY() - (int) camera.getTy(), null);
            } else if (i.getObject() instanceof PlacedMob mob){
                mob.draw(g2, camera);
            }
        });
        if (!inventoryViewManager.currentlyDrawing()) {
            hudView.draw(g2, levelManager.getCurrWorldSpawn().isHoverGroundItem(mouseHandler.getMx()+(int)camera.getTx(), mouseHandler.getMy()+(int)camera.getTy()));
            playerHealthView.draw(g2, player.getHealth(), player.getStamina());
        }
        if (inventoryViewManager.currentlyDrawing()) {
            inventoryViewManager.draw(g2);
        }
        if (gameEngine.getState() == GameState.PAUSE) {
            pauseMenu.draw(g2);
        }
        if (gameEngine.getState() == GameState.LOSE) {
            loseMenuView.draw(g2);
        }
    }

    public void tick(double dt) {
        currTileManager = levelManager.getCurrTileManager();
        currWorldSpawn = levelManager.getCurrWorldSpawn();
        setRenderObjects();
        if (player.getX() == 0 && player.getY() == 0) {
            player.setStartingValues(currTileManager);
        }
        if (!inventoryViewManager.currentlyDrawing()) {
            player.move(dt, kh.getDx(), kh.getDy(), worldSizeX, worldSizeY, currTileManager);
            player.updateTarget(mouseHandler.getMx(), mouseHandler.getMy(), camera.getTx(), camera.getTy(), hudView.getSelectedItem());
            player.updateAttack();
            camera.follow(player);
            currWorldSpawn.handleCollision(player, this, mouseHandler.getMx()+(int)camera.getTx(), mouseHandler.getMy()+(int)camera.getTy(), mouseHandler.isRightClickPressed());
            currWorldSpawn.tick(dt);
        }
        repaint();
    }

    public void isPaused() {
        repaint();
    }
    public void isDead(){
        repaint();
    }

    @Override
    public void OnLeftClick(int x, int y) {
        switch (gameEngine.getState()) {
            case GameState.PLAYING -> {
                if (inventoryViewManager.currentlyDrawing()) {
                    inventoryViewManager.LeftClick();
                } else {
                    hudView.LeftClick(x, y);
                    player.LeftClick(x, y, hudView.getSelectedSlot(), hudView.getSlots(), currWorldSpawn, currTileManager);
                }
            }
            case GameState.PAUSE -> {
                pauseMenu.LeftClick(x, y);
            }
            case GameState.LOSE -> {
                loseMenuView.LeftClick(x, y);
            }
            case GameState.MENU -> {
            }
        }
    }

    @Override
    public void OnRightClick(int x, int y) {
        switch (gameEngine.getState()) {
            case GameState.PLAYING -> {
                if (!inventoryViewManager.currentlyDrawing()) {
                    hudView.RightClick(x, y);
                    player.RightClick(x, y, currWorldSpawn, hudView.getSlots());
                    if (currWorldSpawn.getChest() != null) {
                        inventoryViewManager.setChest(currWorldSpawn.getChest());
                    }
                } else {
                    inventoryViewManager.RightClick();
                }
            }
            case GameState.PAUSE -> {
            }
            case GameState.LOSE -> {
            }
            case GameState.MENU -> {
            }
        }
    }

    @Override
    public void OnHover(int x, int y) {
        switch (gameEngine.getState()) {
            case GameState.PLAYING -> {
                if (inventoryViewManager.currentlyDrawing()) {
                    inventoryViewManager.Hover(x, y);
                } else {
                    hudView.Hover(x, y);
                }
            }
            case GameState.PAUSE -> {
            }
            case GameState.LOSE -> {
            }
            case GameState.MENU -> {
            }
        }
    }

    public void playSound(SoundEffect i) {
        gameEngine.playSound(i);
    }

    @Override
    public void OnScroll(int x) {
        if (!inventoryViewManager.currentlyDrawing()) {
            scrollNum = hudView.getSelectedSlot() + x;
            if (scrollNum > 8) {
                scrollNum = 0;
            } else if (scrollNum < 0) {
                scrollNum = 8;
            }
            hudView.setSelectItem(scrollNum);
        }
    }
}
