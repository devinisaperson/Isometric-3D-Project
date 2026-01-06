import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.Ellipse2D;

public class Shadow extends Sprite {
    public void updateSprite(World world, double[] startingCoords) {
        int x = (int)Math.floor(startingCoords[0]);
        int z = (int)Math.floor(startingCoords[2]);
        for (int y = (int)Math.floor(startingCoords[1])-1; y >= 0; y--) {
            Cube currentCube = world.getCube(x, y, z);
            if (currentCube != null){
                if (currentCube.getId() != 0) {
                    super.setCoords(new double[]{startingCoords[0], y+1, startingCoords[2]});
                    break;
                }
            }
        }
    }

    @Override
    public void drawSprite(Graphics2D g2, int screenW, int screenH, double triW, double triH, int r, double[] center) {
        double[] rcoords = OtherHelper.rotate3DCoords(super.getCoords(), r);
        double[] rcenter = OtherHelper.rotate3DCoords(center, r);
        double[] difference = {
            rcoords[0]-rcenter[0],
            rcoords[1]-rcenter[1],
            rcoords[2]-rcenter[2],
        };

        int x = (int)Math.floor(screenW/2.0 + (- (difference[0]) + (difference[2]))*triW);
        int y = (int)Math.floor(screenH/2.0 + ((difference[0]) - 2*(difference[1]) + (difference[2]))*triH);

        g2.setColor(new Color(0f,0f,0f,0.5f));
        Ellipse2D ellipse = new Ellipse2D.Double(x-5, y, 10, 5);
        g2.fill(ellipse);
        g2.draw(ellipse);
    }
}
