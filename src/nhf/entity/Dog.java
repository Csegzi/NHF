package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.combat.Weapon;
import nhf.ui.Assets;

/**
 * A játékos által megvásárolható kutya, amely követi a gazdáját és megtámadja a közeli medvéket.
 * <p>
 * A célpontot a játékvilág állítja be minden képkockában: a játékoshoz
 * legközelebbi, legfeljebb 200 pixelre lévő élő medvét, vagy {@code null}-t.
 * Ha van célpont, a kutya odafut és megharapja; ha nincs, a játékos felé
 * halad, de csak addig, amíg 40 pixelnél közelebb nem ér hozzá. A mozgáshoz a
 * {@link Creature#moveTowards(double, double, double)} akadálykerülését
 * használja.
 */
public class Dog extends Creature {
    /**
     * A kutya szélessége pixelben.
     */
    public static final double DOG_WDITH = 38;
    /**
     * A kutya magassága pixelben.
     */
    public static final double DOG_HEIGHT = 24; 
    /**
     * A kutya harapása: 5 sebzés, 20 pixel hatótáv és 0,65 másodperc újratöltési idő.
     */
    private Weapon bite;
    /**
     * A megtámadandó medve, vagy {@code null}, ha nincs a közelben medve.
     */
    private Bear target;
    /**
     * A gazda, akit a kutya célpont hiányában követ.
     */
    private Player player;

    /**
     * Létrehoz egy kutyát a megadott pozícióban, a megadott gazdához.
     * <p>
     * A kutya sebessége 150 pixel/másodperc, kezdetben nincs célpontja.
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param p a gazda, akit a kutya követ
     */
    public Dog(double x, double y,Player p){
        super(x,y,DOG_WDITH, DOG_HEIGHT,150);  
        bite = new Weapon(5, 20, 0.65);
        target = null;
        player = p;
    }

    /**
     * Visszaadja a kutya aktuális célpontját.
     * @return a megtámadandó medve, vagy {@code null}, ha nincs
     */
    public Bear getTarget(){
        return target;
    }

    /**
     * Beállítja a kutya célpontját.
     * @param t a megtámadandó medve, vagy {@code null}, ha a kutyának a gazdáját kell követnie
     */
    public void setTarget(Bear t){
        target = t;
    }

    /**
     * Visszaadja a kutya gazdáját.
     * @return a játékos, akihez a kutya tartozik
     */
    public Player getPlayer(){
        return player;
    }

    /**
     * A kutya nem szilárd akadály, így más entitások áthaladhatnak rajta.
     * @return mindig {@code false}
     */
    @Override 
    public boolean isSolid(){
        return false;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Csökkenti a harapás újratöltési idejét. Ha a célpont hatótávon belül van, a
     * kutya megharapja, és ebben a képkockában nem mozog. Ha a célpont távolabb
     * van, a középpontja felé fut. Célpont nélkül a játékos felé halad, ha legalább
     * 40 pixelre van tőle, különben nullvektor irányt ad át, vagyis helyben marad.
     * A távolságok a befoglaló téglalapok közötti résre vonatkoznak.
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    @Override
    public void update(double dt){
        double dx=0;
        double dy=0;
        bite.update(dt);
        if(target!=null){
            if(Entity.distanceBetween(this, target)<=bite.getRange()){
                bite.attack(target);
                return;
            }else{
                dx= target.getCenterX()-this.getCenterX();
                dy= target.getCenterY()-this.getCenterY();
            }
        }else{
            if(Entity.distanceBetween(this, player)>=40){
                dx= player.getCenterX()-this.getCenterX();
                dy= player.getCenterY()-this.getCenterY();
            }
        }
        moveTowards(dx, dy, dt);
    }

    /**
     * Kirajzolja a kutyát a saját pozíciójában és méretében.
     * <p>
     * Ha a kép nem töltődött be, rózsaszín téglalapot rajzol helyette.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    public void render(Graphics2D g){
        if(Assets.DOG == null){
            g.setColor(Color.PINK);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.DOG, (int)x, (int)y,(int)width,(int)height,null);
        }
    }
}
