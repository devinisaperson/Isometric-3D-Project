import java.awt.Color;
import java.awt.Graphics2D;

public class Sprite
{
    private double[] coords = new double[3];
    
    public Sprite() {
        coords = new double[3];
    }

    public Sprite(double[] coords) {
        coords = new double[3];
        System.arraycopy(coords, 0, this.coords, 0, 3);
    }

    public void setCoords(double[] coords) {
        System.arraycopy(coords, 0, this.coords, 0, 3);
    }

    public void changeCoords(double[] dcoords) {
        for (int i = 0; i < 3; i++) {
            coords[i] += dcoords[i];
        }
    }

    public double[] getCoords() {
        return coords;
    }

    public void drawSprite(Graphics2D g2, int screenW, int screenH, double triW, double triH, int r, double[] center) {
        double[] rcoords = OtherHelper.rotate3DCoords(coords, r);
        double[] rcenter = OtherHelper.rotate3DCoords(center, r);
        double[] difference = {
            rcoords[0]-rcenter[0],
            rcoords[1]-rcenter[1],
            rcoords[2]-rcenter[2],
        };

        int x = (int)Math.floor(screenW/2.0 + (- (difference[0]) + (difference[2]))*triW);
        int y = (int)Math.floor(screenH/2.0 + ((difference[0]) - 2*(difference[1]) + (difference[2]))*triH);
        
        g2.setColor(Color.WHITE);
        g2.drawLine(x,y,x,y-12);
    }

    public void updateSprite() {

    }
}
