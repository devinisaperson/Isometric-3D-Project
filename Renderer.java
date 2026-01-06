import java.awt.Color;
import java.awt.Graphics2D;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
public class Renderer {
    public TriangleGrid triView; //why is this public??
    private final double triW;
    private final double triH; //not actually the height of a triangle, it's half that, since everything cares about the displacement between "adjacent" triangles
    private int r;
    private boolean up;
    private double[] center = new double[3];

    private BufferedImage bufferImage;
    private int bufferX;
    private int bufferY;

    private TextureImporter textureImporter;

    public Renderer() {
        triW = 24;
        triH = 12;
        r = 0;
        up = true;
        center[0] = 0.0;
        center[1] = 0.0;
        center[2] = 0.0;
        triView = new TriangleGrid();
        textureImporter = new TextureImporter(triW, triH);
    }
    
    public void resetTriGrid() {
        triView = new TriangleGrid();
        bufferImage = null;
    }
    
    public void rotateCW() {
        r = Math.floorMod(r-1, 4);
        resetTriGrid();
    }
    
    public void rotateCCW() {
        r = Math.floorMod(r+1, 4);
        resetTriGrid();
    }

    public double[] getRCenter() {
        return OtherHelper.rotate3DCoords(center, r);
        //return new double[]{temp[0], center[1], temp[1]};
    }

    public double getRCenter(int index) {
        return OtherHelper.rotateCoords(center, r)[index];
    }
    
    public double[] getCenter() {
        return center; //this is dumb and stupid and needs to be refactored later
    }
    
    public void setCenter(double[] newCenter) {
        center = newCenter;
    }

    public int getR() {
        return r;
    }
    
    public int[] coordsToWorldPixels(int w, int h) {
        int[] pixels = {
            (int)Math.floor(triW*(- getRCenter()[0] + getRCenter()[2]) - w/2), 
            (int)Math.floor(triH*(getRCenter()[0] - 2*getRCenter()[1] + getRCenter()[2]) - h/2)
        };
        return pixels;
    }
    
    public void render(Graphics2D g2, World world, Sprite[] sprites, int x, int y, int w, int h) {
        BufferedImage tempBufferedImage = new BufferedImage(w,h,BufferedImage.TYPE_INT_ARGB);
        Graphics2D tempG2 = tempBufferedImage.createGraphics();
        triView.updateGrid(world, w, h, w/2, h/2, triW, triH, r, getRCenter(), up, textureImporter);
        
        //triView.drawTriangleGrid(tempG2, w/2, h/2, triW, triH, center);
        int bufferXDelta = bufferX - coordsToWorldPixels(w, h)[0];
        int bufferYDelta = bufferY - coordsToWorldPixels(w, h)[1];
        if (bufferImage == null) { //|| Time.getFPS() >= 300) { //jannnk workaround, if we're at a lot of fps, redraw everything properly
            triView.drawTriangleGrid(tempG2, w/2, h/2, triW, triH, r, getRCenter());
            //triView.drawTriangleGrid(tempG2, w, h, w/2, h/2, triW, triH, r, getRCenter());
        } else { //this is prone to make janky images //update: this is less prone to make janky images //update: this is still *very* prone to make janky images
            
            tempG2.drawImage(bufferImage, new AffineTransform(1f,0f,0f,1f,(float)bufferXDelta,(float)bufferYDelta), null);
            
            if (bufferYDelta > 0) {
                BufferedImage row = new BufferedImage(w,Math.abs(bufferYDelta),BufferedImage.TYPE_INT_ARGB);
                Graphics2D rowG2 = row.createGraphics();

                triView.drawTriangleGrid(rowG2, w, Math.abs(bufferYDelta), w/2, h/2, triW, triH, r, getRCenter());
                //triView.drawTriangleGrid(rowG2, w/2, h/2, triW, triH, center);
                tempG2.drawImage(row, new AffineTransform(1f,0f,0f,1f,0f,0f), null);
                //System.out.println("Up");
            } else if (bufferYDelta < 0) {
                BufferedImage row = new BufferedImage(w,Math.abs(bufferYDelta),BufferedImage.TYPE_INT_ARGB);
                Graphics2D rowG2 = row.createGraphics();

                triView.drawTriangleGrid(rowG2, w, Math.abs(bufferYDelta), w/2, -h/2-bufferYDelta-1, triW, triH, r, getRCenter());
                //triView.drawTriangleGrid(rowG2, w/2, h/2, triW, triH, center);
                tempG2.drawImage(row, new AffineTransform(1f,0f,0f,1f,0f,(float)(h+bufferYDelta)), null);
                //System.out.println("Down");
            }
            
            //X is clamped to at least triW to avoid weird unexplained bugged draws
            BufferedImage col = new BufferedImage(Math.max(Math.abs(bufferXDelta),(int)(triW+1)),Math.abs(h-bufferYDelta),BufferedImage.TYPE_INT_ARGB);
            Graphics2D colG2 = col.createGraphics();
            if (bufferXDelta > 0) {
                if (bufferYDelta >= 0) {
                    triView.drawTriangleGrid(colG2, Math.abs(bufferXDelta), h-Math.abs(bufferYDelta), w/2, h/2-bufferYDelta, triW, triH, r, getRCenter());
                    tempG2.drawImage(col, new AffineTransform(1f,0f,0f,1f,0f,bufferYDelta), null);
                    //System.out.println("Left-Up");
                } else {
                    triView.drawTriangleGrid(colG2, Math.abs(bufferXDelta), h-Math.abs(bufferYDelta), w/2, h/2, triW, triH, r, getRCenter());
                    tempG2.drawImage(col, new AffineTransform(1f,0f,0f,1f,0f,0f), null);
                    //System.out.println("Left-Down");
                }
            } else if (bufferXDelta < 0) {
                if (bufferYDelta >= 0) {
                    triView.drawTriangleGrid(colG2, Math.abs(bufferXDelta), h-Math.abs(bufferYDelta), -w/2-bufferXDelta, h/2-bufferYDelta, triW, triH, r, getRCenter());
                    tempG2.drawImage(col, new AffineTransform(1f,0f,0f,1f,w+bufferXDelta,bufferYDelta), null);
                    //System.out.println("Right-Up");
                } else {
                    triView.drawTriangleGrid(colG2, Math.abs(bufferXDelta), h-Math.abs(bufferYDelta), -w/2-bufferXDelta, h/2, triW, triH, r, getRCenter());
                    tempG2.drawImage(col, new AffineTransform(1f,0f,0f,1f,w+bufferXDelta,0f), null);
                    //System.out.println("Right-Down");
                }
            }    
        }
        
        /*
        BufferedImage test = new BufferedImage(100,100,BufferedImage.TYPE_INT_ARGB);
        Graphics2D testG2 = (Graphics2D) test.createGraphics();
        
        testG2.setColor(Color.BLACK);
        testG2.fillRect(0, 0, 100, 100);
        tempG2.drawImage(test, new AffineTransform(1f,0f,0f,1f,0f,0f), null);
        */
       
        bufferX = coordsToWorldPixels(w, h)[0];
        bufferY = coordsToWorldPixels(w, h)[1];
        bufferImage = tempBufferedImage;

        //actual draw to the actual screen
        g2.drawImage(bufferImage, new AffineTransform(1f,0f,0f,1f,0f,0f), null);

        for (Sprite sprite : sprites) {
            sprite.drawSprite(g2, w, h, triW, triH, r, center);
        }
        
        
        //delete later
        //triView.drawTriangleGrid(tempG2, w/2, h/2, triW, triH, center);
        //bufferImage = tempBufferedImage;
        //debug stuff
        g2.setColor(Color.WHITE);
        g2.drawString(bufferX+" "+bufferY, 0, 2*12);
        g2.drawString(bufferXDelta+" "+bufferYDelta, 0, 3*12);
        g2.drawString(center[0]+" ", 0, 4*12);
        g2.drawString(center[1]+" ", 0, 5*12);
        g2.drawString(center[2]+" ", 0, 6*12);
        //g2.drawLine(w/2, 0, w/2, h);
        //g2.drawLine(0, h/2, w, h/2);
        //g2.drawRect(x, y, w, h);
    }
}
