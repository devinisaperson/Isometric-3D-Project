import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
public class Triangle {
    //private final int r;
    //private final int 
    private final BufferedImage texture;
    private final boolean oriantation;
    private final boolean[] borders;
    private int depth;

    public int getDepth() { //stupid thing to get VSCode to stop yelling at me
        return depth;
    }

    public Triangle(BufferedImage texture, boolean oriantation, boolean[] borders) {
        this.texture = texture;
        this.oriantation = oriantation;
        this.borders = borders;
    }

    public void drawTriangle(Graphics2D g2, double triX, double triZ) {
        g2.drawImage(texture, new AffineTransform(1f,0f,0f,1f,Math.floor(triX),Math.floor(triZ)), null);
    }

    public void drawTriangleEdges(Graphics2D g2, double triX, double triZ, double triW, double triH) {
        int[] pointsX = {
            (int) Math.floor(triX + triW*(oriantation?1:0)), 
            (int) Math.floor(triX + triW*(oriantation?0:1)), 
            (int) Math.floor(triX + triW*(oriantation?1:0))
        };
        int[] pointsY = {
            (int) Math.floor(triZ),
            (int) Math.floor(triZ + triH),
            (int) Math.floor(triZ + triH*2)
        };
        g2.setColor(Color.BLACK);
        for (int i = 0; i < 3; i++) {
            if (borders[i]) {
                int offset = (i==2&&oriantation) ? 0:0;//1 : 0;
                int offset2 = (i==2&&oriantation&&borders[0]) ? 0:0;//1 : 0;
                g2.drawLine(pointsX[i]-offset,pointsY[i],pointsX[Math.floorMod(i+1,3)]-offset,pointsY[Math.floorMod(i+1,3)]+offset2);
            }
        }
    }
}