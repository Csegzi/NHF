package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.ui.Assets;
import nhf.world.Fence;

/**
 * A jegesmedve, a játék ellenséges lénye, amely a kerítéseket és a játékost támadja.
 * <p>
 * A célpontot nem a medve választja, hanem a játékvilág minden képkockában:
 * alapesetben a legközelebbi kerítést, de ha az élő játékos legfeljebb
 * {@link #AGRO_DISTANCE} pixelre van, akkor a játékost. A medve a
 * {@link Creature#moveTowards(double, double, double)} segítségével közelít a
 * célponthoz, hatótávon belül pedig a karmaival sebzi. Ha az életereje elfogy,
 * a játékvilág eltávolítja, és nyers húst dob a helyére.
 */
public class Bear extends Creature implements Damageable {
    /**
     * A medve szélessége pixelben.
     */
    public static final double BEAR_WIDTH = 80;
    /**
     * A medve magassága pixelben.
     */
    public static final double BEAR_HEIGHT = 40;
    /**
     * Az a távolság pixelben, amelyen belül a medve a játékost választja célpontnak a kerítés helyett.
     * <p>
     * A távolság a befoglaló téglalapok közötti rés
     * ({@link Entity#distanceBetween(Entity, Entity)}). A célpontváltást a
     * játékvilág végzi, a medve ezt a konstanst nem használja közvetlenül.
     */
    public static final double AGRO_DISTANCE = 200;

    /**
     * A medve életereje, kezdetben 50 a maximális 50-ből.
     */
    private Health hp;
    /**
     * A medve fegyvere: 5 sebzés, 5 pixel hatótáv és 1 másodperc újratöltési idő.
     */
    private Weapon claws;
    /**
     * Az aktuális célpont, amely felé a medve halad és amelyet támad, vagy {@code null}, ha nincs.
     * <p>
     * A mező típusa {@link Entity}, de a {@link #setTarget} generikus korlátja
     * garantálja, hogy a célpont {@link Damageable} is, ezért az
     * {@link #update(double)} biztonságosan átalakíthatja a támadáshoz.
     */
    private Entity target;

    /**
     * Létrehoz egy medvét a megadott pozícióban.
     * <p>
     * A medve sebessége 60 pixel/másodperc, életereje 50, kezdetben nincs célpontja.
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     */
    public Bear(double x, double y){
        super(x,y,BEAR_WIDTH,BEAR_HEIGHT,60);
        hp = new Health(50,50);
        claws = new Weapon(5, 5, 1);
    }

    /**
     * Visszaadja a medve életerejét.
     * @return a medve életereje
     */
    public Health getHealth(){
        return hp;
    }

    /**
     * Visszaadja a medve karmait, vagyis a támadáshoz használt fegyvert.
     * @return a medve fegyvere
     */
    public Weapon getClaws(){
        return claws;
    }

    /**
     * Visszaadja a medve aktuális célpontját.
     * @return a célpont, vagy {@code null}, ha nincs
     */
    public Entity getTarget(){
        return target;
    }

    /**
     * Beállítja a medve célpontját.
     * @param <T> a célpont típusa, amely egyszerre {@link Entity} és {@link Damageable}, hogy követhető és sebezhető legyen
     * @param f az új célpont, vagy {@code null}, ha a medvének meg kell állnia
     */
    public <T extends Entity&Damageable> void setTarget(T f){
        target = f;
    }

    /**
     * A medve nem szilárd akadály, így más entitások áthaladhatnak rajta.
     * @return mindig {@code false}
     */
    @Override 
    public boolean isSolid(){
        return false;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Csökkenti a karmok újratöltési idejét. Ha nincs célpont, a medve megáll
     * (az irányvektor nullázódik). Ha a célpont hatótávon belül van, a medve
     * megtámadja, és ebben a képkockában nem mozog; egyébként a célpont
     * középpontja felé halad.
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    @Override
    public void update(double dt){
        claws.update(dt);
        if(target==null){
            dirX=0;
            dirY=0;
        }else{
            double dx= target.getCenterX()-this.getCenterX();
            double dy= target.getCenterY()-this.getCenterY();
            if(Entity.distanceBetween(this, target)<=claws.getRange()){
                claws.attack((Damageable)target);
            }else{
                moveTowards(dx, dy, dt);
            }
        }
    }
    /**
     * Kirajzolja a medvét a haladási iránynak megfelelő képpel.
     * <p>
     * Jobbra haladáskor ({@code dirX > 0}) a jobbra néző, minden más esetben, álló
     * helyzetben is, a balra néző képet használja. Ha a kép nem töltődött be, fehér
     * téglalapot rajzol helyette.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    @Override 
    public void render(Graphics2D g){
        if(dirX > 0){
            if(Assets.BEAR==null){
                g.setColor(Color.WHITE);
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.BEAR, (int)x, (int)y,(int)width,(int)height,null);
            }
        }else{
            if(Assets.BEAR_LEFT == null){
                g.setColor(Color.WHITE);
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.BEAR_LEFT, (int)x, (int)y,(int)width,(int)height,null);
            }
        }

    }
}
