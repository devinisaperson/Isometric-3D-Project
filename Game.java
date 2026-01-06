import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.event.*;
import javax.swing.JComponent;
public class Game extends JComponent {
    World world;
    Renderer camera;
    Player player;
    int frame;
    public Game() {
        world = new World(8,64);
        camera = new Renderer();
        player = new Player(new double[]{1,32.0,1}, new double[]{0.0,6.0,0.0});
        frame = 0;
    }
    
    @Override
    public void paintComponent(Graphics g) {
        Time.updateFPS();
        Time.updateDeltaTime();
        
        Graphics2D g2 = (Graphics2D) g;
        
        if (InputHandler.tappedKeys.contains(KeyEvent.VK_RIGHT)) {
            camera.rotateCW();
        }
        if (InputHandler.tappedKeys.contains(KeyEvent.VK_LEFT)) {
            camera.rotateCCW();
        }
        InputHandler.resetTappedKeys();
        
        //player.setCoords(center);
        if (frame >= 2) {
            player.updateSprite(world, camera.getR());
        }
        
        camera.setCenter(player.getCoords());
        camera.render(g2, world, new Sprite[]{player}, 0, 0, getWidth(), getHeight());
        //int cubeh = 10;
        //int cubew = 20;
        //gameWorld.drawWorld(g2, getWidth()/2, getHeight()/2, cubew, cubeh, 0, center, true, null, null);
        
        //fps counter
        g2.drawString(Time.getFPS()+"", 0, 12);
        frame++;
        
        /*
        for (int key : InputHandler.heldKeys) {
            System.out.println(key);
        }
        if (InputHandler.heldKeys.isEmpty()) {
            System.out.println("no input");
        }
        */
    }
}
