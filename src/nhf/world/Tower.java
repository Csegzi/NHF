package nhf.world;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;
import nhf.ui.Assets;
import nhf.entity.Bear;
import nhf.combat.Projectile;
import nhf.combat.Weapon;

/**
 * Megépíthető védelmi torony, amely lövedékeket lő a közeli medvékre.
 *
 * <p>A torony a pálya létrehozásakor megépítetlen állapotban már létezik: ilyenkor nem
 * szilárd, nem lő, és csak a körvonala látszik. A megépítést egy {@code TOWER} típusú
 * fejlesztési zóna váltja ki a {@link #build()} hívásával. A megépítettség állapotát az
 * {@link #isSolid()} adja vissza, külön lekérdező metódus nincs.
 */
public class Tower extends Entity{
    /**
     * Igaz, ha a torony már meg van építve.
     */
    private boolean built;
    /**
     * A torony fegyvere, amely a sebzést, a hatótávot és a lövések közötti várakozást határozza meg.
     */
    private Weapon weapon;

    /**
     * Létrehoz egy megépítetlen tornyot.
     *
     * <p>A fegyver sebzése 5, hatótávja 100 pixel, a lövések között 0,15 másodpercet kell várni.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a torony szélessége pixelben
     * @param h a torony magassága pixelben
     */
    public Tower(double x, double y, double w, double h){
        super(x,y,w,h);
        weapon = new Weapon(5, 100, 0.15);
        built = false;
    }

    /**
     * Visszaadja a torony fegyverét.
     *
     * @return a torony fegyvere
     */
    public Weapon getWeapon(){
        return weapon;
    }

    /**
     * Megépíti a tornyot, amely ettől kezdve szilárd és lőhet.
     */
    public void build(){
        built = true;
    }

    /**
     * Megadja, hogy a torony meg van-e építve.
     *
     * <p>A megépített torony egyben akadály is.
     *
     * @return igaz, ha a torony meg van építve
     */
    @Override
    public boolean isSolid(){
        return built;
    }

    /**
     * Csökkenti a fegyver hátralévő várakozási idejét, ha a torony meg van építve.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    public void update(double dt){
        if(isSolid()){
            weapon.update(dt);
        }
    }

    /**
     * Megpróbál egy lövedéket kilőni a megadott medvére.
     *
     * <p>Csak megépített torony lő, és csak akkor, ha a fegyver várakozási ideje letelt; ilyenkor a
     * várakozás újraindul. A lövedék a torony közepéről indul. A hatótávot ez a metódus nem
     * vizsgálja, a célpontot a hívónak kell a hatótávon belül kiválasztania.
     *
     * @param target a megcélzott medve
     * @return az új lövedék, vagy {@code null}, ha a torony nincs megépítve vagy még nem lőhet
     */
    public Projectile shoot(Bear target){
        if(!isSolid() || !weapon.tryFire()){
            return null;
        }
        Projectile proj = new Projectile(this.getCenterX()-Projectile.PROJ_WIDTH/2, this.getCenterY()-Projectile.PROJ_HEIGHT/2,weapon.getDamage() , target);
        return proj;
    }

    /**
     * Kirajzolja a tornyot az állapotának megfelelően.
     *
     * <p>Megépített állapotban a {@code TOWER} képet rajzolja ki, vagy ha az nem töltődött be,
     * egy narancssárga kitöltött téglalapot. Megépítetlen állapotban csak a narancssárga
     * körvonalat rajzolja ki, amely a leendő torony helyét jelzi.
     *
     * @param g a grafikus környezet, amelyre rajzol
     */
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
