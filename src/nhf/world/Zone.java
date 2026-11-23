package nhf.world;

import nhf.entity.Entity;

public class Zone {
    private double x,y,width,height;

    public Zone(double x, double y, double w, double h){
        this.x = x;
        this.y = y;
        width = w;
        height = h;
    }

    public double getX(){
        return x;
    }

    public double getY(){
        return y;
    }

    public double getWidth(){
        return width;
    }

    public double getHeight(){
        return height;
    }

    public boolean Overlaps(Entity e){
        boolean xOverlap = Entity.isOverlappedX(e.getX(), e.getWidth(), x, width);
        boolean yOverlap = Entity.isOverlappedY(e.getY(), e.getHeight(), y, height);
        if(xOverlap && yOverlap){
            return true;
        }
        return false;
    }
}
