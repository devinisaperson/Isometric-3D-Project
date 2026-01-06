public class Cube {
    private final int id;
    private final int rotation;

    public Cube() {
        id = 0;
        rotation = 0;
    }

    public Cube(int initId) {
        id = initId;
        rotation = 0;
    }
    
    public Cube(int initId, int initRotation) {
        id = initId;
        rotation = initRotation;
    }
    
    //clone constructor
    public Cube(Cube that) {
        id = that.id;
        rotation = that.rotation;
    }

    public int getId() {
        return id;
    }

    public boolean isSolid() {
        return (id != 0);
    }
    
    public Triangle getTriangle(int part, int depth, int worldr, boolean up, World world, int[] coords, TextureImporter textureImporter) { //part labels triangles from top left, ccw
        //ugh, it's so stupid that cubes only know where they are in this specific function, but idk where to divvy up responsiblities
        if (id == 0) {
            return null;
        } else {
            //return new Triangle(part, Math.floorMod(part,2)==0, depth);

            //this code is so bad lol
            Cube[][] adjs = new Cube[3][2];
            for (int axis = 0; axis < 3; axis++) {
                for (int sign = -1; sign <= 1; sign += 2) {
                    int[] offset = OtherHelper.rotate3DCoords(new int[]{(axis==0?sign:0),(axis==1?sign:0),(axis==2?sign:0)}, -worldr);
                    adjs[axis][Math.max(sign,0)] = world.getNotNullCube(ArrayOperations.arraySum(coords, offset));
                }
            }
            
            Cube[][] diags = new Cube[3][2];
            int[][] idk = {
                {0, 1, -1,},
                {-1, 1, 0},
                {-1, 0, 1},
                {1, 0, -1},
                {1, -1, 0},
                {0, -1, 1}
            };
            for (int i = 0; i < 3; i++) {
                for (int j = 0; j < 2; j++) {
                    idk[i*2+j] = OtherHelper.rotate3DCoords(idk[i*2+j], -worldr);
                    diags[i][j] = world.getNotNullCube(new int[]{coords[0]+idk[i*2+j][0], coords[1]+idk[i*2+j][1], coords[2]+idk[i*2+j][2]});
                }
            }
            
            int tile;
            boolean oriant;
            boolean[] borders;
            if (Math.floorMod(part, 6) == (up?0:2) || Math.floorMod(part, 6) == (up?5:3)) {
                tile = up?4:5;
                oriant = Math.floorMod(part,2)==0;
                //btw all this breaks when you go from up camera to down camera
                //borders = new boolean[]{!adjs[horizs[top][0]][horizs[top][1]].isSolid(), !adjs[horizs[bot][0]][horizs[bot][1]].isSolid(), false}; 
                borders = new boolean[]{!adjs[oriant?2:0][0].isSolid(), !adjs[oriant?0:2][1].isSolid(), false};
                //borders = new boolean[]{false, false, false};
            } else {
                tile = Math.floorMod(Math.floorDiv(part,3)+rotation-worldr,4);
                oriant = Math.floorMod(part,2)==0;
                if (Math.floorMod(part, 6) == (1) || Math.floorMod(part, 6) == (4)) {
                    //borders = new boolean[]{true, true, true};
                    borders = new boolean[]{!adjs[1][1].isSolid(), false, !adjs[oriant?0:2][0].isSolid() || diags[1][oriant?0:1].isSolid()};
                } else {
                    borders = new boolean[]{false, diags[2][oriant?0:1].isSolid(), !adjs[0][1].isSolid() && !adjs[2][1].isSolid()};
                }
            }
            //return new Triangle(tile,oriant,borders,depth);
            //borders = new boolean[]{true,true,true};
            return new Triangle(textureImporter.getTransformedTextures()[id][tile][Math.floorMod(-rotation+worldr,4)][oriant?0:1], oriant, borders);
        }
    }
}
