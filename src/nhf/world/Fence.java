package nhf.world;

import nhf.entity.Entity;

import java.awt.Color;
import java.awt.Graphics2D;

public class Fence extends Entity {
    public Fence(double x, double y, double w, double h) {
        super(x, y, w, h);
    }

    @Override
    public void update(double dt) {
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(new Color(110, 35, 18));
        g.fillRect((int) x, (int) y, (int) width, (int) height);
    }
}
