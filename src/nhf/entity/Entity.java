package nhf.entity;

import java.awt.Graphics2D;

public abstract class Entity {
    // pozicio, bal felso sarok
    protected double x;
    protected double y;
    // meret
    protected double width;
    protected double height;

    public Entity(double x, double y, double w, double h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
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

    public abstract void update(double dt);

    public abstract void render(Graphics2D g);
}
