package nhf.world;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;
import nhf.ui.Assets;
import nhf.entity.Bear;
import nhf.combat.Projectile;
import nhf.combat.Weapon;

public class Tower extends Entity{
    private boolean built;
    private Weapon weapon;

    public Tower(double x, double y, double w, double h){
        super(x,y,w,h);
        weapon = new Weapon(5, 100, 0.15);
        built = false;
    }

    public Weapon getWeapon(){
        return weapon;
    }

    public void build(){
        built = true;
    }

    @Override
    public boolean isSolid(){
        return built;
    }

    public void update(double dt){
        if(isSolid()){
            weapon.update(dt);
        }
    }

    public Projectile shoot(Bear target){
        if(!isSolid() || !weapon.tryFire()){
            return null;
        }
        Projectile proj = new Projectile(this.getCenterX()-Projectile.PROJ_WIDTH/2, this.getCenterY()-Projectile.PROJ_HEIGHT/2,weapon.getDamage() , target);
        return proj;
    }

    public void render(Graphics2D g){
        g.setColor(Color.ORANGE);
        if(isSolid()){
            if(Assets.TOWER == null){
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.TOWER, (int)x, (int)y,(int)width,(int)height,null);
            }
        }else{
            g.drawRect((int)x, (int)y, (int)width, (int)height);
        }
    }
}
