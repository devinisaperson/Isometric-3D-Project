import javax.swing.JFrame;

public class Main {
    public static InputHandler myInputHandler = new InputHandler();
    public static void main(String[] args) {
        JFrame frame = new JFrame();
        
        frame.setSize(1280, 720);
        frame.setTitle("Game");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.addKeyListener(myInputHandler);
        Game camera = new Game();
        frame.add(camera);
        
        frame.setVisible(true);
        try {
            while (true) {
                frame.repaint();
            }
        } catch (Exception e) {
            System.out.println(e);
        }
    }
}