package nhf.entity;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Weapon;
import nhf.inventory.Backpack;
import nhf.item.ItemDrop;
import nhf.item.ItemType;

public class Player extends Entity {
    // sebesseg
    private double v = 200;
    // irany
    private double dirX = 0;
    private double dirY = 0;
    private Bear target;
    private Weapon sword;
    private Backpack backpack = new Backpack();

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

    public Backpack getBackpack(){
        return backpack;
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
        int offset = 0;
        for(ItemType i : backpack.getItems()){
            if(i == ItemType.RAW_MEAT){
                g.setColor(new Color(255,111,111));
            }else if(i == ItemType.WOOD){
                g.setColor(new Color(186,140,99));
            }
            if(dirX>0){
                ItemDrop.drawMeat(g, x-25, getCenterY()-offset);
            }else{
                ItemDrop.drawMeat(g, x+width+5, getCenterY()-offset);
            }
            offset+=4;
        }
    }
}
