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
        boolean collisionX = collides(e, newX, lastY, obstacles);
        double finalX;
        if (collisionX) {
            finalX = lastX;
        } else {
            finalX = newX;
        }
        boolean collisionY = collides(e, finalX, newY, obstacles);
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

    private boolean collides(Entity e, double x, double y, List<? extends Entity> obstacles) {
        for (Entity obstacle : obstacles) {
            if(obstacle.isSolid()){
                if (Entity.isOverlappedX(x, e.getWidth(), obstacle.getX(), obstacle.getWidth())
                        && Entity.isOverlappedY(y, e.getHeight(), obstacle.getY(), obstacle.getHeight())) {
                    return true;
                }
            }
        }
        return false;
    }
}
