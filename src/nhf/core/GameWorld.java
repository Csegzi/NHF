package nhf.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import nhf.entity.Player;
import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.station.Machine;
import nhf.world.CollisionSystem;
import nhf.world.Level;
import nhf.world.Spawner;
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
    private List<ItemDrop> drops;
    private Spawner spawner;

    public GameWorld() {
        player = new Player(455, 270, 25, 50);
        pending = new ArrayList<>();
        entities = new ArrayList<>();
        entities.add(player);
        level = new Level();
        spawner = new Spawner(level, new Random());
        entities.addAll(level.getFences());
        entities.addAll(level.getMachines());
        cs = new CollisionSystem(level);
        camera = new Camera(level);
        camera.snapTo(player.getCenterX(), player.getCenterY());
        bears = new ArrayList<>();
        drops = new ArrayList<>();
    }

    public void addEntity(Entity e){
        pending.add(e);
    }

    private void flushPending(){
        entities.removeIf(Entity::isRemoved);
        entities.addAll(pending);
        bears.removeIf(Bear::isRemoved);
        drops.removeIf(ItemDrop::isRemoved);
        for(Entity e : pending){
            if(e instanceof Bear b){
                bears.add(b);
            }else if(e instanceof ItemDrop d){
                drops.add(d);
            }
        }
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
        double diagonal = Math.sqrt(Math.pow(level.getWidth(),2)+Math.pow(level.getHeight(), 2));
        for (Entity entity : entities) {
            if(entity instanceof Bear b){
                b.setTarget(AutoTargeting.findNearest(b,level.getFences(),diagonal));
            }
            double lastX = entity.getX();
            double lastY = entity.getY();
            entity.update(dt);
            if (entity.isMovable()) {
                cs.resolve(entity, lastX, lastY, level.getObstacles());
            }
            if(entity instanceof Machine machine && machine.getInputZone().Overlaps(player)){
                player.getBackpack().remove(machine.getInputType(), machine.acceptInput(player.getBackpack().count(machine.getInputType())));
            }else if(entity instanceof Machine machine && machine.getOutputZone().Overlaps(player)){
                int threshold = Math.min(player.getBackpack().getCapacity()-player.getBackpack().size(),machine.getOutputCount());
                for(int i = 0;i<threshold;i++){
                    player.getBackpack().add(machine.getOutputType());
                    machine.descentOutputCount();
                }
            }
        }
        player.getSword().update(dt);
        player.setTarget(AutoTargeting.findNearest(player, bears, player.getSword().getRange()));
        if(player.getTarget() != null){
            player.getSword().attack(player.getTarget());
            if(player.getTarget().getHealth().isDead()){
                player.getTarget().setRemoved(true);
                addEntity(new ItemDrop(player.getTarget().getCenterX()-ItemDrop.ITEM_WIDTH/2, player.getTarget().getCenterY()-ItemDrop.ITEM_HEIGHT/2, ItemType.RAW_MEAT ));
            }
        }
        Bear newbear = spawner.update(dt, bears.size(), player);
        if(newbear!=null){
            addEntity(newbear);
        }
        for(ItemDrop d : drops){
            if(!d.isRemoved() && Entity.isOverlapped(d, player)){
                if(player.getBackpack().add(d.getType())){
                    d.setRemoved(true);
                }
            }
        }
        flushPending();
        camera.update(dt, player.getCenterX(), player.getCenterY());
    }
}
