package nhf.combat;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Bear;
import nhf.entity.Entity;

/**
 * Célkövető lövedék, amelyet a tornyok lőnek ki a medvékre.
 *
 * <p>A lövedék minden frissítéskor a célpont aktuális középpontja felé halad, így
 * a mozgó medvét is eltalálja. Ha a célpont előbb elpusztul vagy kikerül a
 * világból, a lövedék sebzés nélkül eltűnik. Becsapódáskor egyszer sebez, majd
 * eltávolítja magát.
 */
public class Projectile extends Entity{
    /** A lövedék szélessége pixelben. */
    public static final double PROJ_WIDTH = 8;
    /** A lövedék magassága pixelben. */
    public static final double PROJ_HEIGHT = 8;
    /** A követett medve. */
    private Bear target;
    /** A becsapódáskor okozott sebzés életerőpontban. */
    private double damage;
    /** A lövedék sebessége pixel/másodpercben. */
    private double v = 400;

    /**
     * Létrehoz egy lövedéket, amely a megadott medvét követi.
     *
     * @param x a lövedék bal felső sarkának x koordinátája pixelben
     * @param y a lövedék bal felső sarkának y koordinátája pixelben
     * @param dmg a becsapódáskor okozott sebzés életerőpontban
     * @param t a követendő medve
     */
    public Projectile(double x, double y, double dmg, Bear t){
        super(x,y,PROJ_WIDTH,PROJ_HEIGHT);
        target = t;
        damage = dmg;
    }

    /**
     * Megadja, hogy a lövedék akadály-e; a lövedék nem ütközik semmivel.
     *
     * @return mindig {@code false}
     */
    @Override 
    public boolean isSolid(){
        return false;
    }

    /**
     * A célpont felé mozgatja a lövedéket, vagy becsapódik.
     *
     * <p>Ha a célpont középpontja egy lépésnyi ({@code v * dt}) távolságon belül van,
     * a lövedék sebzi a célpontot és eltávolítja magát. Egyébként a két középpontot
     * összekötő irányban halad {@code v * dt} pixelt.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    public void update(double dt){
        if(target.isRemoved() || target.getHealth().isDead()){
            this.setRemoved(true);
            return;
        }
        double distance = Math.sqrt(Math.pow(target.getCenterX()-this.getCenterX(),2)+Math.pow(target.getCenterY()-this.getCenterY(), 2));
        if(distance<=v*dt){
            target.getHealth().damage(damage);
            this.setRemoved(true);
        }else{
            double dirX = (target.getCenterX()-this.getCenterX())/distance;
            double dirY = (target.getCenterY()-this.getCenterY())/distance;
            y = y+dirY*dt*v;
            x = x+dirX*dt*v;
        }
    }

    /**
     * Kirajzolja a lövedéket fekete körként.
     *
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    public void render(Graphics2D g){
        g.setColor(Color.BLACK);
        g.fillOval((int)x, (int)y, (int)width, (int)height);
    }

}
