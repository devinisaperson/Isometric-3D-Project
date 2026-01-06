import java.awt.Color;
import java.util.Comparator;

public class DeepPixel implements Comparator<DeepPixel>{
    public final Color color;
    public final double depth;

    DeepPixel(Color color, double depth) {
        this.color = color;
        this.depth = depth;
    }

    @Override
    public int compare(DeepPixel obj1, DeepPixel obj2) {
        return Double.compare(obj1.depth, obj2.depth);
    }
}
