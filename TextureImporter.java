
import java.awt.Graphics2D;
import java.awt.Polygon;
import java.awt.Shape;
import java.awt.geom.AffineTransform;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

public class TextureImporter {
    public static final BufferedImage TEXTURES = getImage("textures.png");
    public static final BufferedImage[][] SPLIT_TEXTURES = splitTextures(TEXTURES);
    private final BufferedImage[][][][] transformedTextures;

    public TextureImporter(double triW, double triH) {
        transformedTextures = transformTiles(SPLIT_TEXTURES, triW, triH);
    }

    public BufferedImage[][][][] getTransformedTextures() {
        return transformedTextures;
    }

    public static BufferedImage getImage(String pathname) {
        BufferedImage img = null;
        try {
            img = ImageIO.read(new File(pathname));
        } catch (IOException e) {
        }
        return img;
    }

    public static BufferedImage[][] splitTextures(BufferedImage img) {
        BufferedImage[][] result = new BufferedImage[3][6];
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                result[i][j] = img.getSubimage(j*12, i*12, 12, 12);
            }
        }
        return result;
    }
    
    public static BufferedImage[][][][] transformTiles(BufferedImage[][] tiles, double triW, double triH) {
        BufferedImage[][][][] result = new BufferedImage[3][6][4][2]; //cursed
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 6; j++) {
                if (j > 3) {
                    result[i][j] = splitTop(tiles[i][j], triW, triH);
                } else {
                    result[i][j] = splitSide(tiles[i][j], triW, triH, j);
                }   
            }
        }
        return result;
    }

    public static BufferedImage[][] splitTop(BufferedImage texture, double triW, double triH) {
        BufferedImage[][] result = new BufferedImage[4][2];
        for (int r = 0; r < 4; r++) {
            for (int side = 0; side < 2; side++) {
                BufferedImage temp = new BufferedImage((int)triW, (int)(2*triH), BufferedImage.TYPE_INT_ARGB);
                
                double[][] matrix = {
                    OtherHelper.rotateCoords(2,2, r), //make dependent on triW and triH and resolution later
                    OtherHelper.rotateCoords(-1,1, r)
                };
                
                //double[] offset = ArrayOperations.arraySum(new double[]{triW/2,triH/2}, OtherHelper.rotateCoords(-triW/2,-triH/2, r));
                double[] offset;
                switch (Math.floorMod(r,4)) {
                    default -> {
                        offset = new double[]{-triW, 0};
                    }
                    case 1 -> {
                        offset = new double[]{0, triH};
                    }
                    case 2 -> {
                        offset = new double[]{triW, 0};
                    }
                    case 3 -> {
                        offset = new double[]{0, -triH};
                    }
                }
                offset = ArrayOperations.arraySum(offset, new double[]{triW,0});

                temp.createGraphics().drawImage(
                    texture, 
                    new AffineTransform(
                        matrix[0][0],
                        matrix[1][0],
                        matrix[0][1],
                        matrix[1][1],
                        ((side==0?-1:(int)-triW+1))+offset[0],
                        ((int)(triH)+1+offset[1])
                        ),
                    null
                );

                result[r][side] = temp;
            }
        }
        return result;
    }

    public static BufferedImage[][] splitSide(BufferedImage texture, double triW, double triH, int rOffset) {
        BufferedImage[][] result = new BufferedImage[4][2];
        for (int r = 0; r < 4; r++) {
            int adjR = Math.floorMod(r+rOffset, 4);
            for (int side = 0; side < 2; side++) {
                BufferedImage temp = new BufferedImage((int)triW, (int)(2*triH), BufferedImage.TYPE_INT_ARGB);

                temp.createGraphics().drawImage(
                    texture, 
                    new AffineTransform(
                        2f,
                        (r%2==0?1f:-1f),
                        0f,
                        -2f,
                        0f,
                        (float)(r%2==0?(side==0?1*triH+1:2*triH):(side==0?3*triH:2*triH+1))
                    ),
                    null
                );
                temp = cutTexture(temp, side+(r%2==0?0:2));

                result[adjR][side] = temp;
            }
        }
        return result;
    }

    public static BufferedImage cutTexture(BufferedImage texture, int side)  {
        BufferedImage result = new BufferedImage(24, 24, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = result.createGraphics();
        g2.drawImage(texture, new AffineTransform(1f,0f,0f,1f,0f,0f), null);
        Shape cut;
        switch (side) {
            case 0 -> {
                cut = new Polygon(new int[]{0,0,24}, new int[]{12,0,0}, 3);
            }
            case 1 -> {
                cut = new Polygon(new int[]{0,24,24}, new int[]{24,24,12}, 3);
            }
            case 2 -> {
                cut = new Polygon(new int[]{0,0,24}, new int[]{12,24,24}, 3);
            }
            case 3 -> {
                cut = new Polygon(new int[]{0,24,24}, new int[]{0,0,12}, 3);
            }
            default -> {
                cut = new Polygon(new int[]{0,24,24,0}, new int[]{0,0,24,24}, 4);
            }
        }
        for (int i = 0; i < 24; i++) {
            for (int j = 0; j < 24; j++) {
                if (cut.contains(i, j)) {
                    result.setRGB(i,j,0);
                }
            }
        }
        return result;
    }
}
