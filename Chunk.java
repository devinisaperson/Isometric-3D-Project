
public class Chunk {
    private final Cube[][][] cubes;
    //debated having these variables, breadth and height, for a long time, but ultimately decided that it was 
    //better to have the square prism requirement harded coded to be able to easily keep track of the dementions
    //part of me still doesn't want to give up the flexablity of letting it be freeform, but at the same time
    //when was I ever going to use a chunk that's uneven
    private final int breadth;
    private final int height;
    
    public Chunk(Cube[][][] initCubes, int initBreadth, int initHeight) {
        
        breadth = initBreadth;
        height = initHeight;
        cubes = new Cube[breadth][height][breadth];
        for (int x = 0; x < breadth; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < breadth; z++) {
                    //should be noted this makes clones of the cubes it's given
                    cubes[x][y][z] = new Cube(initCubes[x][y][z]);
                }
            }
        }
    }
    
    public Chunk(int[][][] initIds, int initBreadth, int initHeight) {
        breadth = initBreadth;
        height = initHeight;
        cubes = new Cube[breadth][height][breadth];
        for (int x = 0; x < breadth; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < breadth; z++) {
                    cubes[x][y][z] = new Cube(initIds[x][y][z], (int)(4*Math.random()));
                }
            }
        }
        /*
        BufferedImage tempBufferedImage = new BufferedImage(20*breadth*2,10*(2*(height+breadth)+3),BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = (Graphics2D) tempBufferedImage.getGraphics();
        drawChunk(g2, 20*(breadth-1), 10*2*(height-1), 20, 10, 0, true, null, null);
        imageBuffer = tempBufferedImage;
         */
       
    }
    
    //clone constructor
    public Chunk(Chunk that) {
        breadth = that.breadth;
        height = that.height;
        cubes = new Cube[breadth][height][breadth];
        for (int x = 0; x < breadth; x++) {
            for (int y = 0; y < height; y++) {
                for (int z = 0; z < breadth; z++) {
                    cubes[x][y][z] = new Cube(that.cubes[x][y][z]);
                }
            }
        }
    }
    
    public int getBreadth() {
        return breadth;
    }
    
    public int getHeight() {
        return height;
    }
    
    public Cube[][][] getCubes() {
        return cubes;
    }

    public Cube getCube(int x, int y, int z) {
        return cubes[x][y][z];
    }
    
    public void rotateChunk()
    {
        for (int y = 0; y < height; y++) {
            //get a xz slice out of xyz chunk
            Cube[][] slice = new Cube[breadth][breadth];
            for (int x = 0; x < breadth; x++) {
                System.arraycopy(cubes[x][y], 0, slice[x], 0, breadth);
            }
            Object[][] rotatedSlice = ArrayOperations.rotate2DArray(slice, 1);
            for (int x = 0; x < breadth; x++) {
                for (int z = 0; z < breadth; z++) {
                    cubes[x][y][z] = (Cube) rotatedSlice[x][z];
                }
            }
        }
    }
}
