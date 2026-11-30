package nhf.world;

import java.util.List;

import nhf.entity.Entity;

/**
 * Az entitások és az akadályok, valamint a lezárt régiók közötti ütközéskezelés.
 *
 * <p>Az ütközést tengelyenként külön oldja fel, így egy falnak ferdén nekimenő entitás
 * az akadály mentén tovább tud csúszni ahelyett, hogy teljesen megállna. A lezárt
 * ({@link Region#isLocked()}) régiók láthatatlan falként viselkednek, a pálya széle pedig
 * nem hagyható el.
 */
public class CollisionSystem {
    /**
     * A pálya, amelynek régióit és méretét az ütközésfeloldás használja.
     */
    private Level level;

    /**
     * Létrehoz egy ütközéskezelőt a megadott pályához.
     *
     * @param l a pálya, amelynek régióit és határait a feloldás figyelembe veszi
     */
    public CollisionSystem(Level l) {
        level = l;
    }

    /**
     * Az entitás frissítés utáni pozícióját úgy javítja, hogy ne lógjon bele akadályba,
     * lezárt régióba, és ne hagyja el a pályát.
     *
     * <p>Először csak a vízszintes elmozdulást vizsgálja (új x, régi y): ha ez ütközne egy szilárd
     * akadállyal vagy átfedne egy lezárt régióval, az x visszaáll a régi értékre. Ezután a
     * függőleges elmozdulást vizsgálja a már véglegesített x mellett, ugyanígy. Végül mindkét
     * koordinátát a pálya határai közé szorítja. Az eredményt közvetlenül az entitásba írja.
     *
     * @param e a mozgó entitás, amelynek a pozíciója már az új, frissítés utáni pozíció
     * @param lastX az entitás frissítés előtti x koordinátája pixelben
     * @param lastY az entitás frissítés előtti y koordinátája pixelben
     * @param obstacles az akadályok listája; csak a szilárd ({@code isSolid()}) elemek számítanak
     */
    public void resolve(Entity e, double lastX, double lastY, List<? extends Entity> obstacles) {
        double newX = e.getX();
        double newY = e.getY();
        boolean collisionX = collides(newX, lastY,e.getWidth(),e.getHeight(), obstacles);
        if(!collisionX){
            boolean overlaps = false;
            for(Region r : level.getRegions()){
                if(r.isLocked() && Entity.isOverlappedX(newX, e.getWidth(), r.getX(), r.getWidth()) && Entity.isOverlappedY(lastY,e.getHeight(),r.getY(),r.getHeight())){
                    overlaps = true;
                }
            }
            collisionX = overlaps;
        }
        double finalX;
        if (collisionX) {
            finalX = lastX;
        } else {
            finalX = newX;
        }
        boolean collisionY = collides(finalX, newY,e.getWidth(),e.getHeight(), obstacles);
        if(!collisionY){
            boolean overlaps = false;
            for(Region r : level.getRegions()){
                if(r.isLocked() && Entity.isOverlappedX(finalX, e.getWidth(), r.getX(), r.getWidth()) && Entity.isOverlappedY(newY,e.getHeight(),r.getY(),r.getHeight())){
                    overlaps = true;
                }
            }
            collisionY = overlaps;
        }
        double finalY;
        if (collisionY) {
            finalY = lastY;
        } else {
            finalY = newY;
        }
        finalX = Math.min(finalX, level.getWidth() - e.getWidth());
        finalX = Math.max(finalX, 0);
        finalY = Math.min(finalY, level.getHeight() - e.getHeight());
        finalY = Math.max(finalY, 0);
        e.setX(finalX);
        e.setY(finalY);
    }

    /**
     * Megvizsgálja, hogy a megadott téglalap átfed-e valamelyik szilárd akadállyal.
     *
     * <p>A nem szilárd akadályokat (lerombolt kerítés, megépítetlen torony vagy tábortűz)
     * kihagyja, ezért ezek a listában maradhatnak anélkül, hogy a mozgást akadályoznák.
     * Statikus, mert a pályától független, és az elhelyezés ({@link Placement}) is használja.
     *
     * @param x a téglalap bal felső sarkának x koordinátája pixelben
     * @param y a téglalap bal felső sarkának y koordinátája pixelben
     * @param w a téglalap szélessége pixelben
     * @param h a téglalap magassága pixelben
     * @param obstacles a vizsgálandó akadályok listája
     * @return igaz, ha a téglalap legalább egy szilárd akadállyal átfed
     */
    public static boolean collides(double x, double y, double w, double h, List<? extends Entity> obstacles) {
        for (Entity obstacle : obstacles) {
            if(obstacle.isSolid()){
                if (Entity.isOverlappedX(x, w, obstacle.getX(), obstacle.getWidth())
                        && Entity.isOverlappedY(y, h, obstacle.getY(), obstacle.getHeight())) {
                    return true;
                }
            }
        }
        return false;
    }
}
