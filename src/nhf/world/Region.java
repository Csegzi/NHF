package nhf.world;

public class Region {
    private String id;
    private double x, y, width, height;
    private boolean locked;

    public Region(String id, double x, double y, double width, double height, boolean locked) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.locked = locked;
    }

    public String getId() {
        return id;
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

    public boolean isLocked() {
        return locked;
    }

    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    public boolean contains(double x, double y) {
        return (x >= this.x && x < this.x + this.width) && (y >= this.y && y < this.y + this.height);
    }
}
