package nhf.world;

import java.util.List;

import nhf.entity.Entity;

public class CollisionSystem {
    private Level level;

    public CollisionSystem(Level l) {
        level = l;
    }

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
