package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Weapon;

public class Player extends Entity {
    // sebesseg
    private double v = 200;
    // irany
    private double dirX = 0;
    private double dirY = 0;
    private Bear target;
    private Weapon sword;

    public Player(double x, double y, double w, double h) {
        super(x, y, w, h);
        sword = new Weapon(10, 50, 0.5);
    }

    public double getDirX() {
        return dirX;
    }

    public double getDirY() {
        return dirY;
    }

    public double getV() {
        return v;
    }

    public Weapon getSword(){
        return sword;
    }

    public Bear getTarget(){
        return target;
    }

    public void setTarget(Bear b){
        target=b;
    }

    @Override
    public boolean isMovable() {
        return true;
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    public void setDirection(double dX, double dY) {
        double ilength = Math.sqrt(dX * dX + dY * dY);
        if (ilength != 0) {
            // normalizacio, iranyvektor hosssza 1
            dirX = dX / ilength;
            dirY = dY / ilength;
        } else {
            dirX = 0;
            dirY = 0;
        }

    }

    @Override
    public void update(double dt) {
        x = x + v * dirX * dt;
        y = y + v * dirY * dt;
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Color.BLUE);
        g.fillRect((int) x, (int) y, (int) width, (int) height);
    }
}
