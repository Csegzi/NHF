package nhf.entity;

import java.awt.Graphics2D;

/**
 * A játékvilág összes frissíthető és kirajzolható objektumának absztrakt őse.
 * <p>
 * Minden entitás egy tengelyekkel párhuzamos téglalapot foglal el: a pozíció
 * ({@link #x}, {@link #y}) a bal felső sarok, a méret ({@link #width},
 * {@link #height}) pixelben értendő. A játékciklus minden képkockában meghívja
 * az {@link #update(double)}, majd a {@link #render(Graphics2D)} metódust,
 * ezeket a leszármazottak valósítják meg.
 * <p>
 * Az osztály adja a közös átfedés- és távolságszámító statikus segédfüggvényeket
 * is, hogy az ütközéskezelés, a célpontkeresés és a fegyverek hatótávja
 * ugyanazzal a téglalap-alapú geometriával dolgozzon. Az {@link #isSolid()} és
 * az {@link #isMovable()} jelző határozza meg, hogy az entitás akadályként
 * viselkedik-e, illetve hogy mozgása után az ütközéskezelőnek korrigálnia
 * kell-e a pozícióját.
 */
public abstract class Entity {
    // pozicio, bal felso sarok
    /**
     * Az entitás bal felső sarkának x koordinátája pixelben.
     */
    protected double x;
    /**
     * Az entitás bal felső sarkának y koordinátája pixelben.
     */
    protected double y;
    // meret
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
     * Az entitás nem törli magát közvetlenül: csak ezt a jelzőt állítja be (vagy a
     * játéklogika állítja be helyette), a játékvilág pedig a következő frissítéskor
     * kiszűri a jelölt entitásokat a listáiból. Így a bejárás közbeni törlés nem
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
     * @return az x koordináta pixelben
     */
    public double getX() {
        return x;
    }

    /**
     * Visszaadja a bal felső sarok y koordinátáját.
     * @return az y koordináta pixelben
     */
    public double getY() {
        return y;
    }

    /**
     * Visszaadja az entitás szélességét.
     * @return a szélesség pixelben
     */
    public double getWidth() {
        return width;
    }

    /**
     * Visszaadja az entitás magasságát.
     * @return a magasság pixelben
     */
    public double getHeight() {
        return height;
    }

    /**
     * Beállítja a bal felső sarok x koordinátáját.
     * @param x az új x koordináta pixelben
     */
    public void setX(double x) {
        this.x = x;
    }

    /**
     * Beállítja a bal felső sarok y koordinátáját.
     * @param y az új y koordináta pixelben
     */
    public void setY(double y) {
        this.y = y;
    }

    /**
     * Eltávolításra jelöli az entitást, vagy visszavonja a jelölést.
     * @param b {@code true}, ha az entitást el kell távolítani a világból
     */
    public void setRemoved(boolean b){
        removed = b;
    }

    /**
     * Megadja, hogy az entitás el van-e távolításra jelölve.
     * @return {@code true}, ha az entitást a játékvilág a következő frissítéskor eltávolítja
     */
    public boolean isRemoved(){
        return removed;
    }

    /**
     * Megadja, hogy az entitás mozoghat-e.
     * <p>
     * Mozgó entitás esetén a játékvilág minden frissítés után átadja az entitást az
     * ütközéskezelőnek, amely szilárd akadályba ütközéskor visszaállítja a pozícióját.
     * Az alapértelmezés {@code false}, vagyis statikus objektum.
     * @return {@code true}, ha az entitás mozgó, és ütközéskezelést igényel
     */
    public boolean isMovable() {
        return false;
    }
    //atlehet-e rajta menni
    /**
     * Megadja, hogy az entitás szilárd akadály-e, amelyen más entitás nem haladhat át.
     * <p>
     * Az ütközéskezelő csak a szilárd akadályokkal számol. Az alapértelmezés
     * {@code true}; a lények, a játékos és az átjárható objektumok felülírják.
     * @return {@code true}, ha az entitás elzárja a mozgást
     */
    public boolean isSolid(){
        return true;
    }

    /**
     * Visszaadja az entitás középpontjának x koordinátáját.
     * @return a középpont x koordinátája pixelben
     */
    public double getCenterX(){
        return x+width/2;
    }

    /**
     * Visszaadja az entitás középpontjának y koordinátáját.
     * @return a középpont y koordinátája pixelben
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
     * Kirajzolja az entitást a megadott grafikus kontextusra a saját pozíciójában.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    public abstract void render(Graphics2D g);

    /**
     * Megvizsgálja, hogy két entitás befoglaló téglalapja átfedi-e egymást.
     * <p>
     * Az összehasonlítás szigorú, ezért a csak élben érintkező téglalapok nem
     * számítanak átfedőnek.
     * @param e1 az első entitás
     * @param e2 a második entitás
     * @return {@code true}, ha a két téglalap mindkét tengelyen átfedi egymást
     */
    public static boolean isOverlapped(Entity e1, Entity e2) {
        return isOverlappedX(e1.getX(), e1.getWidth(), e2.getX(), e2.getWidth())
                && isOverlappedY(e1.getY(), e1.getHeight(), e2.getY(), e2.getHeight());
    }

    /**
     * Megvizsgálja, hogy két szakasz átfedi-e egymást az x tengelyen.
     * <p>
     * A szakaszok {@code [x1, x1 + w1)} és {@code [x2, x2 + w2)}; a közös végpont
     * nem számít átfedésnek. Az ütközéskezelő tervezett, még nem alkalmazott
     * pozíciókra is használja, ezért nem entitásokat, hanem számokat vár.
     * @param x1 az első szakasz kezdete pixelben
     * @param w1 az első szakasz hossza pixelben
     * @param x2 a második szakasz kezdete pixelben
     * @param w2 a második szakasz hossza pixelben
     * @return {@code true}, ha a két szakasz átfedi egymást
     */
    public static boolean isOverlappedX(double x1, double w1, double x2, double w2) {
        return (x1 < x2 + w2) && (x2 < x1 + w1);
    }

    /**
     * Megvizsgálja, hogy két szakasz átfedi-e egymást az y tengelyen.
     * <p>
     * A szakaszok {@code [y1, y1 + h1)} és {@code [y2, y2 + h2)}; a közös végpont
     * nem számít átfedésnek.
     * @param y1 az első szakasz kezdete pixelben
     * @param h1 az első szakasz hossza pixelben
     * @param y2 a második szakasz kezdete pixelben
     * @param h2 a második szakasz hossza pixelben
     * @return {@code true}, ha a két szakasz átfedi egymást
     */
    public static boolean isOverlappedY(double y1, double h1, double y2, double h2) {
        return (y1 < y2 + h2) && (y2 < y1 + h1);
    }

    /**
     * Kiszámítja két entitás befoglaló téglalapjának legkisebb távolságát pixelben.
     * <p>
     * Nem a középpontok távolságát adja, hanem a két téglalap közötti rés
     * euklideszi hosszát; átfedő vagy érintkező téglalapokra 0. Emiatt a fegyverek
     * hatótávja és a célpontkeresés sugara a szélek közötti résre vonatkozik, így
     * nem függ az entitások méretétől.
     * @param a az egyik entitás
     * @param b a másik entitás
     * @return a téglalapok közötti legkisebb távolság pixelben, legalább 0
     */
    public static double distanceBetween(Entity a, Entity b){
        return Math.sqrt(Math.pow(Entity.xDistanceBetween(a, b),2)+Math.pow(Entity.yDistanceBetween(a, b),2));
    }

    /**
     * Kiszámítja két entitás befoglaló téglalapja közötti vízszintes rést.
     * @param a az egyik entitás
     * @param b a másik entitás
     * @return a vízszintes rés pixelben, vagy 0, ha a téglalapok az x tengelyen átfednek
     */
    public static double xDistanceBetween(Entity a, Entity b){
        return Math.max(0, Math.max(a.x-(b.x+b.width), b.x-(a.x+a.width)));
    }

    /**
     * Kiszámítja két entitás befoglaló téglalapja közötti függőleges rést.
     * @param a az egyik entitás
     * @param b a másik entitás
     * @return a függőleges rés pixelben, vagy 0, ha a téglalapok az y tengelyen átfednek
     */
    public static double yDistanceBetween(Entity a, Entity b){
        return Math.max(0, Math.max(a.y-(b.y+b.height), b.y-(a.y+a.height)));
    }
}
