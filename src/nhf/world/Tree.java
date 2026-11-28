package nhf.world;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;
import nhf.combat.Damageable;
import nhf.combat.Health;

public class Tree extends Entity implements Damageable{
    private static final double TREE_WIDTH = 50;
    private static final double TREE_HEIGHT = 50;

    private Health hp;
    private double regrowTime;
    private double regrowTimer;

    public Tree(double x, double y){
        super(x,y,TREE_WIDTH, TREE_HEIGHT);
        hp = new Health(30, 30);
        regrowTime=60;
    }

    public double getRegrowTimer(){
        return regrowTimer;
    }

    public void setRegrowTimer(double time){
        regrowTimer = time;
    }

    @Override
    public boolean isSolid(){
        return true;
    }

    @Override
    public void update(double dt){
        if(hp.isDead()){
            if(regrowTimer>=regrowTime){
                hp.heal(hp.getMax());
                regrowTimer=0;
            }else{
                regrowTimer+=dt;
            }
        }
    }

    @Override
    public void render(Graphics2D g){
        if(hp.isDead()){
            g.setColor(new Color(38,23,15));
            g.fillRect((int)(x+(width/4)), (int)(y+(height/4)), (int)width/2, (int)height/2);
        }else{
            g.setColor(new Color(42,146,25));
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }
    }

    @Override
    public Health getHealth(){
        return hp;
    }
}
