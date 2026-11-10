package nhf.core;

import nhf.world.Level;

public class Camera {
    double x, y;
    public static final double VIEW_WIDTH = 960;
    public static final double VIEW_HEIGHT = 640;
    public static final double CAMERA_SPEED = 10;
    double mapwidth, mapheight;

    public Camera(Level level) {
        mapwidth = level.getWidth();
        mapheight = level.getHeight();
    }

    public void snapTo(double x, double y){
        double finalX;
        double finalY;
        if(mapwidth < VIEW_WIDTH){
            finalX = (mapwidth - VIEW_WIDTH) / 2;
        }else{
            finalX = x-VIEW_WIDTH/2;
            finalX = Math.min(finalX, mapwidth - VIEW_WIDTH);
            finalX = Math.max(finalX, 0);
        }
        if(mapheight < VIEW_HEIGHT){
            finalY = (mapheight - VIEW_HEIGHT) / 2;
        }else{
            finalY = y-VIEW_HEIGHT/2;
            finalY = Math.min(finalY, mapheight - VIEW_HEIGHT);
            finalY = Math.max(finalY, 0);
        }
        x=finalX;
        y=finalY;
    }

    public void update(double dt, double goalX, double goalY) {
        double gotoX = goalX - VIEW_WIDTH / 2;
        double gotoY = goalY - VIEW_HEIGHT / 2;
        double finalX;
        double finalY;
        if (mapwidth < VIEW_WIDTH) {
            finalX = (mapwidth - VIEW_WIDTH) / 2;
        } else {
            finalX = x + (gotoX -x) * Math.min(1.0,dt * CAMERA_SPEED);
            finalX = Math.min(finalX, mapwidth - VIEW_WIDTH);
            finalX = Math.max(finalX, 0);
        }
        if (mapheight < VIEW_HEIGHT) {
            finalY = (mapheight - VIEW_HEIGHT) / 2;
        } else {
            finalY = y + (gotoY -y) * Math.min(1.0,dt * CAMERA_SPEED);
            finalY = Math.min(finalY, mapheight - VIEW_HEIGHT);
            finalY = Math.max(finalY, 0);
        }
        x = finalX;
        y = finalY;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }
}