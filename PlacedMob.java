
import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.List;

public class PlacedMob {

    private final EntityMob mob;
    private int currentHealth;
    private final int ySort;
    private final Rectangle collArea;
    private int animationCounter;
    private int spriteNum;
    private double x,y;
    private EntityMob.AI mobState;
    private EntityMob.direction moveDir;

    public PlacedMob(EntityMob mob, Point location) {
        this.mob = mob;
        this.currentHealth = mob.health;
        this.x = location.x;
        this.y = location.y;
        this.collArea = new Rectangle((int) mob.collArea.getX() + (int) location.getX(), (int) mob.collArea.getY() + (int) location.getY(), (int) mob.collArea.getWidth(), (int) mob.collArea.getHeight());
        this.ySort = mob.ySort;
        mobState = EntityMob.AI.IDLE;
        moveDir = EntityMob.direction.IDLE;
    }

    public int getSpriteX() {
        return (int) (collArea.getX() + collArea.getWidth() / 2 - mob.width / 2);
    }

    public EntityMob getmob() {
        return mob;
    }

    public int getHealth() {
        return currentHealth;
    }

    public void setHealth(int x) {
        this.currentHealth += x;
    }

    public List<Item> getDrop() {
        return mob.mobDrops;
    }
    public int getDropQuantity(){
        return mob.dropQuantity;
    }

    public int getYSort() {
        return ySort;
    }

    public Rectangle getCollArea() {
        return collArea;
    }

    public int getDamage() {
        return this.mob.damage;
    }
    public void takeDamage(int dmg){
        setHealth(-dmg);
    }

    public void update(double playerX, double playerY, Player player) {
        double dx = playerX - x;
        double dy = playerY - y;
        double distance = Math.hypot(dx, dy);
        moveDir = dx > 0 ? EntityMob.direction.RIGHT : EntityMob.direction.LEFT;

        if (distance <= mob.attackRange) {
            mobState = EntityMob.AI.ATTACK;
        } else if (distance <= mob.aggroRange) {
            mobState = EntityMob.AI.CHASE;
        } else {
            mobState = EntityMob.AI.IDLE;
        }
        switch (mobState) {
            case ATTACK ->
                attack(player);
            case CHASE ->
                chase(dx,dy,distance);
            case IDLE ->
                idle();
        }
        
        animationCounter++;
        if (animationCounter > 10) {
            switch (spriteNum) {
                case 0 ->
                    spriteNum = 1;
                case 1 ->
                    spriteNum = 2;
                case 2 ->
                    spriteNum = 3;
                case 3 ->
                    spriteNum = 0;
            }
            animationCounter = 0;
        }
    }

    private void attack(Player player) {
        player.takeDamage(mob.damage);
    }

    private void chase(double dx, double dy, double distance) {
        if (distance > 0) {
            x += (dx / distance) * mob.speed;
            collArea.x = (int) x;
            y += (dy / distance) * mob.speed;
            collArea.y = (int) y;
        }
    }

    private void idle() {
        moveDir = EntityMob.direction.IDLE;
    }

    public void draw(Graphics2D g2, Camera camera) {
        BufferedImage image = null;
        switch (moveDir) {
            case EntityMob.direction.LEFT -> {
                if (spriteNum == 0) {
                    image = mob.left1;
                }
                if (spriteNum == 1) {
                    image = mob.left2;
                }
                if (spriteNum == 2) {
                    image = mob.left3;
                }
                if (spriteNum == 3) {
                    image = mob.left4;
                }
            }
            case EntityMob.direction.RIGHT -> {
                if (spriteNum == 0) {
                    image = mob.right1;
                }
                if (spriteNum == 1) {
                    image = mob.right2;
                }
                if (spriteNum == 2) {
                    image = mob.right3;
                }
                if (spriteNum == 3) {
                    image = mob.right4;
                }
            }
            case EntityMob.direction.IDLE -> {
                if (spriteNum == 0) {
                    image = mob.idle1;
                }
                if (spriteNum == 1) {
                    image = mob.idle2;
                }
                if (spriteNum == 2) {
                    image = mob.idle3;
                }
                if (spriteNum == 3) {
                    image = mob.idle4;
                }
            }
        }
        int mobX = (int) (x - camera.getTx());
        int mobY = (int) (y - camera.getTy());
        g2.drawImage(image, mobX, mobY, mob.width, mob.height, null);

        
        double fillHealth = ((double) currentHealth / 100) * (double) 100;
        g2.setColor(new Color(36, 33, 52, 230));
        g2.drawRect(mobX, mobY-10, 50, 5);
        g2.setColor(new Color(255, 0, 0));
        g2.fillRect(mobX, mobY-9, (int) fillHealth, 4);
        // g2.setColor(Color.red);
        // g2.drawRect(collArea.x - (int)camera.getTx(), collArea.y - (int) camera.getTy(), collArea.width, collArea.height);
    }
}
