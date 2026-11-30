package nhf.world;

import nhf.entity.Entity;
import nhf.ui.Assets;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Lerombolhatatlan falszakasz a bázison belül.
 *
 * <p>A kerítéssel ellentétben nincs életereje, mindig szilárd.
 */
public class Wall extends Entity {
    /**
     * Létrehoz egy falszakaszt.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a szakasz szélessége pixelben
     * @param h a szakasz magassága pixelben
     */
    public Wall(double x, double y, double w, double h){
        super(x,y,w,h);
    }

    /**
     * Megadja, hogy a fal akadályozza-e a mozgást.
     *
     * @return mindig igaz
     */
    @Override 
    public boolean isSolid(){
        return true;
    }

    /**
     * A falnak nincs időfüggő viselkedése, ezért ez a metódus nem csinál semmit.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben (nem használt)
     */
    @Override
    public void update(double dt){}
    
    /**
     * Kirajzolja a falat a {@code WALL} képpel, vagy ha az nem töltődött be, sötétszürke téglalappal.
     *
     * @param g a grafikus környezet, amelyre rajzol
     */
    @Override
    public void render(Graphics2D g){
        if(Assets.WALL == null){
            g.setColor(Color.DARK_GRAY);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.WALL, (int)x, (int)y,(int)width,(int)height,null);
        }
    }
}
