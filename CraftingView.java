
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class CraftingView {

    private BufferedImage highlight;
    private final RecipeCatalog recipeCatalog;
    private final ArrayList<Rectangle> craftingButtons = new ArrayList<>();
    private final Inventory inventory;
    private final int viewRow = 4, viewCol = 9, craftingX = 191, craftingY = 150, hoverDisplayX = 71, hoverDisplayY = 34;
    private int hoverSlot;
    private boolean displayHover;
    private final InventoryViewManager inventoryViewManager;
    private final SlotInteractionView slotInteractionView;

    public CraftingView(Inventory inventory, ItemCatalog itemCatalog, InventoryViewManager inventoryViewManager, SlotInteraction slotInteraction, SlotInteractionView slotInteractionView) {
        this.slotInteractionView = slotInteractionView;
        this.inventory = inventory;
        this.recipeCatalog = new RecipeCatalog(itemCatalog);
        this.inventoryViewManager = inventoryViewManager;
        loadCraftingButtons();
        loadSprites();
    }

    private void loadSprites() {
        try {
            highlight = ImageIO.read(getClass().getResourceAsStream("/assets/Tiles/highlight_tile2.png"));
        } catch (Exception e) {
        }
    }

    private void loadCraftingButtons() {
        for (int i = 0; i < viewRow; i++) {
            for (int j = 0; j < viewCol; j++) {
                craftingButtons.add(new Rectangle(craftingX + 6 + (j * 49), craftingY + 26 + (i * 49), 46, 46));
            }
        }
    }
    private void consumeResources(ItemRecipe recipe, Inventory inventory){
        for (int i = 0; i < recipe.itemRequirement.size(); i++) {
            inventory.useResources(recipe.itemRequirement.get(i).getItem(), recipe.itemRequirement.get(i).getQuantity());
        }
    }

    public void LeftClick(boolean holdingShift) {
        ItemRecipe recipe = recipeCatalog.getRecipe(hoverSlot);
        if (inventoryViewManager.getSelectedItem() == null && holdingShift) {
            Item craftedItem = null;
            if (craftingButtons.get(hoverSlot).contains(inventoryViewManager.getHoverX(), inventoryViewManager.getHoverY()) && hasAllItemRequirment(hoverSlot)) {
                while (hasAllItemRequirment(hoverSlot)) {
                    consumeResources(recipe, inventory);
                    if (craftedItem == null) {
                        craftedItem = new Item(recipe.craftedItem);
                        craftedItem.increaseQuantity(recipe.amount - 1);
                    } else {
                        craftedItem.increaseQuantity(recipe.amount);
                    }
                }
                
            }if (craftedItem != null) {
                inventory.addCopyOf(craftedItem);
                inventoryViewManager.swapScreen();
            }
        } else if (inventoryViewManager.getSelectedItem() == null) {
            if (craftingButtons.get(hoverSlot).contains(inventoryViewManager.getHoverX(), inventoryViewManager.getHoverY()) && hasAllItemRequirment(hoverSlot)) {
                consumeResources(recipe, inventory);
                inventoryViewManager.setSelectedItem(new Item(recipe.craftedItem));
                inventoryViewManager.getSelectedItem().increaseQuantity(recipe.amount - 1);
                inventoryViewManager.swapScreen();
            }
        }
    }

    public void RightClick() {
        ItemRecipe recipe = recipeCatalog.getRecipe(hoverSlot);
        if (craftingButtons.get(hoverSlot).contains(inventoryViewManager.getHoverX(), inventoryViewManager.getHoverY()) && hasAllItemRequirment(hoverSlot)) {
            if (inventoryViewManager.getSelectedItem() == null || inventoryViewManager.getSelectedItem().getItemName().equals(recipe.craftedItem.getItemName())) {
                consumeResources(recipe, inventory);
            }
            if (inventoryViewManager.getSelectedItem() == null) {
                inventoryViewManager.setSelectedItem(new Item(recipe.craftedItem));
                inventoryViewManager.getSelectedItem().increaseQuantity(recipe.amount - 1);
            } else if (inventoryViewManager.getSelectedItem() != null && inventoryViewManager.getSelectedItem().getItemName().equals(recipe.craftedItem.getItemName())) {
                inventoryViewManager.getSelectedItem().increaseQuantity(recipe.amount);
            }
            if (!hasAllItemRequirment(hoverSlot)) {
                inventoryViewManager.swapScreen();
            }
        }
    }

    public void Hover() {
        displayHover = false;
        for (int i = 0; i < recipeCatalog.getSize(); i++) {
            if (craftingButtons.get(i).contains(inventoryViewManager.getHoverX(), inventoryViewManager.getHoverY())) {
                hoverSlot = i;
                displayHover = true;
            }
        }
    }

    private boolean hasItemRequirement(int slot, int index) {
        return inventory.contains(recipeCatalog.getRecipe(slot).itemRequirement.get(index).getItem(), recipeCatalog.getRecipe(slot).itemRequirement.get(index).getQuantity());
    }

    private boolean hasAllItemRequirment(int recipe) {
        for (int i = 0; i < recipeCatalog.getRecipe(recipe).itemRequirement.size(); i++) {
            if (!hasItemRequirement(recipe, i)) {
                return false;
            }
        }
        return true;
    }

    public void draw(Graphics2D g2) {
        for (int i = 0; i < recipeCatalog.getSize(); i++) {
            if (hasAllItemRequirment(i)) {
                g2.drawImage(recipeCatalog.getRecipe(i).sprite, (int) craftingButtons.get(i).getX() + 7, (int) craftingButtons.get(i).getY() + 5, null);
            } else {
                g2.drawImage(recipeCatalog.getRecipe(i).grayedSprite, (int) craftingButtons.get(i).getX() + 7, (int) craftingButtons.get(i).getY() + 5, null);
            }
        }
        slotInteractionView.drawHoverItem(g2);
        slotInteractionView.drawCraftingHover(g2, craftingButtons, displayHover, hoverSlot, hoverDisplayX, hoverDisplayY, recipeCatalog.getRecipe(hoverSlot), highlight);
    }
}
