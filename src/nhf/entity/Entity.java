package nhf.entity;

import java.awt.Graphics2D;

public abstract class Entity {
    // pozicio, bal felso sarok
    protected double x;
    protected double y;
    // meret
    protected double width;
    protected double height;

    protected boolean removed;

    public Entity(double x, double y, double w, double h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
        removed = false;
    }

    public double getX() {
        return x;
    }

    public double getY() {
        return y;
    }

    public double getWidth() {
        return width;
    }

    public double getHeight() {
        return height;
    }

    public void setX(double x) {
        this.x = x;
    }

    public void setY(double y) {
        this.y = y;
    }

    public void setRemoved(boolean b){
        removed = b;
    }

    public boolean isRemoved(){
        return removed;
    }

    public boolean isMovable() {
        return false;
    }
    //atlehet-e rajta menni
    public boolean isSolid(){
        return true;
    }

    public double getCenterX(){
        return x+width/2;
    }

    public double getCenterY(){
        return y+height/2;
    }

    public abstract void update(double dt);

    public abstract void render(Graphics2D g);

    public static boolean isOverlapped(Entity e1, Entity e2) {
        return isOverlappedX(e1.getX(), e1.getWidth(), e2.getX(), e2.getWidth())
                && isOverlappedY(e1.getY(), e1.getHeight(), e2.getY(), e2.getHeight());
    }

    public static boolean isOverlappedX(double x1, double w1, double x2, double w2) {
        return (x1 < x2 + w2) && (x2 < x1 + w1);
    }

    public static boolean isOverlappedY(double y1, double h1, double y2, double h2) {
        return (y1 < y2 + h2) && (y2 < y1 + h1);
    }

    public static double distanceBetween(Entity a, Entity b){
        return Math.sqrt(Math.pow(Entity.xDistanceBetween(a, b),2)+Math.pow(Entity.yDistanceBetween(a, b),2));
    }

    private static double xDistanceBetween(Entity a, Entity b){
        return Math.max(0, Math.max(a.x-(b.x+b.width), b.x-(a.x+a.width)));
    }

    private static double yDistanceBetween(Entity a, Entity b){
        return Math.max(0, Math.max(a.y-(b.y+b.height), b.y-(a.y+a.height)));
    }
}
