package nhf.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nhf.entity.Player;
import nhf.world.CollisionSystem;
import nhf.world.Level;
import nhf.combat.AutoTargeting;
import nhf.entity.Bear;
import nhf.entity.Entity;

public class GameWorld {
    private Player player;
    private List<Entity> entities;
    private Level level;
    private CollisionSystem cs;
    private Camera camera;
    private List<Entity> pending;
    private List<Bear> bears;

    public GameWorld() {
        player = new Player(455, 270, 50, 100);
        pending = new ArrayList<>();
        entities = new ArrayList<>();
        entities.add(player);
        level = new Level();
        entities.addAll(level.getFences());
        cs = new CollisionSystem(level);
        camera = new Camera(level);
        camera.snapTo(player.getCenterX(), player.getCenterY());
        bears = new ArrayList<>();
    }

    public void addEntity(Entity e){
        pending.add(e);
    }

    private void flushPending(){
        entities.removeIf(Entity::isRemoved);
        entities.addAll(pending);
        pending.clear();
    }

    public Player getPlayer() {
        return player;
    }

    public List<Entity> getList() {
        //ne lehessen modositani kivulrol
        return Collections.unmodifiableList(entities);
    }

    public Camera getCamera() {
        return camera;
    }

    public Level getLevel() {
        return level;
    }

    public void update(double dt) {
        for (Entity entity : entities) {
            if(entity instanceof Bear b){
                b.setTarget(AutoTargeting.findNearest(b,level.getFences(),b.getClaws().getRange()));
                bears.add(b);
            }
            double lastX = entity.getX();
            double lastY = entity.getY();
            entity.update(dt);
            if (entity.isMovable()) {
                cs.resolve(entity, lastX, lastY, level.getFences());
            }
        }
        player.getSword().update(dt);
        player.setTarget(AutoTargeting.findNearest(player, bears, player.getSword().getRange()));
        boolean success = player.getSword().attack(player.getTarget());
        if(!success){
            player.getTarget().setRemoved(true);
        }
        flushPending();
        camera.update(dt, player.getCenterX(), player.getCenterY());
    }
}
