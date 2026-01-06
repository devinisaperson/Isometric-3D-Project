
public class Time
{
    private static final long STARTTIME = System.nanoTime();
    private static long lastTime;
    private static double deltaTime;
    private static double FPS;

    public static void updateDeltaTime() {
        deltaTime = (System.nanoTime() - lastTime) / 1000000000.0;
        lastTime = System.nanoTime();
    }
    
    public static void updateFPS() {
        FPS = 1/(Time.getDeltaTime());
    }
    
    public static double getFPS() {
        return FPS;
    }
    
    public static double getDeltaTime() {
        return deltaTime;
    }
    
    public static double getCurrentTime() {
        return (System.nanoTime() - STARTTIME) / 1000000000.0;
    }
}
