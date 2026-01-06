
public class ArrayOperations {
    /*
     * The lack of doumentation of this method will continue until morale improves.
     */
    public static Object[][] rotate2DArray(Object[][] a, int r) {
        Object[][] b;
        if (r % 2 == 0) {
            b = new Object[a.length][a[0].length];
        } else {
            b = new Object[a[0].length][a.length];
        }
        switch (r % 4) {
            case 0 -> {
                for (int i = 0; i < a.length; i++) {
                    System.arraycopy(a[i], 0, b[i], 0, a[i].length); //if this code is going to be messed up, why not have it be consistantly messed up
                }
            }
            case 1 -> {
                for (int i = 0; i < a.length; i++) {
                    for (int j = 0; j < a[i].length; j++) {
                        b[a[0].length-1-j][i] = a[i][j];
                    }
                }
            }
            case 2 -> {
                for (int i = 0; i < a.length; i++) {
                    for (int j = 0; j < a[i].length; j++) {
                        b[a.length-1-i][a[0].length-1-j] = a[i][j];
                    }
                }
            }
            default -> {
                for (int i = 0; i < a.length; i++) {
                    for (int j = 0; j < a[i].length; j++) {
                        b[j][a.length-1-i] = a[i][j];
                    }
                }
            }
        }
        return b;
    }

    public static int[] arraySum(int[] a, int[]b) {
        int[] c = new int[Math.max(a.length, b.length)];
        for (int i = 0; i < c.length; i++) {
            if (i < a.length) c[i] += a[i];
            if (i < b.length) c[i] += b[i];
        }
        return c;
    }

    public static double[] arraySum(double[] a, double[]b) {
        double[] c = new double[Math.max(a.length, b.length)];
        for (int i = 0; i < c.length; i++) {
            if (i < a.length) c[i] += a[i];
            if (i < b.length) c[i] += b[i];
        }
        return c;
    }
}
