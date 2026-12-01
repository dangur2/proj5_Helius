
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;

public class SlotInteractionView {
    private Inventory inventory;
    private Chest chest;
    private final InventoryViewManager inventoryViewManager;
    public SlotInteractionView(InventoryViewManager inventoryViewManager){
        this.inventoryViewManager = inventoryViewManager;
    }

    public void setInventory(Inventory inventory){
        this.inventory = inventory;
    }
    public void setChest(Chest chest){
        this.chest = chest;
    }
    private Item getItem(int slot) {
        if (slot < 36) {
            return inventory.getItem(slot);
        }
        if (slot >= 36) {
            return chest.getChestInventory().getItem(slot - 36);
        }
        return null;
    }


    public void drawSlots(Graphics2D g2, BufferedImage slot, ArrayList<Rectangle> list){
        for (int i = 0; i < list.size(); i++) {
            g2.drawImage(slot, (int) list.get(i).getX(), (int) list.get(i).getY(), null);
            Item item = getItem(i);
            if (item != null) {
                g2.setFont(new Font("MONOSPACED", Font.BOLD, 11));
                g2.setColor(Color.white);
                g2.drawString(Integer.toString(item.getQuantity()), (int) list.get(i).getX(), (int) list.get(i).getY() + 10 );
                g2.drawImage(item.getHotbarIcon(), (int) list.get(i).getX() + 7, (int) list.get(i).getY() + 5, null);
            }
        }
    }

    public void drawHover(Graphics2D g2, boolean displayHover, int hoverSlot, BufferedImage leftClickIcon, BufferedImage rightClickIcon, int hoverDisplayX, int hoverDisplayY){
        if (displayHover) {
            Item item = getItem(hoverSlot);
            if (item == null) {
                return;
            }
            String itemDescription = item.getHoverDescription();
            String[] descLines = itemDescription.split("\n");
            g2.setFont(new Font("MONOSPACED", Font.BOLD, 15));
            FontMetrics textSize = g2.getFontMetrics();

            int nameWidth = textSize.stringWidth(item.getItemName());
            int descWidth = 0;
            int mouseWidth = leftClickIcon.getWidth() + rightClickIcon.getWidth() + 70;
            for (String line : descLines) {
                descWidth = Math.max(descWidth, textSize.stringWidth(line));
            }
            int TextWidth = Math.max(mouseWidth, Math.max(nameWidth, descWidth));
            
            int lineHeight = textSize.getHeight();
            int descHeight = descLines.length * 10;
            int mouseHeight = leftClickIcon.getHeight();
            int displayHeight = lineHeight + descHeight + mouseHeight + 10;
            int displayWidth = TextWidth + 20;

            int displayX = inventoryViewManager.getHoverX() - 25 + hoverDisplayX / 2;
            int displayY = inventoryViewManager.getHoverY() - hoverDisplayY + 50;
            int textPadding = 5;
            //hover background
            g2.setColor(Color.black);
            g2.fillRoundRect(displayX - 1, displayY - 1, displayWidth + 2, displayHeight + 2, 9, 9);
            g2.setColor(new Color(36, 33, 52, 230));
            g2.fillRoundRect(displayX, displayY, displayWidth, displayHeight, 9, 9);

            int currY = displayY + 15;
            //itemname
            g2.setColor(Color.black);
            g2.drawString(item.getItemName(), displayX + textPadding, currY);
            g2.setColor(Color.white);
            g2.drawString(item.getItemName(), displayX + 1 + textPadding, currY);

            currY += 5;
            //itemdesc
            for (String line : descLines) {
                currY += 10;
                g2.setColor(Color.black);
                g2.drawString(line,displayX + textPadding, currY);
                g2.setColor(Color.white);
                g2.drawString(line,displayX + textPadding + 1, currY);
            }
            int mouseY = displayY + displayHeight - mouseHeight - 10;
            //mousebuttons
            g2.drawImage(leftClickIcon, displayX + textPadding, mouseY + textPadding, null);
            g2.drawImage(leftClickIcon, displayX + textPadding + 60, mouseY+ textPadding, null);
            //mousebuttontext
            g2.setColor(Color.black);
            g2.drawString("All", displayX + textPadding + 10, mouseY+15);
            g2.setColor(Color.white);
            g2.drawString("All", displayX + textPadding + 11, mouseY+15);

            g2.setColor(Color.black);
            g2.drawString("1x", displayX + textPadding + 70, mouseY+15);
            g2.setColor(Color.white);
            g2.drawString("1x", displayX + textPadding + 71, mouseY+15);
        }
    }
    public void drawCraftingHover(Graphics2D g2, ArrayList<Rectangle> list, boolean displayHover, int hoverSlot, int hoverDisplayX, int hoverDisplayY, ItemRecipe item, BufferedImage highlight){
        if (displayHover) {
            if (item == null) {
                return;
            }
            String itemDescription = item.itemDescription;

            //highlight item
            g2.drawImage(highlight, (int) list.get(hoverSlot).getX()+ 7, (int) list.get(hoverSlot).getY()+5, 32 , 32, null);

            g2.setFont(new Font("MONOSPACED", Font.BOLD, 15));
            FontMetrics textSize = g2.getFontMetrics();
            
            int textWidth = Math.max(textSize.stringWidth(item.name),textSize.stringWidth(itemDescription));
            int requirmentWidth = 0;
            for (int i = 0; i < item.itemRequirement.size();i++){
                requirmentWidth = textSize.stringWidth(item.itemRequirement.get(i).getItem().getItemName());
            }
            textWidth = Math.max(textWidth, requirmentWidth);
            int textHeight = textSize.getHeight();
            g2.setColor(Color.black);
            g2.fillRoundRect((inventoryViewManager.getHoverX() - 26 + hoverDisplayX / 2), (inventoryViewManager.getHoverY() + 80 - hoverDisplayY / 2) - 46, textWidth + 17, (textHeight * 4) + 2, 9, 9);
            g2.setColor(new Color(36, 33, 52, 230));
            g2.fillRoundRect((inventoryViewManager.getHoverX() - 25 + hoverDisplayX / 2), (inventoryViewManager.getHoverY() + 80 - hoverDisplayY / 2) - 45, textWidth + 15, (textHeight) * 4, 9, 9);

            //3d text, resource cost
            for (int i = 0; i < item.itemRequirement.size(); i++) {
                g2.drawImage(item.itemRequirement.get(i).getItem().getHotbarIcon(), inventoryViewManager.getHoverX() - 20 + hoverDisplayX / 2, (inventoryViewManager.getHoverY() + 80 - hoverDisplayY) + (15 * i), 16,16, null);
                g2.setColor(Color.black);
                g2.setFont(new Font("MONOSPACED", Font.BOLD, 13));
                g2.drawString(Integer.toString(item.itemRequirement.get(i).getQuantity()), inventoryViewManager.getHoverX() - 11 + hoverDisplayX / 2, (inventoryViewManager.getHoverY() + 98 - hoverDisplayY) + (15 * i));
                g2.setColor(Color.white);
                g2.drawString(Integer.toString(item.itemRequirement.get(i).getQuantity()), inventoryViewManager.getHoverX() - 10 + hoverDisplayX / 2, (inventoryViewManager.getHoverY() + 98 - hoverDisplayY) + (15 * i));

                g2.setColor(Color.black);
                g2.drawString(item.itemRequirement.get(i).getItem().getItemName(), inventoryViewManager.getHoverX() + hoverDisplayX / 2, (inventoryViewManager.getHoverY() + 92 - hoverDisplayY) + (15 * i));
                g2.setColor(Color.white);

                if (!inventory.contains(item.itemRequirement.get(i).getItem(), item.itemRequirement.get(i).getQuantity())) {
                    g2.setColor(Color.red);
                }
                g2.drawString(item.itemRequirement.get(i).getItem().getItemName(), inventoryViewManager.getHoverX() + 1 + hoverDisplayX / 2, (inventoryViewManager.getHoverY() + 92 - hoverDisplayY) + (15 * i));
            }

            //3d text, item name
            g2.setFont(new Font("MONOSPACED", Font.BOLD, 15));
            g2.setColor(Color.black);
            g2.drawString(item.name, inventoryViewManager.getHoverX() - 20 + hoverDisplayX / 2, inventoryViewManager.getHoverY() + 72 - hoverDisplayY);
            g2.setColor(Color.white);
            g2.drawString(item.name, inventoryViewManager.getHoverX() - 19 + hoverDisplayX / 2, inventoryViewManager.getHoverY() + 72 - hoverDisplayY);

            //3d text, item use
            g2.setColor(Color.black);
            g2.drawString(itemDescription, inventoryViewManager.getHoverX() - 20 + hoverDisplayX / 2, inventoryViewManager.getHoverY() + 130 - hoverDisplayY);
            g2.setColor(Color.white);
            g2.drawString(itemDescription, inventoryViewManager.getHoverX() - 19 + hoverDisplayX / 2, inventoryViewManager.getHoverY() + 130 - hoverDisplayY);
        }
    }
    public void drawHoverItem(Graphics2D g2){
        if (inventoryViewManager.getSelectedItem() != null) {
            g2.setFont(new Font("MONOSPACED", Font.BOLD, 13));
            g2.drawImage(inventoryViewManager.getSelectedItem().getHotbarIcon(), inventoryViewManager.getHoverX(), inventoryViewManager.getHoverY(), null);
            g2.drawString(Integer.toString(inventoryViewManager.getSelectedItem().getQuantity()), inventoryViewManager.getHoverX(), inventoryViewManager.getHoverY());
        }
    }
}
