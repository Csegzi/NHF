package nhf.world;

import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.entity.Entity;

import java.awt.Color;
import java.awt.Graphics2D;

public class Fence extends Entity implements Damageable {
    private Health hp;
    public Fence(double x, double y, double w, double h) {
        super(x, y, w, h);
        hp = new Health(100, 100);
    }

    @Override 
    public boolean isSolid(){
        return !hp.isDead();
    }

    @Override
    public void update(double dt) {
    }

    public Health getHealth(){
        return hp;
    }

    @Override
    public void render(Graphics2D g) {
        g.setColor(Color.GRAY);
        g.fillRect((int)(x+(width-Health.BAR_WIDTH)/2),(int)y-15 , (int)Health.BAR_WIDTH, (int)Health.BAR_HEIGHT);
        g.setColor(Color.GREEN);
        g.fillRect((int)(x+(width-Health.BAR_WIDTH)/2),(int)y-15, (int)(Health.BAR_WIDTH*hp.getRation()), (int)Health.BAR_HEIGHT);
        if(hp.isDead()){
            g.setColor(new Color(53,47,38));
        }else{
            g.setColor(new Color(110, 35, 18));
        }
        g.fillRect((int) x, (int) y, (int) width, (int) height);
    }
}
