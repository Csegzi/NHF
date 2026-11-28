package nhf.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

import nhf.entity.Player;
import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.station.Machine;
import nhf.upgrade.UpgradeType;
import nhf.upgrade.UpgradeZone;
import nhf.world.CollisionSystem;
import nhf.world.Fence;
import nhf.world.Level;
import nhf.world.Region;
import nhf.world.Spawner;
import nhf.world.Tree;
import nhf.ai.CustomerQueue;
import nhf.combat.AutoTargeting;
import nhf.combat.WeaponLevel;
import nhf.entity.Bear;
import nhf.entity.Customer;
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
    private CustomerQueue customerQueue;
    private List<UpgradeZone> upgradeZones;

    public GameWorld() {
        player = new Player(Level.BASE_WIDTH/2-12.5,Level.BASE_HEIGHT/2-25, 25, 50);
        pending = new ArrayList<>();
        entities = new ArrayList<>();
        entities.add(player);
        level = new Level(1000);
        spawner = new Spawner(level, new Random());
        entities.addAll(level.getObstacles());
        cs = new CollisionSystem(level);
        camera = new Camera(level);
        camera.snapTo(player.getCenterX(), player.getCenterY());
        bears = new ArrayList<>();
        drops = new ArrayList<>();
        customerQueue = new CustomerQueue(level.getCounter());
        upgradeZones = level.getUpgradeZones();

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
            if(entity instanceof Bear b){
                if(b.getDirX()!=0 && b.getX()==lastX){
                    b.setBlockedX(true);
                }else{
                    b.setBlockedX(false);
                }
                if(b.getDirY()!=0 && b.getY()==lastY){
                    b.setBlockedY(true);
                }else{
                    b.setBlockedY(false);
                }
            }
        }
        player.setTarget(AutoTargeting.findNearest(player, bears, player.getSword().getRange()));
        player.getSword().update(dt);
        if(player.getAxe()!=null){
            player.getAxe().update(dt);
            if(player.getTarget() == null){
                player.setTarget(AutoTargeting.findNearest(player,level.getTrees(),player.getAxe().getRange()));
            }
        }
        if(player.getTarget() != null){
            if(player.getTarget() instanceof Bear b){
                player.getSword().attack(b);
                if(b.getHealth().isDead()){
                    player.getTarget().setRemoved(true);
                    addEntity(new ItemDrop(player.getTarget().getCenterX()-ItemDrop.ITEM_WIDTH/2, player.getTarget().getCenterY()-ItemDrop.ITEM_HEIGHT/2, ItemType.RAW_MEAT ));
                }
            }else if(player.getTarget() instanceof Tree t){
                if(player.getAxe() != null){
                    player.getAxe().attack(t);
                    if(t.getHealth().isDead()){
                        addEntity(new ItemDrop(player.getCenterX(), player.getY()+10, ItemType.WOOD));
                    }
                }
            }
        }
        Bear newbear = spawner.update(dt, bears.size(), player);
        if(newbear!=null){
            addEntity(newbear);
        }

        for(Machine machine : level.getMachines()){
            if(machine.getInputZone().Overlaps(player)){
                player.getBackpack().remove(machine.getInputType(), machine.acceptInput(player.getBackpack().count(machine.getInputType())));
            }else if(machine.getOutputZone().Overlaps(player)){
                int threshold = Math.min(player.getBackpack().getCapacity()-player.getBackpack().size(),machine.getOutputCount());
                for(int i = 0;i<threshold;i++){
                    player.getBackpack().add(machine.getOutputType());
                    machine.decreaseOutputCount();
                }
            }
        }
        if(level.getCounter().getSellZone().Overlaps(player) && customerQueue.getDeque().peekFirst() != null){
            ItemType wanted = customerQueue.getDeque().peekFirst().getWanted();
            level.getCounter().addStock(player.getBackpack().count(wanted));
            player.getBackpack().remove(wanted,player.getBackpack().count(wanted));
        }
        if(level.getCounter().getMoneyZone().Overlaps(player)){
            player.addMoney(level.getCounter().takeMoney());
        }
        Customer newCustomer = customerQueue.update(dt);
        if(newCustomer!=null){
            addEntity(newCustomer);
        }

        for(UpgradeZone z : upgradeZones){
            if(z.getZone().Overlaps(player) && !z.isCompleted()){
                z.addPayTimer(dt);
                if(z.getPayTimer() >= z.getPayInterval()){
                    z.addPayTimer(-z.getPayInterval());
                    if(z.getType() != UpgradeType.REPAIR_FENCE){
                        buyUpgrade(z);
                    }else{
                        if(isDamagedFence()){
                            buyUpgrade(z);
                        }
                    }
                }
            }else{
                z.addPayTimer(-z.getPayTimer());
            }
            if(z.isPaid() && !z.isCompleted()){
                switch(z.getType()){
                    case SWORD:{
                        player.setSwordLevel(player.getSwordLevel()+1);
                        WeaponLevel level = player.getSwordList().get(player.getSwordLevel());
                        player.setSword(level.getWeapon());
                        z.reset(level.getPrice(), 0);
                        if(player.getSwordList().indexOf(level) == player.getSwordList().size()-1){
                            z.complete();
                        }
                        break;
                    }
                    case AXE:{
                        player.setAxeLevel(player.getAxeLevel()+1);
                        WeaponLevel level = player.getAxeList().get(player.getAxeLevel());
                        player.setAxe(level.getWeapon());
                        z.reset(level.getPrice(), 0);
                        if(player.getAxeList().indexOf(level) == player.getAxeList().size()-1){
                            z.complete();
                        }
                        break;
                    }
                    case UNLOCK_REGION:{
                        for(Region r : level.getRegions()){
                            if(r.getId().equals(z.getRegionId())){
                                r.setLocked(false);
                                z.complete();
                            }
                        }
                        break;
                    }
                    case REPAIR_FENCE:{
                        for(Fence f : level.getFences()){
                            if(canRebuild(f)){
                                f.getHealth().heal(f.getHealth().getMax());
                            }
                        }
                        z.reset(z.getMoneyCost(), z.getPlankCost());
                    }
                }
            }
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

    private void buyUpgrade(UpgradeZone z){
        if(z.moneyNeeded() != 0){
            if(player.spendMoney(5)){
                z.addMoneyPaid(5);
            }
        }
        if(z.plankNeeded() != 0){
            if(player.getBackpack().remove(ItemType.PLANK, 1)==1){
                z.addPlankPaid(1);
            }
        }
    }

    private boolean isDamagedFence(){
        for(Fence f : level.getFences()){
            if(f.getHealth().getCurrent() != f.getHealth().getMax()){
                return true;
            }
        }
        return false;
    }

    private boolean canRebuild(Fence f){
        for(Bear b : bears){
            if(Entity.isOverlapped(b,f)){
                return false;
            }
        }
        if(Entity.isOverlapped(player, f)){
            return false;
        }
        return true;
    }
}
