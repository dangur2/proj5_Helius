import java.awt.Graphics2D;
import java.awt.Rectangle;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import javax.imageio.ImageIO;

public class LoseMenuView{
    private final ArrayList<Rectangle> buttons = new ArrayList<>();
    private BufferedImage pauseBackground, retryButton, exitButton, gameDied;
    private final GameEngine ge;

    public LoseMenuView(GameEngine ge){
        this.ge = ge;
        loadSprites();
        createBounds();
    }

    private void createBounds() {
        for (int i = 0; i < 2; i++) {
            buttons.add(new Rectangle(350,190 + (i * 60),100,60));
        }
    }

    private void loadSprites() {
        try {
            pauseBackground = ImageIO.read(getClass().getResourceAsStream("/assets/Background/pauseScreen.png"));
            retryButton = ImageIO.read(getClass().getResourceAsStream("/assets/Font/retryButton.png"));
            exitButton = ImageIO.read(getClass().getResourceAsStream("/assets/Font/pauseExitButton.png"));
            gameDied = ImageIO.read(getClass().getResourceAsStream("/assets/Font/gameDied.png"));
        } catch (Exception e) {
        }
    }
    public void LeftClick(int x, int y){
        for (int i = 0; i < buttons.size(); i++) {
            if(buttons.get(i).contains(x,y)){
                switch (i) {
                    case 0 -> { //resume
                        ge.setMapType(MapType.GENERATED);
                        ge.setCurrentState(GameState.PLAYING);
                    }
                    case 1 -> { //exit
                        ge.setCurrentState(GameState.MENU);
                    }
                }
            }
        }
    }
    public void draw(Graphics2D g2){
        g2.drawImage(pauseBackground, 300, 100, null);
        g2.drawImage(gameDied, 342, 132, null);
        g2.drawImage(retryButton, 350, 190, null);
        g2.drawImage(exitButton, 350, 250, null);
    }
}