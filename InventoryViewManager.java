
import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class InventoryViewManager {

    private final SlotInteraction slotInteraction;
    private final SlotInteractionView slotInteractionView;
    private final InventoryView inventoryView;
    private final CraftingView craftingView;
    private final ChestView chestView;
    private BufferedImage inventoryBackground, inventoryMenuButton;
    private final int inventoryX = 191, inventoryY = 165;
    private final ArrayList<Rectangle> menuButtonsCollision = new ArrayList<>();
    private final int menuButtons = 2;
    private boolean showCrafting = false;
    private boolean showChest = false;
    private boolean showInventory = false;
    private Chest currChest;
    private boolean holdingShift = false;
    private Item selectedItem;
    private int hoverX, hoverY;
    private final Inventory inventory;

    public InventoryViewManager(Inventory inventory, ItemCatalog itemCatalog) {
        this.slotInteraction = new SlotInteraction(this);
        this.slotInteractionView = new SlotInteractionView(this);
        this.inventoryView = new InventoryView(inventory, slotInteraction, slotInteractionView,this);
        this.craftingView = new CraftingView(inventory, itemCatalog, this, slotInteraction, slotInteractionView);
        this.chestView = new ChestView(inventory, inventoryView.getInventoryButtons(),this, slotInteraction, slotInteractionView);
        this.inventory = inventory;

        loadSprites();
        loadMenuButtons();
    }
    public void bPressed(){
        resetHeldItem();
        if (currentlyDrawing()) {
            showCrafting = false;
            showInventory = false;
            closeChest();
        } else if (!currentlyDrawing()) {
            showInventory = true;
            showChest = false;
            showCrafting = false;
        }
    }
    private void resetHeldItem(){
        if (getSelectedItem() != null) {
            inventory.addItem(getSelectedItem());
            removeSelectedItem();
        }
    }
    public void setShiftPressed(boolean shiftPressed){
        holdingShift = shiftPressed;
    }
    public void setSelectedItem(Item item){
        selectedItem = item;
        slotInteraction.setHoldingItem(true);
    }
    public void removeSelectedItem(){
        selectedItem = null;
        slotInteraction.setHoldingItem(false);
    }
    public Item getSelectedItem(){
        return selectedItem;
    }

    public void swapScreen() {
        showInventory = true;
        showCrafting = false;
    }
    public void closeChest(){
        showChest = false;
        if (currChest != null) {
            currChest.closeChest();
        }
        this.currChest = null;
        slotInteraction.setChest(currChest);
    }
    public boolean currentlyDrawing(){
        return showInventory || showChest || showCrafting;
    }
    public void setChest(Chest currChest) {
        if (this.currChest == currChest) {
            return;
        }
        showChest = true;
        showInventory = false;
        showCrafting = false;
        this.currChest = currChest;
        chestView.setChest(currChest);
    }
    public Rectangle getInventoryButton(){
        return menuButtonsCollision.get(0);
    }

    public void LeftClick() {
        if (!showChest) {
            for (int i = 0; i < menuButtonsCollision.size(); i++) {
                if (menuButtonsCollision.get(i).contains(new Point(hoverX, hoverY))) {
                    switch (i) {
                        case 0 -> {
                            showInventory = true;
                            showCrafting = false;
                        }
                        case 1 -> {
                            showCrafting = true;
                            showInventory = false;
                        }
                    }
                }
            }
        }

        if (showInventory) {
            inventoryView.LeftClick(holdingShift);
        }
        if (showCrafting) {
            craftingView.LeftClick(holdingShift);
        }
        if (showChest) {
            chestView.LeftClick(holdingShift);
        }
    }

    public void RightClick() {
        if (showInventory) {
            inventoryView.RightClick();
        }
        if (showCrafting) {
            craftingView.RightClick();
        }
        if (showChest) {
            chestView.RightClick();
        }
        
    }
    public int getHoverX(){
        return hoverX;
    }
    public int getHoverY(){
        return hoverY;
    }

    public void Hover(int mouseX, int mouseY) {
        hoverX = mouseX;
        hoverY = mouseY;
        if (showInventory) {
            inventoryView.Hover();
        }
        if (showCrafting) {
            craftingView.Hover();
        }
        if (showChest) {
            chestView.Hover();
        }
    }

    private void loadSprites() {
        try {
            inventoryBackground = ImageIO.read(getClass().getResourceAsStream("/assets/Background/inventory_background.png"));
            inventoryMenuButton = ImageIO.read(getClass().getResourceAsStream("/assets/Background/inventoryMenuButton.png"));
        } catch (Exception e) {
        }
    }

    private void loadMenuButtons() {
        for (int i = 0; i < menuButtons; i++) {
            menuButtonsCollision.add(new Rectangle(inventoryX + 6 + (i * 98), inventoryY - 17, 95, 17));
        }
    }

    public void draw(Graphics2D g2) {
        if (!showChest && (showCrafting || showInventory)) {
            g2.drawImage(inventoryBackground, inventoryX, inventoryY, null);
        }

        if (currChest == null) {
            for (Rectangle i : menuButtonsCollision) {
                g2.drawImage(inventoryMenuButton, (int) i.getX(), (int) i.getY(), null);
            }
            g2.setFont(new Font("MONOSPACED", Font.BOLD, 15));
            g2.setColor(Color.black);
            g2.drawString("Inventory", (int) menuButtonsCollision.get(0).getX() + 7, (int) menuButtonsCollision.get(0).getY() + 12);
            g2.setColor(Color.white);
            g2.drawString("Inventory", (int) menuButtonsCollision.get(0).getX() + 6, (int) menuButtonsCollision.get(0).getY() + 12);

            g2.setColor(Color.black);
            g2.drawString("Crafting", (int) menuButtonsCollision.get(1).getX() + 10, (int) menuButtonsCollision.get(1).getY() + 12);
            g2.setColor(Color.white);
            g2.drawString("Crafting", (int) menuButtonsCollision.get(1).getX() + 9, (int) menuButtonsCollision.get(1).getY() + 12);
        }
        if (showInventory) {
            inventoryView.draw(g2);
        }
        if (showCrafting) {
            craftingView.draw(g2);
        }
        if (showChest) {
            chestView.draw(g2);
        }
    }
}
