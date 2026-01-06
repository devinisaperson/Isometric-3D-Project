import java.awt.Graphics2D;
import java.awt.event.KeyEvent;

public class Player extends Sprite {
    //fill out later
    double[] veloc = new double[3];
    Shadow shadow = new Shadow();

    public Player() {
        this.veloc = new double[]{0.0,0.0,0.0};
    }

    public Player(double[] coords, double[] veloc) {
        super.setCoords(coords);
        System.arraycopy(veloc, 0, this.veloc, 0, 3);
    }

    public void setVeloc(double[] veloc) {
        this.veloc = veloc;
    }

    public void changeVeloc(double[] dveloc) {
        for (int i = 0; i < 3; i++) {
            veloc[i] += dveloc[i];
        }
    }

    @Override
    public void drawSprite(Graphics2D g2, int screenW, int screenH, double triW, double triH, int r, double[] center) {
        super.drawSprite(g2, screenW, screenH, triW, triH, r, center);
        shadow.drawSprite(g2, screenW, screenH, triW, triH, r, center);
    }

    public void updateSprite(World world, int r) {
        //super.changeCoords(new double[]{0,-0.001,0});
        double[] accel = new double[3];
        accel[1] += -10.0*Time.getDeltaTime();

        veloc[0] = 0;
        //veloc[1] = 0;
        veloc[2] = 0;
        
        /*
        double horiz_dir = Math.atan2(accel[2], accel[0]);
        double horiz_mag = Math.sqrt(Math.pow(accel[0], 2) + Math.pow(accel[2], 2));

        double friction = 0.1;
        if (horiz_mag > friction) {
            accel[0] -= friction*veloc[0]/horiz_mag;
            accel[2] -= friction*veloc[2]/horiz_mag;
        } else {
            accel[0] -= veloc[0];
            accel[2] -= veloc[2];
        }
        */
        
        double[] control = new double[3];
        
        if (InputHandler.heldKeys.contains(KeyEvent.VK_W)) {
            control[0] += -1;
            control[2] += -1;
        }
        if (InputHandler.heldKeys.contains(KeyEvent.VK_S)) {
            control[0] += 1;
            control[2] += 1;
        }
        if (InputHandler.heldKeys.contains(KeyEvent.VK_A)) {
            control[0] += 1;
            control[2] += -1;
        }
        if (InputHandler.heldKeys.contains(KeyEvent.VK_D)) {
            control[0] += -1;
            control[2] += 1;
        }
        if (InputHandler.heldKeys.contains(KeyEvent.VK_Q)) {
            control[1] += Math.sqrt(2);
        }
        if (InputHandler.heldKeys.contains(KeyEvent.VK_E)) {
            control[1] -= Math.sqrt(2);
        }

        double controlMagnatude = Math.sqrt(
            Math.pow(control[0],2) +
            Math.pow(control[1],2) +
            Math.pow(control[2],2)
        );
        
        //apparently, if a divide by zero error happens here
        //it fucks up the code so bad that it throws an error in the 
        //**RENDERING** code
        if (controlMagnatude > 0) {
            control[0] /= controlMagnatude;
            control[1] /= controlMagnatude;
            control[2] /= controlMagnatude;
        }
        
        control = OtherHelper.rotate3DCoords(control, -r);
        double horizSpeed = 10;
        accel[0] += horizSpeed * control[0];
        accel[1] += horizSpeed * control[1];
        accel[2] += horizSpeed * control[2];
        
        
        veloc[0] += accel[0]/2;
        veloc[1] += accel[1]/2;
        veloc[2] += accel[2]/2;
        
        double simulTime = 0.0;
        boolean jumped = false;
        while (simulTime < Time.getDeltaTime()) {
            Cube[][][] surroundCubes = new Cube[2][2][2];
            for (int i = 0; i < 2; i++) {
                for (int j = 0; j < 2; j++) {
                    for (int k = 0; k < 2; k++) {
                        Cube temp = world.getCube(
                            (int) (i == 0 ? Math.ceil(super.getCoords()[0]-1) : Math.floor(super.getCoords()[0])),
                            (int) (j == 0 ? Math.ceil(super.getCoords()[1]-1) : Math.floor(super.getCoords()[1])),
                            (int) (k == 0 ? Math.ceil(super.getCoords()[2]-1) : Math.floor(super.getCoords()[2]))
                        );
                        surroundCubes[i][j][k] = (temp == null) ? new Cube() : temp;
                    }
                }
            }
            if (!jumped && InputHandler.heldKeys.contains(KeyEvent.VK_SPACE)) {
                for (int i = 0; i < 2; i++) {
                    for (int k = 0; k < 2; k++) {
                        if (surroundCubes[i][0][k].isSolid() && !surroundCubes[i][1][k].isSolid()) {
                            veloc[1] = Math.max(veloc[1], 4.8);
                            jumped = true;
                        }
                    }
                }
            }

            //collision for a solid wall
            for (int axis = 0; axis < 3; axis++) {
                int direction;
                if (veloc[axis] != 0) {
                    direction = (veloc[axis]>0 ? 1: 0);
                } else {
                    continue;
                }

                boolean space = false;
                outOfHell: for (int i = 0; i < 2; i++) {
                    if (axis == 0) {
                        i = direction;
                    }
                    for (int j = 0; j < 2; j++) {
                        if (axis == 1) {
                            j = direction;
                        }
                        for (int k = 0; k < 2; k++) {
                            if (axis == 2) {
                                k = direction;
                            }
                            if (!surroundCubes[i][j][k].isSolid()) {
                                space = true;
                                break outOfHell;
                            }
                            if (axis == 2) {
                                break;
                            }
                        }
                        if (axis == 1) {
                            break;
                        }
                    }
                    if (axis == 0) {
                        break;
                    }
                }

                if (!space) {
                    veloc[axis] = 0;
                    accel[axis] = 0;
                }
            }

            int[] next = {veloc[0]<=0 ? 0 : 1, veloc[1]<=0 ? 0 : 1, veloc[2]<=0 ? 0 : 1};
            if (surroundCubes[next[0]][next[1]][next[2]].isSolid()) {
                boolean[] aligned = {
                    Math.floor(super.getCoords()[0]) == Math.ceil(super.getCoords()[0]),
                    Math.floor(super.getCoords()[1]) == Math.ceil(super.getCoords()[1]),
                    Math.floor(super.getCoords()[2]) == Math.ceil(super.getCoords()[2])
                };

                //literal edge case
                for (int i = 0; i < 3; i++) {
                    int j = Math.floorMod(i+1, 3);
                    int k = Math.floorMod(i+2, 3);
                    if (aligned[i] && //lol lmao
                        aligned[j] &&
                        surroundCubes[(k==0)?0:next[0]][(k==1)?0:next[1]][(k==2)?0:next[2]].isSolid() && 
                        surroundCubes[(k==0)?1:next[0]][(k==1)?1:next[1]][(k==2)?1:next[2]].isSolid()) 
                        {
                        if (Math.abs(veloc[i]) < Math.abs(veloc[j])) {
                            veloc[i] = 0;
                            accel[i] = 0;
                        } else if (Math.abs(veloc[i]) > Math.abs(veloc[j])) {
                            veloc[j] = 0;
                            accel[j] = 0;
                        } else {
                            veloc[i] = 0;
                            accel[i] = 0;
                            veloc[j] = 0;
                            accel[j] = 0;
                        }
                    }
                }

                //literal corner case
                if (aligned[0] && aligned[1] && aligned[2]) {
                    if (Math.abs(veloc[0]) == Math.abs(veloc[1]) && Math.abs(veloc[1]) == Math.abs(veloc[2])) {
                        veloc = new double[3];
                    } else {
                        int index = -1;
                        double slowest = 1.0/0.0;
                        for (int i = 0; i < 3; i++) {
                            if (Math.abs(veloc[i]) < slowest) {
                                index = i;
                                slowest = Math.abs(veloc[i]);
                            }
                        }
                        veloc[index] = 0;
                        accel[index] = 0;
                    }
                }
            }

            //for each dimention, find the duration it would take
            //to align with an integer coordinate on the dimention (and possibly collide) 
            double[] times = new double[3];
            for (int i = 0; i < 3; i++) {
                double distance = ((veloc[i] < 0 ? Math.ceil(super.getCoords()[i]-1) : Math.floor(super.getCoords()[i]+1)) - super.getCoords()[i]);
                if (veloc[i] == 0) {
                    times[i] = 1.0/0.0;
                } else {
                    times[i] = distance/veloc[i];
                }
            }
            
            //find the minimum possible time to next collision
            //or just until our dt has run out this frame
            double step = Time.getDeltaTime()-simulTime;
            for (int i = 0; i < 3; i++) {
                if (times[i] < step) {
                    step = times[i];
                }
            }

            //actually move the thing
            super.changeCoords(new double[]{
                veloc[0]*step,
                veloc[1]*step,
                veloc[2]*step
            });

            //congratulations, you've made it to the end of this hellish code
            //how are you feeling? relieved? fufilled?
            //if you're the CPU probably more like a certain man pushing a boulder
            //cause now you get to note down how much time you've simulated
            //and get to do it all again!
            simulTime += step;
        }
        
        veloc[0] += accel[0]/2;
        veloc[1] += accel[1]/2;
        veloc[2] += accel[2]/2;
        
        shadow.updateSprite(world, super.getCoords());
    }
}
