import java.awt.event.*;
import java.util.HashSet;
import java.util.Set;

//https://stackoverflow.com/questions/51774451/what-is-better-key-listener-or-key-adapter

public class InputHandler extends KeyAdapter {
    public static Set<Integer> heldKeys = new HashSet<>(); 
    public static Set<Integer> tappedKeys = new HashSet<>(); 
    
    public static void resetTappedKeys () {
        tappedKeys = new HashSet<>();
    }
    
    @Override public void keyPressed(KeyEvent e) {
        heldKeys.add(e.getKeyCode());
        tappedKeys.add(e.getKeyCode());
    }
    
    @Override public void keyReleased(KeyEvent e) {
        heldKeys.remove(e.getKeyCode());
    }
}