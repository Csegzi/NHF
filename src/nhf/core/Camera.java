package nhf.core;

import nhf.world.Level;

/**
 * A pálya látható részét meghatározó kamera, amely simán követi a játékost.
 *
 * <p>A kamera pozíciója a látható terület bal felső sarka a világ
 * koordinátarendszerében, pixelben. A pozíciót a kamera mindig a pálya
 * határain belül tartja, így a képernyőn nem látszik a pályán kívüli terület.
 * Ha a pálya valamelyik irányban kisebb a nézetnél, abban az irányban a pályát
 * középre igazítja, ilyenkor a pozíció negatív is lehet.
 */
public class Camera {
    /** A látható terület bal felső sarkának világkoordinátái pixelben. */
    double x, y;
    /** A látható terület szélessége pixelben. */
    public static final double VIEW_WIDTH = 960;
    /** A látható terület magassága pixelben. */
    public static final double VIEW_HEIGHT = 640;
    /**
     * A követés sebességét meghatározó tényező, 1/másodperc mértékegységben.
     *
     * <p>Minden frissítéskor a kamera a céltól mért távolság
     * {@code dt * CAMERA_SPEED} részét teszi meg (legfeljebb a teljes
     * távolságot), ezért a mozgás a cél közelében lelassul, és a kamera nem
     * rángatózik a játékos minden mozdulatára.
     */
    public static final double CAMERA_SPEED = 10;
    /** A pálya szélessége és magassága pixelben, a kamera ezek közé korlátozza a pozícióját. */
    double mapwidth, mapheight;

    /**
     * Létrehoz egy kamerát a megadott pálya méreteihez.
     *
     * <p>A kezdőpozíció a pálya bal felső sarka, a játékosra a
     * {@link #snapTo(double, double)} metódussal lehet azonnal ráállni.
     *
     * @param level a pálya, amelynek szélességét és magasságát a kamera határként használja
     */
    public Camera(Level level) {
        mapwidth = level.getWidth();
        mapheight = level.getHeight();
    }

    /**
     * Azonnal, simítás nélkül a megadott pontra középre állítja a kamerát.
     *
     * <p>A kiszámolt pozíciót ugyanúgy a pálya határai közé korlátozza, mint a
     * {@link #update(double, double, double)}. Új játék indításakor vagy
     * betöltéskor hasznos, hogy a kamera ne a pálya sarkából csússzon át a
     * játékoshoz.
     *
     * @param x a középre állítandó pont x koordinátája a világban, pixelben
     * @param y a középre állítandó pont y koordinátája a világban, pixelben
     */
    public void snapTo(double x, double y){
        double finalX;
        double finalY;
        if(mapwidth < VIEW_WIDTH){
            finalX = (mapwidth - VIEW_WIDTH) / 2;
        }else{
            finalX = x-VIEW_WIDTH/2;
            finalX = Math.min(finalX, mapwidth - VIEW_WIDTH);
            finalX = Math.max(finalX, 0);
        }
        if(mapheight < VIEW_HEIGHT){
            finalY = (mapheight - VIEW_HEIGHT) / 2;
        }else{
            finalY = y-VIEW_HEIGHT/2;
            finalY = Math.min(finalY, mapheight - VIEW_HEIGHT);
            finalY = Math.max(finalY, 0);
        }
        x=finalX;
        y=finalY;
    }

    /**
     * Egy lépéssel közelebb viszi a kamerát ahhoz a pozícióhoz, ahol a cél a nézet közepén van.
     *
     * <p>A kamera a céltól mért távolság {@code dt * CAMERA_SPEED} részét teszi
     * meg (legfeljebb a teljes távolságot), majd a pozíciót a pálya határai közé
     * korlátozza. Ha a pálya kisebb a nézetnél, az adott irányban középre igazít.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     * @param goalX a követett pont, általában a játékos közepének x koordinátája, pixelben
     * @param goalY a követett pont, általában a játékos közepének y koordinátája, pixelben
     */
    public void update(double dt, double goalX, double goalY) {
        double gotoX = goalX - VIEW_WIDTH / 2;
        double gotoY = goalY - VIEW_HEIGHT / 2;
        double finalX;
        double finalY;
        if (mapwidth < VIEW_WIDTH) {
            finalX = (mapwidth - VIEW_WIDTH) / 2;
        } else {
            finalX = x + (gotoX -x) * Math.min(1.0,dt * CAMERA_SPEED);
            finalX = Math.min(finalX, mapwidth - VIEW_WIDTH);
            finalX = Math.max(finalX, 0);
        }
        if (mapheight < VIEW_HEIGHT) {
            finalY = (mapheight - VIEW_HEIGHT) / 2;
        } else {
            finalY = y + (gotoY -y) * Math.min(1.0,dt * CAMERA_SPEED);
            finalY = Math.min(finalY, mapheight - VIEW_HEIGHT);
            finalY = Math.max(finalY, 0);
        }
        x = finalX;
        y = finalY;
    }

    /**
     * Visszaadja a látható terület bal felső sarkának x koordinátáját.
     *
     * @return az x koordináta a világban, pixelben
     */
    public double getX() {
        return x;
    }

    /**
     * Visszaadja a látható terület bal felső sarkának y koordinátáját.
     *
     * @return az y koordináta a világban, pixelben
     */
    public double getY() {
        return y;
    }
}