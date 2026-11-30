package nhf.world;

/**
 * A pálya egy téglalap alakú régiója, amely lezárt vagy nyitott lehet.
 *
 * <p>Lezárt régióba a mozgó entitások nem léphetnek be (ezt a {@link CollisionSystem} kezeli),
 * és ott medve sem jelenik meg. Egy régiót egy {@code UNLOCK_REGION} típusú fejlesztés nyit
 * meg az azonosítója alapján.
 */
public class Region {
    /**
     * A régió egyedi azonosítója, amelyre a fejlesztési zónák és a mentés hivatkozik.
     */
    private String id;
    /**
     * A régió bal felső sarka és mérete pixelben.
     */
    private double x, y, width, height;
    /**
     * Igaz, ha a régió le van zárva.
     */
    private boolean locked;

    /**
     * Létrehoz egy régiót.
     *
     * @param id a régió egyedi azonosítója
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param width a régió szélessége pixelben
     * @param height a régió magassága pixelben
     * @param locked igaz, ha a régió kezdetben le van zárva
     */
    public Region(String id, double x, double y, double width, double height, boolean locked) {
        this.id = id;
        this.x = x;
        this.y = y;
        this.width = width;
        this.height = height;
        this.locked = locked;
    }

    /**
     * Visszaadja a régió azonosítóját.
     *
     * @return a régió egyedi azonosítója
     */
    public String getId() {
        return id;
    }

    /**
     * Visszaadja a régió bal felső sarkának x koordinátáját.
     *
     * @return az x koordináta pixelben
     */
    public double getX() {
        return x;
    }

    /**
     * Visszaadja a régió bal felső sarkának y koordinátáját.
     *
     * @return az y koordináta pixelben
     */
    public double getY() {
        return y;
    }

    /**
     * Visszaadja a régió szélességét.
     *
     * @return a szélesség pixelben
     */
    public double getWidth() {
        return width;
    }

    /**
     * Visszaadja a régió magasságát.
     *
     * @return a magasság pixelben
     */
    public double getHeight() {
        return height;
    }

    /**
     * Megadja, hogy a régió le van-e zárva.
     *
     * @return igaz, ha a régió le van zárva
     */
    public boolean isLocked() {
        return locked;
    }

    /**
     * Beállítja, hogy a régió le legyen-e zárva.
     *
     * @param locked igaz esetén lezárja, hamis esetén megnyitja a régiót
     */
    public void setLocked(boolean locked) {
        this.locked = locked;
    }

    /**
     * Megvizsgálja, hogy egy pont a régión belül van-e.
     *
     * <p>A bal és a felső él a régióhoz tartozik, a jobb és az alsó él nem, így a szomszédos
     * régiók határán lévő pont pontosan egy régióhoz tartozik.
     *
     * @param x a pont x koordinátája pixelben
     * @param y a pont y koordinátája pixelben
     * @return igaz, ha a pont a régión belül van
     */
    public boolean contains(double x, double y) {
        return (x >= this.x && x < this.x + this.width) && (y >= this.y && y < this.y + this.height);
    }
}
