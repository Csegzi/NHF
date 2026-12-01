package nhf.entity;

import java.awt.Graphics2D;

/**
 * A világ összes frissíthető és kirajzolható objektumának absztrakt őse.
 * <p>
 * Minden entitás egy téglalapot foglal el: a pozíció a bal felső sarkot adja, a szélesség és magasság pixelben értendő.
 * A ciklus minden képkockában meghívja az update és a render metódust ezeket a leszármazottak valósítják meg.
 * <p>
 * Az osztály adja a közös átfedés- és távolságszámító statikus függvényeket is. 
 * Az isSolid és isMovable jelző határozza meg, hogy az entitás akadályként
 * viselkedik-e, illetve hogy mozgása után az ütközéskezelőnek vizsgálnia
 * kell-e a pozícióját.
 */
public abstract class Entity {
    /**
     * Az entitás bal felső sarkának x koordinátája pixelben.
     */
    protected double x;
    /**
     * Az entitás bal felső sarkának y koordinátája pixelben.
     */
    protected double y;
    /**
     * Az entitás szélessége pixelben.
     */
    protected double width;
    /**
     * Az entitás magassága pixelben.
     */
    protected double height;

    /**
     * Jelzi, hogy az entitást el kell távolítani a világból.
     * <p>
     * A világ a következő frissítéskor kiszűri a jelölt entitásokat a listáiból.
     * Így a bejárás közbeni törlés nem
     * okoz gondot.
     */
    protected boolean removed;

    /**
     * Létrehoz egy entitást a megadott pozícióval és mérettel.
     * <p>
     * Az új entitás nincs eltávolításra jelölve.
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a szélesség pixelben
     * @param h a magasság pixelben
     */
    public Entity(double x, double y, double w, double h) {
        this.x = x;
        this.y = y;
        this.width = w;
        this.height = h;
        removed = false;
    }

    /**
     * Visszaadja a bal felső sarok x koordinátáját.
     * @return az x koordináta
     */
    public double getX() {
        return x;
    }

    /**
     * Visszaadja a bal felső sarok y koordinátáját.
     * @return az y koordináta
     */
    public double getY() {
        return y;
    }

    /**
     * Visszaadja az entitás szélességét.
     * @return a szélesség
     */
    public double getWidth() {
        return width;
    }

    /**
     * Visszaadja az entitás magasságát.
     * @return a magasság
     */
    public double getHeight() {
        return height;
    }

    /**
     * Beállítja a bal felső sarok x koordinátáját.
     * @param x az új x koordináta
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Beállítja a bal felső sarok y koordinátáját.
     * @param y az új y koordináta 
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Eltávolításra jelöli az entitást, vagy visszavonja a jelölést.
     * @param b jelzi, ha az entitást el kell távolítani a világból
     */
    public void setRemoved(boolean b){
        removed = b;
    }

    /**
     * Megadja, hogy az entitás el távolításra van-e jelölve.
     * @return visszaadja, hogy az entitást a világ a következő frissítéskor eltávolítja-e
     */
    public boolean isRemoved(){
        return removed;
    }

    /**
     * Megadja, hogy az entitás mozoghat-e.
     * <p>
     * Mozgó entitás esetén a játékvilág minden frissítés után átadja az entitást az
     * ütközéskezelőnek, amely szilárd akadályba ütközéskor visszaállítja a pozícióját.
     * Alapértelmezetten false.
     * @return true, ha az entitás mozgó, és ütközéskezelést igényel
     */
    public boolean isMovable() {
        return false;
    }
    /**
     * Megadja, hogy az entitás szilárd-e, azaz, hogy át lehet-e rajta menni.
     * <p>
     * Az ütközéskezelő csak a szilárd akadályokkal számol.
     * Alapértelmezetten true a creature-ök, a játékos és az átjárható objektumok felülírják.
     * @return true, ha az entitás szilárd
     */
    public boolean isSolid(){
        return true;
    }

    /**
     * Visszaadja az entitás középpontjának x koordinátáját.
     * @return a középpont x koordinátája
     */
    public double getCenterX(){
        return x+width/2;
    }

    /**
     * Visszaadja az entitás középpontjának y koordinátáját.
     * @return a középpont y koordinátája
     */
    public double getCenterY(){
        return y+height/2;
    }

    /**
     * Frissíti az entitás állapotát egy képkockányi idővel.
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    public abstract void update(double dt);

    /**
     * Kirajzolja az entitást a megadott Graphics2D objektumra a saját pozíciójában.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    public abstract void render(Graphics2D g);

    /**
     * Megvizsgálja, hogy két entitás átfedi-e egymást.
     * <p>
     * @param e1 az első entitás
     * @param e2 a második entitás
     * @return true, ha a két téglalap MINDKÉT tengelyen átfedi egymást
     */
    public static boolean isOverlapped(Entity e1, Entity e2) {
        return isOverlappedX(e1.getX(), e1.getWidth(), e2.getX(), e2.getWidth())
                && isOverlappedY(e1.getY(), e1.getHeight(), e2.getY(), e2.getHeight());
    }

    /**
     * Megvizsgálja, hogy két szakasz átfedi-e egymást az x tengelyen.
     * <p>
     * A közös végpont nem számít átfedésnek. Az ütközéskezelő tervezett, nem alkalmazott pozíciókra is használja.
     * @param x1 az első szakasz kezdete
     * @param w1 az első szakasz hossza
     * @param x2 a második szakasz kezdete
     * @param w2 a második szakasz hossza
     * @return true, ha a két szakasz átfedi egymást
     */
    public static boolean isOverlappedX(double x1, double w1, double x2, double w2) {
        return (x1 < x2 + w2) && (x2 < x1 + w1);
    }

    /**
     * Megvizsgálja, hogy két szakasz átfedi-e egymást az y tengelyen.
     * <p>
     * A közös végpont nem számít átfedésnek.
     * @param y1 az első szakasz kezdete
     * @param h1 az első szakasz hossza
     * @param y2 a második szakasz kezdete
     * @param h2 a második szakasz hossza
     * @return true, ha a két szakasz átfedi egymást
     */
    public static boolean isOverlappedY(double y1, double h1, double y2, double h2) {
        return (y1 < y2 + h2) && (y2 < y1 + h1);
    }

    /**
     * Kiszámítja két entitás legkisebb távolságát.
     * <p>
     * NEM a középpontok távolságát adja, hanem a két téglalap közötti rés hosszát.
     * A fegyverek hatótávja és a célpontkeresés sugara a szélek közötti résre vonatkozik.
     * @param a az egyik entitás
     * @param b a másik entitás
     * @return a téglalapok közötti legkisebb távolság, legalább 0
     */
    public static double distanceBetween(Entity a, Entity b){
        return Math.sqrt(Math.pow(Entity.xDistanceBetween(a, b),2)+Math.pow(Entity.yDistanceBetween(a, b),2));
    }

    /**
     * Kiszámítja két entitás befoglaló téglalapja közötti vízszintes rést.
     * @param a az egyik entitás
     * @param b a másik entitás
     * @return a vízszintes rés, vagy 0, ha a téglalapok az x tengelyen átfednek
     */
    public static double xDistanceBetween(Entity a, Entity b){
        return Math.max(0, Math.max(a.x-(b.x+b.width), b.x-(a.x+a.width)));
    }

    /**
     * Kiszámítja két entitás befoglaló téglalapja közötti függőleges rést.
     * @param a az egyik entitás
     * @param b a másik entitás
     * @return a függőleges rés, vagy 0, ha a téglalapok az y tengelyen átfednek
     */
    public static double yDistanceBetween(Entity a, Entity b){
        return Math.max(0, Math.max(a.y-(b.y+b.height), b.y-(a.y+a.height)));
    }
}
