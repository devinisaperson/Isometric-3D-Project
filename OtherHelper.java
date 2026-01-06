public class OtherHelper {
    public static double[] rotateCoords(double x, double y, int r) {
        switch ((int)Math.floorMod(r,4)) {
            default -> {
                return new double[]{x,y};
            }
            case 1 -> {
                return new double[]{-y,x};
            }
            case 2 -> {
                return new double[]{-x,-y};
            }
            case 3 -> {
                return new double[]{y,-x};
            }
        }
    }

    public static double[] rotateCoords(double[] coords, int r) {
        switch ((int)Math.floorMod(r,4)) {
            default -> {
                return new double[]{coords[0],coords[2]};
            }
            case 1 -> {
                return new double[]{-coords[2],coords[0]};
            }
            case 2 -> {
                return new double[]{-coords[0],-coords[2]};
            }
            case 3 -> {
                return new double[]{coords[2],-coords[0]};
            }
        }
    }

    public static double[] rotate3DCoords(double[] coords, int r) {
        switch ((int)Math.floorMod(r,4)) {
            default -> {
                return new double[]{coords[0],coords[1],coords[2]};
            }
            case 1 -> {
                return new double[]{-coords[2],coords[1],coords[0]};
            }
            case 2 -> {
                return new double[]{-coords[0],coords[1],-coords[2]};
            }
            case 3 -> {
                return new double[]{coords[2],coords[1],-coords[0]};
            }
        }
    }

    public static int[] rotate3DCoords(int[] coords, int r) {
        switch ((int)Math.floorMod(r,4)) {
            default -> {
                return new int[]{coords[0],coords[1],coords[2]};
            }
            case 1 -> {
                return new int[]{-coords[2],coords[1],coords[0]};
            }
            case 2 -> {
                return new int[]{-coords[0],coords[1],-coords[2]};
            }
            case 3 -> {
                return new int[]{coords[2],coords[1],-coords[0]};
            }
        }
    }
}
