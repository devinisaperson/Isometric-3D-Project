/*
import java.awt.image.BufferedImage;

public class BufferedDeepImage {
    private double[][] depths;
    public BufferedDeepImage(int width, int height, int imageType) {
        super(width, height, imageType);
        depths = new double[width][height];
    }

    public double[][] getDepths() {
        return depths;
    }
    
    public void imposeImage(BufferedDeepImage bdimg) {
        int minWidth = Math.min(super.getWidth(), bdimg.getWidth());
        int minHeight = Math.min(super.getHeight(), bdimg.getHeight());
        double[][] bdimgDepths = bdimg.getDepths();
        for (int i = 0; i < minWidth; i++) {
            for (int j = 0; j < minHeight; j++) {
                if (this.depths[i][j] < bdimgDepths[i][j]) {
                    super.setRGB(i, j, bdimg.getRGB(i, j));
                    this.depths[i][j] = bdimgDepths[i][j];
                }
            }
        }
    }

    public void imposeImage(int x, int y, BufferedDeepImage bdimg) {
        int maxX = Math.min(super.getWidth()-x, bdimg.getWidth());
        int maxY = Math.min(super.getHeight()-y, bdimg.getHeight());
        double[][] bdimgDepths = bdimg.getDepths();
        for (int i = 0; i < maxX; i++) {
            for (int j = 0; j < maxY; j++) {
                if (this.depths[x+i][y+j] < bdimgDepths[i][j]) {
                    super.setRGB(x+i, y+j, bdimg.getRGB(i, j));
                    this.depths[x+i][y+j] = bdimgDepths[i][j];
                }
            }
        }
    }
}
*/