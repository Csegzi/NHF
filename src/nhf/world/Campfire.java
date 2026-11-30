package nhf.world;

import java.awt.Color;
import java.awt.Graphics2D;
import nhf.entity.Entity;
import nhf.ui.Assets;

/**
 * A bázison belül megépíthető tábortűz, amely megépítés után gyógyító zónát aktivál.
 *
 * <p>A tábortűz a pálya létrehozásakor már létezik, de megépítetlen állapotban: ilyenkor
 * nem szilárd ({@link #isSolid()} hamis), csak a körvonala látszik, és a hozzá tartozó
 * {@link HealZone} inaktív. A megépítést egy {@code CAMPFIRE_BUILD} típusú fejlesztési
 * zóna váltja ki a {@link #setBuilt()} hívásával. Így nem kell futás közben új
 * entitást a pályához adni, és a mentésből elég egy logikai értéket visszaállítani.
 */
public class Campfire extends Entity{
    /**
     * A tábortűz szélessége pixelben.
     */
    public static final double CAMPFIRE_WIDTH = 50;
    /**
     * A tábortűz magassága pixelben.
     */
    public static final double CAMPFIRE_HEIGHT = 50;
    /**
     * Igaz, ha a tábortűz már meg van építve; ettől függ a szilárdság és a kirajzolás.
     */
    private boolean built;
    /**
     * A tábortűzhöz tartozó gyógyító zóna, amelyet a megépítés aktivál.
     */
    private HealZone healZone;

    /**
     * Létrehoz egy megépítetlen tábortüzet a megadott helyen.
     *
     * <p>A méret mindig {@link #CAMPFIRE_WIDTH} x {@link #CAMPFIRE_HEIGHT} pixel.
     * A kapott gyógyító zónát a konstruktor nem aktiválja, az csak a megépítéskor kapcsol be.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param healZone a tábortűzhöz tartozó gyógyító zóna, amelyet a megépítés aktivál
     */
    public Campfire(double x, double y,HealZone healZone){
        super(x,y,CAMPFIRE_WIDTH,CAMPFIRE_HEIGHT);
        built = false;
        this.healZone = healZone;
    }

    /**
     * Megadja, hogy a tábortűz akadályozza-e a mozgást.
     *
     * <p>Csak a megépített tábortűz szilárd, a megépítetlen helyén szabadon át lehet menni.
     *
     * @return igaz, ha a tábortűz már meg van építve
     */
    @Override 
    public boolean isSolid(){
        return built;
    }

    /**
     * Visszaadja a tábortűzhöz tartozó gyógyító zónát.
     *
     * @return a tábortűz gyógyító zónája
     */
    public HealZone getHealZone(){
        return healZone;
    }

    /**
     * Megépíti a tábortüzet, és aktiválja a hozzá tartozó gyógyító zónát.
     *
     * <p>Az állapot visszafordíthatatlan: nincs olyan metódus, amely lebontaná a tábortüzet.
     */
    public void setBuilt(){
        built = true;
        healZone.setActive(true);
    }

    /**
     * A tábortűznek nincs időfüggő viselkedése, ezért ez a metódus nem csinál semmit.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben (nem használt)
     */
    @Override
    public void update(double dt) {
        //empty
    }

    /**
     * Kirajzolja a tábortüzet az aktuális állapotának megfelelően.
     *
     * <p>Megépített állapotban a {@code CAMPFIRE} képet rajzolja ki, vagy ha az nem töltődött be,
     * egy piros kitöltött téglalapot. Megépítetlen állapotban csak egy piros körvonalat rajzol,
     * amely jelzi a leendő tábortűz helyét.
     *
     * @param g a grafikus környezet, amelyre rajzol
     */
    @Override 
    public void render(Graphics2D g){
        g.setColor(Color.RED);
        if(built){
            if(Assets.CAMPFIRE == null){
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.CAMPFIRE, (int)x, (int)y,(int)width,(int)height,null);
            }
        }else{
            g.drawRect((int)x, (int)y, (int)width, (int)height);
        }
    }
}
