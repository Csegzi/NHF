package nhf.core;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Random;

import nhf.entity.Player;
import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.quest.Quest;
import nhf.quest.QuestManager;
import nhf.quest.QuestType;
import nhf.save.SaveData;
import nhf.station.Machine;
import nhf.upgrade.UpgradeType;
import nhf.upgrade.UpgradeZone;
import nhf.world.CollisionSystem;
import nhf.world.Fence;
import nhf.world.HealZone;
import nhf.world.Level;
import nhf.world.Region;
import nhf.world.Spawner;
import nhf.world.Tower;
import nhf.world.Tree;
import nhf.world.Zone;
import nhf.ai.CustomerQueue;
import nhf.combat.ArmorLevel;
import nhf.combat.AutoTargeting;
import nhf.combat.WeaponLevel;
import nhf.entity.Bear;
import nhf.entity.Creature;
import nhf.entity.Customer;
import nhf.entity.Dog;
import nhf.entity.Entity;
import nhf.combat.Projectile;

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
    private long seed;
    private QuestManager questManager;

    public GameWorld(long seed) {
        player = new Player(Level.BASE_X+Level.BASE_WIDTH/2-12.5,Level.BASE_Y+Level.BASE_HEIGHT/2+5, 25, 50);
        pending = new ArrayList<>();
        entities = new ArrayList<>();
        entities.add(player);
        this.seed = seed;
        level = new Level(seed);
        spawner = new Spawner(level, new Random());
        entities.addAll(level.getObstacles());
        cs = new CollisionSystem(level);
        camera = new Camera(level);
        camera.snapTo(player.getCenterX(), player.getCenterY());
        bears = new ArrayList<>();
        drops = new ArrayList<>();
        customerQueue = new CustomerQueue(level.getCounter());
        upgradeZones = level.getUpgradeZones();
        upgradeZones.add(new UpgradeZone(level.getVendor().getX()+level.getVendor().getWidth()+10, 0, UpgradeType.BUY_ARMOR, player.getArmorList().get(player.getArmorLevel()).getPrice(), 0));
        upgradeZones.add(new UpgradeZone(Level.BASE_X+Level.BASE_WIDTH-85, Level.BASE_Y+35, UpgradeType.SWORD, player.getSwordList().get(player.getSwordLevel()).getPrice(), 0));
        upgradeZones.add(new UpgradeZone(Level.BASE_X + Level.BASE_WIDTH-85, Level.BASE_Y+105, UpgradeType.AXE, player.getAxeList().get(player.getAxeLevel()).getPrice(),0));
        questManager = new QuestManager();
        entities.add(level.getVendor());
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

    public List<Bear> getBears(){
        return bears;
    }

    public List<ItemDrop> getItemDrops(){
        return drops;
    }

    public QuestManager getQuestManager(){
        return questManager;
    }

    public void update(double dt) {
        if(player.getDog() != null){
            player.getDog().setTarget(AutoTargeting.findNearest(player, bears, 200));
        }
        double diagonal = Math.sqrt(Math.pow(level.getWidth(),2)+Math.pow(level.getHeight(), 2));
        for (Entity entity : entities) {
            if(entity instanceof Bear b){
                b.setTarget(AutoTargeting.findNearest(b,level.getFences(),diagonal));
                if(Entity.distanceBetween(player, b)<=Bear.AGRO_DISTANCE && !player.getHealth().isDead()){
                    b.setTarget(player);
                }
            }
            double lastX = entity.getX();
            double lastY = entity.getY();
            entity.update(dt);
            if (entity.isMovable()) {
                cs.resolve(entity, lastX, lastY, level.getObstacles());
            }
            if(entity instanceof Creature b){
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
                if(player.getSword().attack(b)){
                    player.onAttack();
                }
            }else if(player.getTarget() instanceof Tree t){
                if(player.getAxe() != null){
                    player.getAxe().attack(t);
                    if(t.getHealth().isDead()){
                        addEntity(new ItemDrop(player.getCenterX(), player.getY()+10, ItemType.WOOD));
                        questManager.onEvent(QuestType.CHOP_TREES);
                    }
                }
            }
        }


        for(Tower t : level.getTowers()){
            if(!t.isSolid()){
                continue;
            }else{
                Bear b = AutoTargeting.findNearest(t, bears, t.getWeapon().getRange());
                if(b != null){
                    Projectile p = t.shoot(b);
                    if(p!=null){
                        addEntity(p);
                    }
                }
            }
        }
        for(Bear b : bears){
            if(b.getHealth().isDead() && !b.isRemoved()){
                killBear(b);
                questManager.onEvent(QuestType.KILL_BEARS);
            }
        }

        if(player.getHealth().isDead()){
            respawnPlayer();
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
        for(int i =0;i<customerQueue.getCounter().getSoldThisFrame();i++){
            questManager.onEvent(QuestType.SELL_MEAT);
        }

        for(UpgradeZone z : upgradeZones){
            if(z.getZone().Overlaps(player) && !z.isCompleted() && z.getRequiredLevel()<=player.getLevel()){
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
                        z.reset(level.getPrice(), 0);
                        if(player.getSwordLevel() == player.getSwordList().size()-1){
                            z.complete();
                        }
                        break;
                    }
                    case AXE:{
                        player.setAxeLevel(player.getAxeLevel()+1);
                        WeaponLevel level = player.getAxeList().get(player.getAxeLevel());
                        player.setAxe(level.getWeapon());
                        z.reset(level.getPrice(), 0);
                        if(player.getAxeLevel() == player.getAxeList().size()-1){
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
                        break;
                    }
                    case TOWER:{
                        Tower t = level.getTowers().get(z.getTowerIndex());
                        if(canRebuild(t)){
                            t.build();
                            z.complete();
                        }
                        break;
                    }
                    case CAMPFIRE_BUILD:{
                        if(canRebuild(level.getCampfire())){
                            level.getCampfire().setBuilt();
                            z.complete();
                        }
                        break;
                    }
                    case BUY_ARMOR:{
                        player.setArmorLevel(player.getArmorLevel()+1);
                        ArmorLevel level = player.getArmorList().get(player.getArmorLevel());
                        z.reset(level.getPrice(), 0);
                        if(player.getArmorLevel() == player.getArmorList().size()-1){
                            z.complete();
                        }
                        break;
                    }
                    case BUY_DOG:{
                        player.setDog(new Dog(player.getX(), player.getY(), player));
                        z.complete();
                        addEntity(player.getDog());
                        break;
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
        for(HealZone z : level.getHealZones()){
            z.heal(dt, player);
        }
        if(questManager.update(dt)){
            player.addLevel();
        }

        flushPending();
        camera.update(dt, player.getCenterX(), player.getCenterY());
    }

    private void killBear(Bear b){
        b.setRemoved(true);
        addEntity(new ItemDrop(b.getCenterX()-ItemDrop.ITEM_WIDTH/2, b.getCenterY()-ItemDrop.ITEM_HEIGHT/2, ItemType.RAW_MEAT ));
    }

    private void respawnPlayer(){
        for(ItemType i : player.getBackpack().getItems()){
            addEntity(new ItemDrop(player.getCenterX(), player.getCenterY(), i));
        }
        player.getBackpack().clear();
        player.setX(Level.BASE_X+Level.BASE_WIDTH/2-12.5);
        player.setY(Level.BASE_Y+Level.BASE_HEIGHT/2+5);
        player.getHealth().setCurrent(player.getHealth().getMax());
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

    private boolean canRebuild(Entity e){
        for(Bear b : bears){
            if(Entity.isOverlapped(b,e)){
                return false;
            }
        }
        if(Entity.isOverlapped(player, e)){
            return false;
        }
        return true;
    }

    public SaveData toSaveData(){
        SaveData data = new SaveData();
        data.seed = this.seed;
        data.x = player.getX();
        data.y = player.getY();
        data.playerMoney = player.getMoney();
        data.swordLevel = player.getSwordLevel();
        data.axeLevel = player.getAxeLevel();
        data.armorLevel = player.getArmorLevel();
        data.backpack = new ArrayList<>();
        for(ItemType i : player.getBackpack().getItems()){
            data.backpack.add(i);
        }
        data.playerhp=player.getHealth().getCurrent();
        data.level = player.getLevel();
        data.fencesHp = new ArrayList<>();
        for(Fence f : level.getFences()){
            data.fencesHp.add(f.getHealth().getCurrent());
        }
        data.treesHp = new ArrayList<>();
        data.regrowTimers = new ArrayList<>();
        for(Tree t : level.getTrees()){
            data.treesHp.add(t.getHealth().getCurrent());
            data.regrowTimers.add(t.getRegrowTimer());
        }
        data.inputCount = new ArrayList<>();
        data.outputCount = new ArrayList<>();
        data.progress = new ArrayList<>();
        for(Machine m : level.getMachines()){
            data.inputCount.add(m.getInputCount());
            data.outputCount.add(m.getOutputCount());
            data.progress.add(m.getProgress());
        }
        data.counterMoney = level.getCounter().getMoney();
        data.stock = level.getCounter().getStock();
        data.isLocked = new HashMap<>();
        for(Region r : level.getRegions()){
            data.isLocked.put(r.getId(), r.isLocked());
        }
        data.moneyCosts = new ArrayList<>();
        data.plankCosts = new ArrayList<>();
        data.moneyPaid = new ArrayList<>();
        data.plankPaid = new ArrayList<>();
        data.completed = new ArrayList<>();
        for(UpgradeZone z : upgradeZones){
            data.moneyCosts.add(z.getMoneyCost());
            data.plankCosts.add(z.getPlankCost());
            data.moneyPaid.add(z.getMoneyPaid());
            data.plankPaid.add(z.getPlankPaid());
            data.completed.add(z.isCompleted());
        }
        data.xBears = new ArrayList<>();
        data.yBears = new ArrayList<>();
        data.hps = new ArrayList<>();
        for(Bear b : bears){
            data.xBears.add(b.getX());
            data.yBears.add(b.getY());
            data.hps.add(b.getHealth().getCurrent());
        }
        data.xItems = new ArrayList<>();
        data.yItems = new ArrayList<>();
        data.itemtypes = new ArrayList<>();
        for(ItemDrop i : drops){
            data.xItems.add(i.getX());
            data.yItems.add(i.getY());
            data.itemtypes.add(i.getType());
        }
        data.towersBuilt = new ArrayList<>();
        for(Tower t : level.getTowers()){
            data.towersBuilt.add(t.isSolid());
        }
        data.campfireBuilt = level.getCampfire().isSolid();
        data.currentIdX = questManager.getCurrentIdx();
        data.currents = new ArrayList<>();
        data.timeLefts = new ArrayList<>();
        data.states = new ArrayList<>();
        for(Quest q : questManager.getQuests()){
            data.currents.add(q.getCurrent());
            data.timeLefts.add(q.getTimeLeft());
            data.states.add(q.getState());
        }
        if(player.getDog()!=null){
            data.dogX=player.getDog().getX();
            data.dogY=player.getDog().getY();
        }else{
            data.dogX = null;
            data.dogY = null;
        }
        return data;
    }

    public static GameWorld fromSaveData(SaveData data){
        GameWorld gw = new GameWorld(data.seed);
        gw.getPlayer().setX(data.x);
        gw.getPlayer().setY(data.y);
        gw.getPlayer().setAxeLevel(data.axeLevel);
        gw.getPlayer().setSwordLevel(data.swordLevel);
        gw.getPlayer().setArmorLevel(data.armorLevel);
        gw.getPlayer().setMoney(data.playerMoney);
        for(ItemType i : data.backpack){
            gw.getPlayer().getBackpack().add(i);
        }
        for(int i =1;i<data.level;i++){
            gw.player.addLevel();
        }
        gw.getPlayer().getHealth().setCurrent(data.playerhp);
        for(int i =0;i<data.fencesHp.size();i++){
            gw.getLevel().getFences().get(i).getHealth().setCurrent(data.fencesHp.get(i));
        }
        for(int i =0;i<data.treesHp.size();i++){
            gw.getLevel().getTrees().get(i).getHealth().setCurrent(data.treesHp.get(i));
            gw.getLevel().getTrees().get(i).setRegrowTimer(data.regrowTimers.get(i));
        }
        for(int i=0;i<data.inputCount.size();i++){
            gw.getLevel().getMachines().get(i).setInputCount(data.inputCount.get(i));
            gw.getLevel().getMachines().get(i).setOutputCount(data.outputCount.get(i));
            gw.getLevel().getMachines().get(i).setProgress(data.progress.get(i));
        }
        gw.getLevel().getCounter().setStock(data.stock);
        gw.getLevel().getCounter().setMoney(data.counterMoney);
        for(int i =0;i<data.isLocked.size();i++){
            gw.getLevel().getRegions().get(i).setLocked(data.isLocked.get(gw.getLevel().getRegions().get(i).getId()));
        }
        for(int i=0;i<data.moneyCosts.size();i++){
            gw.getLevel().getUpgradeZones().get(i).setCost(data.moneyCosts.get(i), data.plankCosts.get(i));
            gw.getLevel().getUpgradeZones().get(i).setPaid(data.moneyPaid.get(i), data.plankPaid.get(i));
            if(data.completed.get(i)){
                gw.getLevel().getUpgradeZones().get(i).complete();
            }
        }
        for(int i =0;i<data.xBears.size();i++){
            Bear b = new Bear(data.xBears.get(i), data.yBears.get(i));
            b.getHealth().setCurrent(data.hps.get(i));
            gw.addEntity(b);
        }
        for(int i =0;i<data.xItems.size();i++){
            gw.addEntity(new ItemDrop(data.xItems.get(i), data.yItems.get(i), data.itemtypes.get(i)));
        }
        if(data.towersBuilt!=null){
            for(int i =0;i<data.towersBuilt.size();i++){
                if(data.towersBuilt.get(i)){
                    gw.getLevel().getTowers().get(i).build();
                }
            }
        }
        if(data.campfireBuilt){
            gw.getLevel().getCampfire().setBuilt();
        }

        gw.getQuestManager().setCurrentIdx(data.currentIdX);
        for(int i =0;i<data.states.size();i++){
            gw.getQuestManager().getQuests().get(i).setCurrent(data.currents.get(i));
            gw.getQuestManager().getQuests().get(i).setTimeLeft(data.timeLefts.get(i));
            gw.getQuestManager().getQuests().get(i).setState(data.states.get(i));
        }

        if(data.dogX != null){
            gw.getPlayer().setDog(new Dog(data.dogX, data.dogY, gw.getPlayer()));
            gw.addEntity(gw.getPlayer().getDog());
        }

        gw.flushPending();
        return gw;
    }
}

