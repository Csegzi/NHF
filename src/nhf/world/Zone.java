package nhf.world;

import nhf.entity.Entity;

/**
 * Téglalap alakú terület a pályán, amelyre belépve valamilyen esemény történik.
 *
 * <p>Nem entitás: nem rajzolódik ki önmagában és nem akadály, csak átfedést lehet vele
 * vizsgálni. Ilyen a gépek be- és kimeneti zónája, a pult zónái és a gyógyító zónák alapja.
 */
public class Zone {
    /**
     * A zóna bal felső sarka és mérete pixelben.
     */
    private double x,y,width,height;

    /**
     * Létrehoz egy zónát.
     *
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a zóna szélessége pixelben
     * @param h a zóna magassága pixelben
     */
    public Zone(double x, double y, double w, double h){
        this.x = x;
        this.y = y;
        width = w;
        height = h;
    }

    /**
     * Visszaadja a zóna bal felső sarkának x koordinátáját.
     *
     * @return az x koordináta pixelben
     */
    public double getX(){
        return x;
    }

    /**
     * Visszaadja a zóna bal felső sarkának y koordinátáját.
     *
     * @return az y koordináta pixelben
     */
    public double getY(){
        return y;
    }

    /**
     * Visszaadja a zóna szélességét.
     *
     * @return a szélesség pixelben
     */
    public double getWidth(){
        return width;
    }

    /**
     * Visszaadja a zóna magasságát.
     *
     * @return a magasság pixelben
     */
    public double getHeight(){
        return height;
    }

    /**
     * Megvizsgálja, hogy az entitás befoglaló téglalapja átfed-e a zónával.
     *
     * <p>Csak a valódi átfedés számít, az éppen érintkező élek nem.
     *
     * @param e a vizsgált entitás
     * @return igaz, ha az entitás és a zóna átfed
     */
    public boolean Overlaps(Entity e){
        boolean xOverlap = Entity.isOverlappedX(e.getX(), e.getWidth(), x, width);
        boolean yOverlap = Entity.isOverlappedY(e.getY(), e.getHeight(), y, height);
        if(xOverlap && yOverlap){
            return true;
        }
        return false;
    }
}
