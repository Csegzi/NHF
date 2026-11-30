package nhf.core;

import javax.swing.Timer;

import nhf.input.InputHandler;

/**
 * A játék fő ciklusa, amely rendszeres időközönként frissíti a világot és újrarajzolja a képet.
 *
 * <p>Saját szál helyett {@link Timer}-t használ, ezért minden lépés a Swing
 * eseménykezelő szálán (EDT) fut. Így a játékállapot és a rajzolás ugyanazon
 * a szálon történik, és nincs szükség szinkronizációra. A lépések között
 * eltelt időt a rendszer valós órájából méri, ezért a játék sebessége nem
 * függ attól, hogy az időzítő pontosan milyen gyakran hív.
 */
public class GameLoop {
    /** A ciklust ütemező Swing időzítő, nagyjából 16 ezredmásodpercenként (körülbelül 60 FPS) hív. */
    private Timer timer;
    /** A frissítendő játékvilág, mentés betöltésekor lecserélhető. */
    private GameWorld world;
    /** A minden lépés végén meghívott újrarajzoló művelet. */
    private Runnable repainter;
    /** Az előző lépés időpontja nanomásodpercben, a {@link System#nanoTime()} szerint. */
    private long lastTick; // ns
    /**
     * Egy lépés maximális időtartama másodpercben.
     *
     * <p>Ha két lépés között ennél több idő telik el (például az ablak
     * blokkolása miatt), a lépés csak ekkora időt szimulál, hogy az entitások ne
     * ugorjanak nagyot, és ne menjenek át az akadályokon.
     */
    private double dtThreshold; // s
    /** A bemenetkezelő, amelyből a játékos mozgási iránya minden lépésben kiolvasásra kerül. */
    private InputHandler input;

    /**
     * Létrehozza a játékciklust, de még nem indítja el.
     *
     * @param world a frissítendő játékvilág
     * @param repainter a minden lépés után meghívott újrarajzoló művelet
     * @param input a bemenetkezelő, amely a játékos irányát adja
     */
    public GameLoop(GameWorld world, Runnable repainter, InputHandler input) {
        timer = new Timer(16, e -> tick());
        dtThreshold = 0.05;
        this.repainter = repainter;
        this.world = world;
        this.input = input;
    }

    /**
     * Végrehajt egy lépést: kiszámolja az eltelt időt, frissíti a világot, majd újrarajzol.
     *
     * <p>Az eltelt időt másodpercben számolja, és {@link #dtThreshold}
     * értékre korlátozza. A frissítés előtt a bemenetkezelő aktuális iránya
     * átkerül a játékosra.
     */
    private void tick() {
        long time = System.nanoTime();
        double dt = (time - lastTick) / (double) 1000000000;
        if (dt > dtThreshold) {
            dt = dtThreshold;
        }
        lastTick = time;
        world.getPlayer().setDirection(input.getDirX(), input.getDirY());
        world.update(dt);
        repainter.run();
    }

    /**
     * Elindítja a ciklust.
     *
     * <p>Az időmérést az indítás pillanatától kezdi, hogy az első lépés ne
     * számoljon egy régi időponttól nagy eltelt időt.
     */
    public void start() {
        lastTick = System.nanoTime();
        timer.start();
    }

    /**
     * Leállítja a ciklust, ezután nem történik frissítés és újrarajzolás.
     */
    public void stop() {
        timer.stop();
    }

    /**
     * Megadja, hogy a ciklus éppen fut-e.
     *
     * @return {@code true}, ha az időzítő fut
     */
    public boolean isRunning() {
        return timer.isRunning();
    }

    /**
     * Lecseréli a frissített játékvilágot, például mentés betöltése vagy új játék indítása után.
     *
     * @param gw az új játékvilág
     */
    public void setGameWorld(GameWorld gw){
        world = gw;
    }
}
