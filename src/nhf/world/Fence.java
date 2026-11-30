package nhf.world;

import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.entity.Entity;
import nhf.ui.Assets;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * A bázist körülvevő kerítés egy szakasza, amelyet a medvék megrongálhatnak.
 *
 * <p>A lerombolt kerítést nem törli a program a pályáról: a szakasz a listában marad,
 * csak nem szilárd többé ({@link #isSolid()} hamis), és rom képpel jelenik meg. Így egy
 * {@code REPAIR_FENCE} fejlesztéssel az életereje visszatölthető, és a mentés is index
 * szerint tudja visszaállítani az egyes szakaszok életerejét.
 */
public class Fence extends Entity implements Damageable {
    /**
     * A kerítésszakasz életereje; ha elfogy, a szakasz átjárhatóvá válik.
     */
    private Health hp;
    /**
     * Létrehoz egy ép kerítésszakaszt 500 egységnyi életerővel.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a szakasz szélessége pixelben
     * @param h a szakasz magassága pixelben
     */
    public Fence(double x, double y, double w, double h) {
        super(x, y, w, h);
        hp = new Health(500, 500);
    }

    /**
     * Megadja, hogy a kerítésszakasz akadályozza-e a mozgást.
     *
     * @return igaz, amíg a szakasz életereje el nem fogyott
     */
    @Override 
    public boolean isSolid(){
        return !hp.isDead();
    }

    /**
     * A kerítésnek nincs időfüggő viselkedése, ezért ez a metódus nem csinál semmit.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben (nem használt)
     */
    @Override
    public void update(double dt) {
    }

    /**
     * Visszaadja a kerítésszakasz életerejét.
     *
     * @return a szakasz életereje, amelyen keresztül sebezhető és javítható
     */
    public Health getHealth(){
        return hp;
    }

    

    /**
     * Kirajzolja a kerítésszakaszt az állapotának és tájolásának megfelelően.
     *
     * <p>A tájolást a méretből határozza meg: ha a szélesség nagyobb a magasságnál, vízszintes,
     * különben függőleges képet használ. Ép szakasznál a kerítés, lerombolt szakasznál a rom
     * képét rajzolja ki; ha a kép nem töltődött be, színes téglalapot rajzol helyette.
     *
     * @param g a grafikus környezet, amelyre rajzol
     */
    @Override
    public void render(Graphics2D g) {
        if(!hp.isDead()){
            if(width>height){
                if(Assets.FENCE_H == null){
                    g.setColor(new Color(53,47,38));
                    g.fillRect((int) x, (int) y, (int) width, (int) height);
                }else{
                    g.drawImage(Assets.FENCE_H, (int)x, (int)y,(int)width,(int)height,null);
                }
            }else{
                if(Assets.FENCE_V == null){
                    g.setColor(new Color(53,47,38));
                    g.fillRect((int) x, (int) y, (int) width, (int) height);
                }else{
                    g.drawImage(Assets.FENCE_V, (int)x, (int)y,(int)width,(int)height,null);
                }
            }
        }else{
            if(width>height){
                if(Assets.FENCE_RUIN_H == null){
                    g.setColor(new Color(110, 35, 18));
                    g.fillRect((int) x, (int) y, (int) width, (int) height);
                }else{
                    g.drawImage(Assets.FENCE_RUIN_H, (int)x, (int)y,(int)width,(int)height,null);
                }
            }else{
                if(Assets.FENCE_RUIN_V == null){
                    g.setColor(new Color(110, 35, 18));
                    g.fillRect((int) x, (int) y, (int) width, (int) height);
                }else{
                    g.drawImage(Assets.FENCE_RUIN_V, (int)x, (int)y,(int)width,(int)height,null);
                }
            }
        }
    }
}
