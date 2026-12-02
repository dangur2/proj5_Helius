
import java.awt.event.MouseEvent;
import java.awt.event.MouseListener;
import java.awt.event.MouseMotionListener;

public class MouseHandler implements MouseListener, MouseMotionListener{

    private ClickListener active;
    private int x, y;
    private boolean rightClickPressed = false;

    public MouseHandler() {
        
    }

    public void setActive(ClickListener active){
        this.active = active;
    }

    @Override
    public void mouseClicked(MouseEvent e) {
    }

    @Override
    public void mousePressed(MouseEvent e) {
            if (e.getButton() == MouseEvent.BUTTON1) {
                active.OnLeftClick(e.getX(), e.getY());
            }
            if (e.getButton() == MouseEvent.BUTTON3) {
                rightClickPressed = true;
                active.OnRightClick(e.getX(), e.getY());
            }
    }

    @Override
    public void mouseReleased(MouseEvent e) {
        rightClickPressed = false;
    }

    @Override
    public void mouseEntered(MouseEvent e) {
        
    }

    @Override
    public void mouseExited(MouseEvent e) {

    }

    @Override
    public void mouseDragged(MouseEvent e) {
        x = e.getX();
        y = e.getY();
        active.OnHover(e.getX(), e.getY());
    }

    @Override
    public void mouseMoved(MouseEvent e) {
        x = e.getX();
        y = e.getY();
        active.OnHover(e.getX(), e.getY());
    }

    public int getMx(){
        return x;
    }
    public int getMy(){
        return y;
    }

    public boolean isRightClickPressed() {
        return rightClickPressed;
    }
}
