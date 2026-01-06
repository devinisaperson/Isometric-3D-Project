import java.util.ArrayList;
import java.util.List;

public class PlanarList<T> { //could this be a map?.. Shut up (update this could probably be a subclass...)
    private List<List<T>> plane;
    private int originI;
    private int originJ;
    
    public PlanarList(List<List<T>> initPlane, int initOriginI, int initOriginJ) {
        plane = initPlane;
        originI = initOriginI;
        originJ = initOriginJ;
    }

    public PlanarList(List<List<T>> initPlane) {
        this(initPlane, 0, 0);
    }

    public PlanarList() {
        this(new ArrayList<>());
    }

    public List<List<T>> getPlane() {
        return plane;
    }

    public T get(int indexI, int indexJ) {
        try {
            return plane.get(originI+indexI).get(originJ+indexJ);
        }
        catch (IndexOutOfBoundsException e) {
            return null;
        }
    }

    public void set(int indexI, int indexJ, T element) { //also taking it on good faith that the element chunk is the correct dimentions
        while (originI + indexI < 0) {
            plane.add(0, new ArrayList<>());
            originI++;
        }
        while (originI + indexI >= plane.size()) {
            plane.add(new ArrayList<>());
        }
        while(originJ + indexJ < 0) {
            for (int i = 0; i < plane.size(); i++) {
                plane.get(i).add(0, null);
            }
            originJ++;
        }
        while(originJ + indexJ >= plane.get(originI + indexI).size()) {
            plane.get(originI + indexI).add(null);
        }
        plane.get(originI + indexI).set(originJ + indexJ, element); //noteably does *not* clone the element it's given
    }

    //another instance where being able to create generic arrays would be pretty handy
    
    public Object[][] toArray() {
        int length = plane.size();
        int width = 0;
        for (int i = 0; i < length; i++) {
            width = Math.max(width, (plane.get(i).size()));
        }
        Object[][] a = new Object[length][width];
        for (int i = 0; i < plane.size(); i++) {
            for (int j = 0; j < plane.get(i).size(); j++) {
                a[i][j] = plane.get(i).get(j);
            }
        }
        return a;
    }

    public int getOriginI() {
        return originI;
    }

    public int getOriginJ() {
        return originJ;
    }
}