import java.util.List;
//this entire class exists for the performance optimization of being able to only draw specific chunks
public class World {
    private final PlanarList<Chunk> chunks;
    
    //same dev story as behind breadth and height in Chunk
    private final int chunkBreadth;
    private final int chunkHeight;
    
    public World(int initChunkBreadth, int initChunkHeight) {
        chunkBreadth = initChunkBreadth;
        chunkHeight = initChunkHeight;
        chunks = new PlanarList<>();
    }
    
    public World(List<List<Chunk>> initChunks, int initChunkBreadth, int initChunkHeight, int initOriginX, int initOriginZ) {
        chunkBreadth = initChunkBreadth;
        chunkHeight = initChunkHeight;
        chunks = new PlanarList<>(initChunks, initOriginX, initOriginZ); //could change this to better enforce the chunk breadth and height later, for now just take it on good faith this is correct
    }

    public Chunk getChunk(int x, int z) {
        return chunks.get(x,z);
    }
    
    public void setChunk(int x, int z, Chunk element) { //also taking it on good faith that the element chunk is the correct dimentions
        chunks.set(x, z, element);
    }

    public Cube getCube(int x, int y, int z) {
        Chunk temp = chunks.get(Math.floorDiv(x, chunkBreadth),Math.floorDiv(z, chunkBreadth));
        if (temp == null) {
            return null;
        } else {
            try {
            return temp.getCube(Math.floorMod(x, chunkBreadth), y, Math.floorMod(z, chunkBreadth));
            } catch (ArrayIndexOutOfBoundsException e) {
                return null;
            }
        }
    }

    public Cube getCube(int[] coords) {
        Chunk temp = chunks.get(Math.floorDiv(coords[0], chunkBreadth),Math.floorDiv(coords[2], chunkBreadth));
        if (temp == null) {
            return null;
        } else {
            try {
            return temp.getCube(Math.floorMod(coords[0], chunkBreadth), coords[1], Math.floorMod(coords[2], chunkBreadth));
            } catch (ArrayIndexOutOfBoundsException e) {
                return null;
            }
        }
    }

    public Cube getNotNullCube(int x, int y, int z) {
        Cube temp = getCube(x,y,z);
        return (temp == null) ? new Cube() : temp;
    }
    
    public Cube getNotNullCube(int[] coords) {
        Cube temp = getCube(coords);
        return (temp == null) ? new Cube() : temp;
    }

    public int getChunkBreadth() {
        return chunkBreadth;
    }

    public int getChunkHeight() {
        return chunkHeight;
    }
}
