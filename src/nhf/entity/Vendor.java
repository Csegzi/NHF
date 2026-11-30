package nhf.entity;

import nhf.ui.Assets;
import nhf.world.Level;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Az árus, a bázis mellett álló statikus figura, akinél páncélt és kutyát lehet vásárolni.
 * <p>
 * Az árus csak díszlet: nem mozog, nem akadály, és nincs saját logikája. A
 * vásárlást a mellé helyezett fejlesztési zónák intézik (a kutya vásárlása
 * tőle balra, a páncélé tőle jobbra), amelyek az árus pozíciójához igazodnak.
 */
public class Vendor extends Entity {
    /**
     * Létrehozza az árust a bázis jobb szélétől 70 pixelre, a pálya tetején.
     * <p>
     * A pozíció {@code y = 0}, a méret 25 × 50 pixel; mindkettő rögzített érték,
     * mert a pálya elrendezése sem változik.
     */
    public Vendor(){
        super(Level.BASE_X+Level.BASE_WIDTH+70,0,25,50);
    }

    /**
     * Az árus nem szilárd akadály, így a játékos áthaladhat rajta.
     * @return mindig {@code false}
     */
    @Override 
    public boolean isSolid(){
        return false;
    }

    /**
     * Nem csinál semmit, mert az árus statikus, és nincs változó állapota.
     * @param dt az előző frissítés óta eltelt idő másodpercben, itt nincs felhasználva
     */
    @Override 
    public void update(double dt){

    }

    /**
     * Kirajzolja az árust a saját pozíciójában és méretében.
     * <p>
     * Ha a kép nem töltődött be, sárga téglalapot rajzol helyette.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    @Override 
    public void render(Graphics2D g){
        if(Assets.VENDOR == null){
            g.setColor(Color.YELLOW);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.VENDOR, (int)x, (int)y,(int)width,(int)height,null);
        }
    }
}
