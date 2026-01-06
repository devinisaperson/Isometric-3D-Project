import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

public class TriangleGrid {
    private final int[][] rOffsetLookup = {{1,2},{0,3},{1,4},{2,3}};
    private final PlanarList<List<Triangle>> tris; //[x (far to bot left)][z (far to bot right)][depth (far to near)] //why tf did I do this

    public TriangleGrid() {
        tris = new PlanarList<>();
    }

    public void updateGrid(World world, int screenW, int screenH, double gridX, double gridY, double triW, double triH, int r, double[] center, boolean up, TextureImporter textureImporter) {
        double centerX = center[0] - center[2];
        double centerY = - center[0] + 2*center[1] - center[2];
        
        for (int i = (int)Math.floor(-gridX/triW - centerX)+rOffsetLookup[Math.floorMod(r,4)][0]; i < (int)Math.ceil((screenW-gridX)/triW - centerX)+rOffsetLookup[Math.floorMod(r,4)][0]; i++) { //left to right
            for (int j = (int)Math.floor(-gridY/triH - centerY)-1+rOffsetLookup[Math.floorMod(r,4)][1]; j < (int)Math.ceil((screenH-gridY)/triH - centerY)+rOffsetLookup[Math.floorMod(r,4)][1]; j++) { //top to bottom
                int x = Math.floorDiv(-i+j+1, 2);
                int z = i + j;
                if (tris.get(x, z) == null) {
                    resetTriangle(world, x, z, r, up, textureImporter);
                }
            }
        }
    }
    
    public void resetTriangle(World world, int x, int z, int r, boolean up, TextureImporter textureImporter) {
        //System.out.println(x+" "+z);
        List<Triangle> temp = new ArrayList<>();
        //temp.add(new Triangle(Math.floorMod(x+z,6), z%2==0, 0));
        
        int upper = (world.getChunkHeight()-1)*3;
        int lower = -2;
        

        for (int depth = up?upper:lower; up?depth >= lower:depth<upper; depth += up?-1:1) {            
            int cubeY = Math.floorDiv(depth+2,3);
            
            int cubeX = x+Math.floorDiv(depth+ (z%2==0?1:0),3);
            int cubeZ = Math.floorDiv(z,2)+Math.floorDiv(depth+ (z%2==0?0:1),3);
            
            
            if (!up) {
                int copypasta = cubeX;
                cubeX = -cubeZ;
                cubeZ = -copypasta;
            }
            
            switch (Math.floorMod(r,4)) {
                case 1 ->                     {
                        int copypasta = cubeX;
                        cubeX = cubeZ;
                        cubeZ = -copypasta;
                    }
                case 2 -> {
                    cubeX = -cubeX;
                    cubeZ = -cubeZ;
                }
                case 3 ->                     {
                        int copypasta = cubeX;
                        cubeX = -cubeZ;
                        cubeZ = copypasta;
                    }
                default -> {
                }
            }
            
            //System.out.print(depth+": "+cubeX+" "+cubeY+" "+cubeZ);
            //if (world.getChunk(Math.floorDiv(cubeX, world.getChunkBreadth()), Math.floorDiv(cubeZ, world.getChunkBreadth())) == null)
            Cube cube = world.getCube(cubeX, cubeY, cubeZ);
            int chunkx = Math.floorDiv(cubeX, world.getChunkBreadth());
            int chunkz = Math.floorDiv(cubeZ, world.getChunkBreadth());
            for (int i = -1; i <= 1; i++) {
                for (int j = -1; j <= 1; j++) {
                    if (world.getChunk(chunkx+i, chunkz+j) == null) {
                        
                        world.setChunk(chunkx+i,chunkz+j,WorldGenerator.newChunk(chunkx+i, chunkz+j));
                        //depth -= Math.floorMod(depth,  world.getChunkBreadth()); //tried to do some optimization with skipping null chunks, but it's more complicated than I thought
                    } 
                }
            }
            if (cube != null) {
                Triangle triangle = cube.getTriangle(
                    Math.floorMod(z, 2)==0? //listen man, it just works
                        2*Math.floorMod(depth, 3):
                        2*Math.floorMod(-(depth+1), 3) + 1
                    , cubeX+cubeY+cubeZ, r, up, world, new int[]{cubeX, cubeY, cubeZ}, textureImporter
                );
                //Triangle triangle = cube.getTriangle((2*Math.floorMod(depth, 3) + Math.floorMod(z, 2))%6, cubeX+cubeY+cubeZ);
                if (triangle != null) {
                    //System.out.println(depth+": "+cubeX+" "+cubeY+" "+cubeZ+" cube id: "+Math.floorMod(depth, 3) + Math.floorMod(z, 2));
                    temp.add(0, triangle);
                    break; //impliment transparent later
                }
            }
            //System.out.println();
        }
        tris.set(x, z, temp);
    }
    
    public void drawTriangleGrid(Graphics2D g2, int screenW, int screenH, double gridX, double gridY, double triW, double triH, int r, double[] center) {
        double centerX = center[0] - center[2];
        double centerY = - center[0] + 2*center[1] - center[2];

        //int debugCount = 0;
        //System.out.println(((int)Math.floor(-gridX/triW - centerX)) + " " + ((int)Math.ceil((screenW-gridX)/triW - centerX)) + " " + ((int)Math.floor(-gridY/triH - centerY)-1) + " " + ((int)Math.ceil((screenH-gridY)/triH - centerY)+1));
        for (int pass = 0; pass < 2; pass++) {
            for (int i = (int)Math.floor(-gridX/triW - centerX)+rOffsetLookup[Math.floorMod(r,4)][0]; i < (int)Math.ceil((screenW-gridX)/triW - centerX)+rOffsetLookup[Math.floorMod(r,4)][0]; i++) { //left to right
                for (int j = (int)Math.floor(-gridY/triH - centerY)-1+rOffsetLookup[Math.floorMod(r,4)][1]; j < (int)Math.ceil((screenH-gridY)/triH - centerY)+rOffsetLookup[Math.floorMod(r,4)][1]; j++) { //top to bottom
                    int x = Math.floorDiv(-i+j+1, 2);
                    int z = i + j;
                    List<Triangle> temp = tris.get(x,z);
                    if (temp != null) {
                        //debug stuff
                        //debugCount++;

                        //magic undocumented math
                        double screenX =  gridX + (
                            centerX
                            + (-x)
                            + Math.floorDiv(z + 1, 2)
                            - rOffsetLookup[Math.floorMod(r,4)][0]
                        ) * triW;
                        double screenY =  gridY + (
                            centerY
                            + (x)
                            + Math.floorDiv(z, 2)
                            - rOffsetLookup[Math.floorMod(r,4)][1]
                        ) * triH;

                        //loop through all triangles there
                        for (int layer = 0; layer < temp.size(); layer++) {
                            if (pass == 0) {
                                //temp.get(layer).drawTriangle(g2, screenX, screenY, triW, triH);
                                temp.get(layer).drawTriangle(g2, screenX, screenY);
                            } else if (pass == 1) {
                                temp.get(layer).drawTriangleEdges(g2, screenX, screenY, triW, triH);
                            }
                        }

                        //debug stuff
                        //g2.setColor(Color.BLACK);
                        //g2.drawString("("+ (x-tris.getOriginI()) +", "+(z-tris.getOriginJ())+")", (int)screenX, (int)screenY+12);
                    }
                }
            }
        }
        //System.out.println(debugCount);
    }
    
    public void drawTriangleGrid(Graphics2D g2, double gridX, double gridY, double triW, double triH, int r, double[] center) {
        List<List<List<Triangle>>> grid = tris.getPlane();
        //ehhh, probably some optimizaton possible here with skipping nulls, but oh well
        //I'll fix it if needed (it shouldn't)/possible (it might not be for me)
        for (int pass = 0; pass < 2; pass++) {
            for (int x = 0; x < grid.size(); x++) {
                for (int z = 0; z < grid.get(x).size(); z++) {
                    List<Triangle> temp = grid.get(x).get(z);
                    if (temp != null) {
                        //magic undocumented math
                        int adjX = x - tris.getOriginI();
                        int adjZ = z - tris.getOriginJ();
                        double screenX =  gridX + (
                            center[0] - center[2]
                            + (-adjX)
                            + Math.floorDiv(adjZ + 1, 2)
                            - rOffsetLookup[Math.floorMod(r,4)][0]
                        ) * triW;
                        double screenY =  gridY + (
                            - center[0] + 2*center[1] - center[2]
                            + (adjX)
                            + Math.floorDiv(adjZ, 2)
                            - rOffsetLookup[Math.floorMod(r,4)][1]
                        ) * triH;

                        //loop through all triangles there
                        for (int layer = 0; layer < temp.size(); layer++) {
                            if (pass == 0) {
                                grid.get(x).get(z).get(layer).drawTriangle(g2, screenX, screenY);
                            } else if (pass == 1) {
                                grid.get(x).get(z).get(layer).drawTriangleEdges(g2, screenX, screenY, triW, triH);
                            }
                        }
                        
                        //debug stuff
                        //g2.setColor(Color.BLACK);
                        //g2.drawString("("+ (x-tris.getOriginI()) +", "+(z-tris.getOriginJ())+")", (int)screenX, (int)screenY+12);
                    }
                }
            }
        }
    }
}
