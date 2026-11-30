package nhf.ui;

import nhf.core.Camera;

/**
 * A képernyőn rögzített helyen megjelenő kezelőfelület-elemek (HUD) méret- és pozícióadatai.
 *
 * <p>Az osztály csak konstansokat tartalmaz, a tényleges rajzolást a
 * {@link GamePanel#paintComponent(java.awt.Graphics)} végzi. Minden érték
 * képpontban értendő, és a {@link Camera#VIEW_WIDTH} × {@link Camera#VIEW_HEIGHT}
 * méretű nézet bal felső sarkához viszonyított képernyőkoordináta, ezért a
 * kamera mozgása nem változtat rajtuk.
 */
public class HUD {
    /** Alapértelmezett konstruktor. Az osztály csak a HUD elemeinek méret- és helykonstansait tartalmazza, ezért nem kell példányosítani. */
    public HUD() {
    }

    /** A játékos életerőcsíkjának szélessége képpontban. */
    public static final double HEALTH_BAR_WIDTH = 200;
    /** A játékos életerőcsíkjának magassága képpontban. */
    public static final double HEALTH_BAR_HEIGHT= 25;
    /** Az életerőcsík bal szélének x koordinátája képpontban, úgy számolva, hogy a csík vízszintesen középen legyen. */
    public static final double HEALTH_BAR_X = Camera.VIEW_WIDTH/2-HEALTH_BAR_WIDTH/2;
    /** Az életerőcsík felső szélének y koordinátája képpontban, úgy számolva, hogy a csík alja 10 képpontra legyen a nézet aljától. */
    public static final double HEALTH_BAR_Y = Camera.VIEW_HEIGHT-HEALTH_BAR_HEIGHT-10;

    /** Az aktuális küldetést (leírás, haladás, hátralévő idő) mutató panel szélessége képpontban. */
    public static final double CHALLANGE_WIDTH = 150;
    /** A küldetéspanel magassága képpontban. */
    public static final double CHALLANGE_HEIGHT = 75;
    /** A küldetéspanel bal szélének x koordinátája képpontban, úgy számolva, hogy a panel 10 képpontra legyen a nézet jobb szélétől. */
    public static final double CHALLANGE_X = Camera.VIEW_WIDTH - CHALLANGE_WIDTH -10;
    /** A küldetéspanel felső szélének y koordinátája képpontban, a nézet tetejétől mérve. */
    public static final double CHALLANGE_Y = 10;
}
