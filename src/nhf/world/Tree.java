package nhf.world;

import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;
import nhf.ui.Assets;
import nhf.combat.Damageable;
import nhf.combat.Health;

/**
 * Kivágható fa, amelyből a játékos fát szerez, és amely idővel újranő.
 *
 * <p>A kivágott fa nem tűnik el a pályáról: tönkként a listában marad, továbbra is akadály,
 * és 60 másodperc után teljes életerővel újranő. Így a fák száma és sorrendje állandó, ami
 * lehetővé teszi, hogy a mentés index szerint állítsa vissza az állapotukat.
 */
public class Tree extends Entity implements Damageable{
    /**
     * A fa szélessége pixelben.
     */
    private static final double TREE_WIDTH = 50;
    /**
     * A fa magassága pixelben.
     */
    private static final double TREE_HEIGHT = 50;

    /**
     * A fa életereje; ha elfogy, a fa kivágottnak számít.
     */
    private Health hp;
    /**
     * Az újranövéshez szükséges idő másodpercben.
     */
    private double regrowTime;
    /**
     * A kivágás óta eltelt idő másodpercben; csak kivágott fánál nő.
     */
    private double regrowTimer;

    /**
     * Létrehoz egy ép fát 30 egységnyi életerővel és 60 másodperces újranövési idővel.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     */
    public Tree(double x, double y){
        super(x,y,TREE_WIDTH, TREE_HEIGHT);
        hp = new Health(30, 30);
        regrowTime=60;
    }

    /**
     * Visszaadja a kivágás óta eltelt időt.
     *
     * @return a kivágás óta eltelt idő másodpercben
     */
    public double getRegrowTimer(){
        return regrowTimer;
    }

    /**
     * Beállítja a kivágás óta eltelt időt; a mentés visszaállításakor használt.
     *
     * @param time a kivágás óta eltelt idő másodpercben
     */
    public void setRegrowTimer(double time){
        regrowTimer = time;
    }

    /**
     * Megadja, hogy a fa akadályozza-e a mozgást.
     *
     * <p>A fa mindig szilárd, kivágott (tönk) állapotban is.
     *
     * @return mindig igaz
     */
    @Override
    public boolean isSolid(){
        return true;
    }

    /**
     * Kivágott fánál lépteti az újranövés időzítőjét, és ha letelt, újranöveszti a fát.
     *
     * <p>Újranövéskor az életerő a maximumra töltődik, az időzítő pedig nullázódik.
     * Ép fánál a metódus nem csinál semmit.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    @Override
    public void update(double dt){
        if(hp.isDead()){
            if(regrowTimer>=regrowTime){
                hp.heal(hp.getMax());
                regrowTimer=0;
            }else{
                regrowTimer+=dt;
            }
        }
    }

    /**
     * Kirajzolja a fát vagy a tönkjét az állapotától függően.
     *
     * <p>Ha a kép nem töltődött be, ép fánál zöld, kivágott fánál kisebb barna téglalapot rajzol.
     *
     * @param g a grafikus környezet, amelyre rajzol
     */
    @Override
    public void render(Graphics2D g){
        if(hp.isDead()){
            if(Assets.STUMP == null){
                g.setColor(new Color(38,23,15));
                g.fillRect((int)(x+(width/4)), (int)(y+(height/4)), (int)width/2, (int)height/2);
            }else{
                g.drawImage(Assets.STUMP, (int)x, (int)y,(int)width,(int)height,null);
            }
        }else{
            if(Assets.TREE == null){
                g.setColor(new Color(42,146,25));
                g.fillRect((int)x, (int)y, (int)width, (int)height);
            }else{
                g.drawImage(Assets.TREE, (int)x, (int)y,(int)width,(int)height,null);
            }
        }
    }

    /**
     * Visszaadja a fa életerejét.
     *
     * @return a fa életereje, amelyen keresztül a fejsze sebzi
     */
    @Override
    public Health getHealth(){
        return hp;
    }
}
