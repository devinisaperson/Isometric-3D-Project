public class WorldGenerator
{
    public World newWorld() {
        World result = new World(8,64);
        /*
        for (int chunkx = -15; chunkx <= 15; chunkx++) {
            for (int chunkz = -15; chunkz <= 15; chunkz++) {
                result.setChunk(chunkx,chunkz,newChunk(chunkx, chunkz));
            }
        }
        */
        
        return result;
    }
    
    public static Chunk newChunk(int chunkx, int chunkz) {
        int[][][] chunkSimple = new int[8][64][8];
        
        if ((chunkx == 4 && chunkz == 4)||(chunkx == 4 && chunkz == 6)||(chunkx == 6 && chunkz == 4)||(chunkx == 5 && chunkz == 4)||(chunkx == 0 && chunkz == 0)||(chunkx == 2 && chunkz == 2)) {
            for (int[][] chunkSimple1 : chunkSimple) { //this is stupid, but makes VScode shut the hell up
                for (int y = 0; y < chunkSimple1.length / 2; y++) {
                    for (int z = 0; z < chunkSimple1[y].length; z++) {
                        chunkSimple1[y][z] = (y==(chunkSimple1.length / 2)-1)?2:1;
                    }
                }
            }
            return new Chunk(chunkSimple, 8, 64);
        }
        
        for (int x = 0; x < chunkSimple.length; x++) {
            for (int y = 0; y < chunkSimple[x].length; y++) {
                for (int z = 0; z < chunkSimple[x][y].length; z++) {
                    chunkSimple[x][y][z] =  0.25*Math.cos((chunkx*8+x-chunkz*8-z)*Math.PI/4.4) + 
                                            0.25*Math.sin((chunkx*8+x+chunkz*8+z)*Math.PI/3.6) + 
                                            2*Math.sin((chunkx*8+x)*Math.PI/24) + 2*Math.cos((chunkz*8+z)*Math.PI/30) + 
                                            0.5*Math.sin((chunkx*8+x)*Math.PI/5) + 0.5*Math.cos((chunkz*8+z)*Math.PI/5) + 
                                            1*Math.sin((chunkx*8+x)*Math.PI/8) + 1*Math.cos((chunkz*8+z)*Math.PI/8) + 
                                            1*Math.sin((chunkx*8+x)*Math.PI/14) + 1*Math.cos((chunkz*8+z)*Math.PI/18) + y < 16 ? 1 : 0;
                }
            }
        }
        for (int x = 0; x < chunkSimple.length; x++) {
            for (int z = 0; z < chunkSimple.length; z++) {
                for (int y = chunkSimple[x].length-1; y > 0; y--) {
                    if (chunkSimple[x][y][z] == 1) {
                        chunkSimple[x][y][z] = 2;
                        break;
                    }
                }
            }
        }
        
        
        return new Chunk(chunkSimple, 8, 64);
        
    }
}
