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

/**
 * A játékvilág teljes állapota és a képkockánkénti játéklogika.
 *
 * <p>Ez az osztály fogja össze a játékost, a pályát ({@link Level}), a
 * medvéket, a földön heverő tárgyakat, a vásárlókat, a fejlesztési zónákat és
 * a küldetéseket. Az {@link #update(double)} metódus egy képkocka alatt
 * végrehajtja az összes interakciót: mozgást és ütközést, célzást és harcot,
 * a gépek kiszolgálását, az eladást, a fejlesztések vásárlását és a tárgyak
 * felvételét.
 *
 * <p>Új entitások nem közvetlenül kerülnek a listákba, hanem egy várakozó
 * listába ({@link #addEntity(Entity)}), és csak a képkocka végén, a
 * {@link #flushPending()} hívásakor kerülnek be. Az eltávolítandó entitások
 * hasonlóan csak megjelölést kapnak, és szintén ekkor törlődnek. Erre azért
 * van szükség, mert a frissítés közben a listákon iterálunk, és az iteráció
 * közbeni módosítás {@code ConcurrentModificationException}-t okozna.
 *
 * <p>A pálya statikus elemei (kerítések, tornyok, fák, tábortűz) sosem
 * törlődnek a listákból. A lerombolt kerítések és a még fel nem épített
 * tornyok, tábortűz a listában maradnak, csak az {@code isSolid()} metódusuk
 * ad {@code false} értéket, így az ütközésvizsgálat átengedi rajtuk az
 * entitásokat, és később ugyanaz az objektum újraépíthető. A kivágott fa
 * tönkként marad a listában, és idővel újranő.
 */
public class GameWorld {
    /** A játékos által irányított karakter. */
    private Player player;
    /**
     * Az összes entitás, amelyet a világ minden képkockában frissít.
     *
     * <p>Tartalmazza a játékost, a pálya akadályait, az árust, a medvéket, a
     * földön lévő tárgyakat, a lövedékeket, a vásárlókat és a kutyát. Csak a
     * {@link #flushPending()} módosítja, iteráció közben soha.
     */
    private List<Entity> entities;
    /** A pálya, amely a statikus elemeket (kerítések, gépek, fák, tornyok, régiók) tartalmazza. */
    private Level level;
    /** Az ütközéskezelő, amely a mozgó entitásokat visszatolja az akadályokból. */
    private CollisionSystem cs;
    /** A játékost követő kamera. */
    private Camera camera;
    /**
     * Az aktuális képkockában létrehozott, még fel nem vett entitások.
     *
     * <p>A frissítés közben keletkező entitások (medvék, tárgyak, lövedékek,
     * vásárlók) ide kerülnek, és csak a {@link #flushPending()} teszi át őket a
     * valódi listákba, így nem módosul az a lista, amelyen éppen iterálunk.
     */
    private List<Entity> pending;
    /**
     * Az élő medvék külön, típusos listája.
     *
     * <p>Ugyanezek az objektumok az {@link #entities} listában is szerepelnek,
     * a külön lista a célkereséshez és a spawnoláshoz kell, hogy ne kelljen
     * minden alkalommal típus szerint szűrni. A {@link #flushPending()} tartja
     * szinkronban.
     */
    private List<Bear> bears;
    /** A földön heverő, felvehető tárgyak külön, típusos listája, amelyet a {@link #flushPending()} tart szinkronban. */
    private List<ItemDrop> drops;
    /** A medvék időzített létrehozásáért felelős objektum. */
    private Spawner spawner;
    /** A pult előtt sorban álló vásárlók kezelője. */
    private CustomerQueue customerQueue;
    /**
     * Az összes fejlesztési zóna, ahol a játékos pénzzel vagy deszkával fizethet.
     *
     * <p>Ez ugyanaz a listaobjektum, amelyet a {@link Level#getUpgradeZones()}
     * ad vissza, a konstruktor ebbe veszi fel a páncél, a kard és a fejsze
     * zónáját is. A mentés a zónák sorrendje alapján párosítja az adatokat,
     * ezért a sorrend nem változhat.
     */
    private List<UpgradeZone> upgradeZones;
    /**
     * A pálya generálásához használt mag.
     *
     * <p>A mentés csak ezt tárolja a pálya elrendezéséből. Ugyanazzal a maggal a
     * {@link Level} ugyanoda helyezi a fákat, így betöltéskor a fák
     * újragenerálhatók, és csak az állapotukat kell visszaállítani.
     */
    private long seed;
    /** A küldetések előrehaladását követő kezelő. */
    private QuestManager questManager;

    /**
     * Létrehoz egy új, kezdőállapotú játékvilágot a megadott maggal generált pályán.
     *
     * <p>A játékos a bázis közepén kezd, a kamera azonnal rá áll. A pálya
     * akadályai és az árus bekerülnek az entitások közé, és a konstruktor
     * létrehozza a páncél, a kard és a fejsze fejlesztési zónáját a játékos
     * aktuális szintjének árával. A medvék spawnolása nem a magból, hanem egy
     * új, véletlen {@link Random} példányból dolgozik, ezért az nem
     * reprodukálható.
     *
     * @param seed a pálya generálásához használt mag
     */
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

    /**
     * Felvesz egy entitást a világba a képkocka végén.
     *
     * <p>Az entitás először a várakozó listába kerül, és csak a következő
     * {@link #flushPending()} híváskor válik a világ részévé. Így a metódus
     * biztonságosan hívható a frissítés közben is, az entitások bejárása alatt.
     *
     * @param e a felveendő entitás
     */
    public void addEntity(Entity e){
        pending.add(e);
    }

    /**
     * Végrehajtja a képkocka alatt összegyűlt hozzáadásokat és törléseket.
     *
     * <p>Kitörli a listákból az eltávolításra megjelölt entitásokat, majd
     * felveszi a várakozó entitásokat. A medvék és a tárgyak a típusos
     * listákba is bekerülnek. Az {@link #update(double)} végén fut, amikor
     * már egyik listán sem iterálunk.
     */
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

    /**
     * Visszaadja a játékost.
     *
     * @return a játékos karaktere
     */
    public Player getPlayer() {
        return player;
    }

    /**
     * Visszaadja a világ összes entitását csak olvasható nézetként.
     *
     * <p>A nézet nem módosítható, hogy kívülről ne lehessen megkerülni az
     * {@link #addEntity(Entity)} késleltetett hozzáadását.
     *
     * @return az entitások nem módosítható listája
     */
    public List<Entity> getList() {
        //ne lehessen modositani kivulrol
        return Collections.unmodifiableList(entities);
    }

    /**
     * Visszaadja a kamerát.
     *
     * @return a játékost követő kamera
     */
    public Camera getCamera() {
        return camera;
    }

    /**
     * Visszaadja a pályát.
     *
     * @return a világ pályája
     */
    public Level getLevel() {
        return level;
    }

    /**
     * Visszaadja a medvék listáját.
     *
     * @return a medvék belső, módosítható listája (nem másolat)
     */
    public List<Bear> getBears(){
        return bears;
    }

    /**
     * Visszaadja a földön heverő tárgyak listáját.
     *
     * @return a tárgyak belső, módosítható listája (nem másolat)
     */
    public List<ItemDrop> getItemDrops(){
        return drops;
    }

    /**
     * Visszaadja a küldetéskezelőt.
     *
     * @return a küldetéskezelő
     */
    public QuestManager getQuestManager(){
        return questManager;
    }

    /**
     * Egy képkockányi idővel előrébb lépteti a játékvilágot.
     *
     * <p>A lépések sorrendje:
     * <ol>
     * <li>A kutya a 200 pixelen belüli legközelebbi medvét célozza. Minden
     * medve alapból a legközelebbi kerítést célozza, de ha az élő játékos
     * {@link Bear#AGRO_DISTANCE} távolságon belül van, akkor őt.</li>
     * <li>Minden entitás frissül. A mozgó entitásokat az ütközéskezelő
     * visszatolja az akadályokból. Ha egy lény mozogni próbált, de a pozíciója
     * nem változott, akadályozottnak jelöljük az adott tengelyen.</li>
     * <li>A játékos a kard hatótávján belüli legközelebbi medvét támadja.
     * Ha ilyen nincs, és van fejszéje, a hatótávon belüli legközelebbi fát
     * vágja. Kivágott fa után fa tárgy esik le.</li>
     * <li>A felépített tornyok a hatótávjukon belüli legközelebbi medvére lőnek.</li>
     * <li>A meghalt medvék helyén nyers hús esik le. A meghalt játékos újraéled.</li>
     * <li>A spawner szükség esetén új medvét hoz létre.</li>
     * <li>A gép bemeneti zónájában a játékos leadja a megfelelő tárgyakat, a
     * kimeneti zónában annyi kész terméket vesz fel, amennyi a hátizsákjába fér.</li>
     * <li>A pult eladási zónájában a játékos leadja az összes olyan tárgyát,
     * amit a sor első vásárlója kér. A pénzzónában felveszi a pultban gyűlt
     * pénzt. A vásárlósor frissül.</li>
     * <li>Ha a játékos egy fejlesztési zónában áll, és eléri a szükséges szintet,
     * a zóna fizetési időzítője nő, és minden fizetési intervallum után egy
     * részletet fizet. Kerítésjavításnál csak akkor, ha van sérült kerítés.
     * A zónából kilépve az időzítő lenullázódik. A teljesen kifizetett zóna
     * hatása (fegyver- vagy páncélszint, régió feloldása, javítás, építés,
     * kutya) azonnal érvényesül.</li>
     * <li>A játékos felveszi az érintett tárgyakat, ha van hely a hátizsákjában,
     * a gyógyító zónák gyógyítják, és a küldetések frissülnek. Teljesített
     * küldetésért a játékos szintet lép.</li>
     * <li>Végül a {@link #flushPending()} végrehajtja a képkocka alatt
     * összegyűlt hozzáadásokat és törléseket, és a kamera a játékos felé mozdul.</li>
     * </ol>
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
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

    /**
     * Eltávolításra jelöli a megölt medvét, és a helyén nyers húst dob le.
     *
     * <p>A medve csak megjelölést kap, a listákból a {@link #flushPending()}
     * törli. A hús a medve közepére, középre igazítva kerül.
     *
     * @param b a megölt medve
     */
    private void killBear(Bear b){
        b.setRemoved(true);
        addEntity(new ItemDrop(b.getCenterX()-ItemDrop.ITEM_WIDTH/2, b.getCenterY()-ItemDrop.ITEM_HEIGHT/2, ItemType.RAW_MEAT ));
    }

    /**
     * Újraéleszti a meghalt játékost a bázis közepén.
     *
     * <p>A hátizsák teljes tartalma a halál helyén a földre esik, így a játékos
     * visszamehet érte. A hátizsák kiürül, az életerő a maximumra áll vissza.
     */
    private void respawnPlayer(){
        for(ItemType i : player.getBackpack().getItems()){
            addEntity(new ItemDrop(player.getCenterX(), player.getCenterY(), i));
        }
        player.getBackpack().clear();
        player.setX(Level.BASE_X+Level.BASE_WIDTH/2-12.5);
        player.setY(Level.BASE_Y+Level.BASE_HEIGHT/2+5);
        player.getHealth().setCurrent(player.getHealth().getMax());
    }

    /**
     * Kifizet egy részletet a megadott fejlesztési zónába.
     *
     * <p>Ha a zónának még pénz kell, és a játékosnak van elég pénze, 5 pénzt
     * fizet. Ha deszka is kell, és a hátizsákban van, egy deszkát ad le. A
     * fizetés részletekben történik, hogy a játékos lássa a haladást, és
     * bármikor kiléphessen a zónából.
     *
     * @param z a zóna, amelybe a játékos fizet
     */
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

    /**
     * Megvizsgálja, hogy van-e sérült kerítés a pályán.
     *
     * <p>A kerítésjavítás zónája csak ilyenkor fogad fizetést, hogy a játékos
     * ne költsön feleslegesen.
     *
     * @return {@code true}, ha legalább egy kerítés életereje kisebb a maximumnál
     */
    private boolean isDamagedFence(){
        for(Fence f : level.getFences()){
            if(f.getHealth().getCurrent() != f.getHealth().getMax()){
                return true;
            }
        }
        return false;
    }

    /**
     * Megvizsgálja, hogy egy lerombolt vagy fel nem épített elem most felépíthető-e.
     *
     * <p>Az elem felépítés után újra szilárd lesz, ezért nem szabad felépíteni,
     * amíg egy medve vagy a játékos átfedésben van vele, különben az entitás
     * beszorulna.
     *
     * @param e a felépítendő elem
     * @return {@code true}, ha sem medve, sem a játékos nem fedi át az elemet
     */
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

    /**
     * Elkészíti a világ aktuális állapotának mentési adatait.
     *
     * <p>A pálya elrendezését nem menti, csak a generáláshoz használt magot és
     * a változó állapotot: a játékos adatait, a kerítések és fák életerejét, a
     * gépek, a pult, a régiók, a fejlesztési zónák, a medvék, a tárgyak, a
     * tornyok, a tábortűz és a küldetések állapotát, valamint a kutya
     * pozícióját. A listák elemei a pálya megfelelő listáinak sorrendjét
     * követik, a {@link #fromSaveData(SaveData)} index alapján párosítja őket.
     * Ha nincs kutya, a pozíciója {@code null}.
     *
     * @return az állapotot tartalmazó, Gsonnal szerializálható mentési objektum
     */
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

    /**
     * Visszaállít egy játékvilágot a mentési adatokból.
     *
     * <p>Először a mentett maggal létrehoz egy új világot, így a pálya
     * elrendezése (a fák helye is) ugyanaz lesz, mint mentéskor. Ezután
     * felülírja a változó állapotot, a listák elemeit index alapján párosítva.
     * A medvék, a tárgyak és a kutya az {@link #addEntity(Entity)} metóduson
     * keresztül kerülnek be, ezért a végén a {@link #flushPending()} azonnal
     * felveszi őket, hogy a visszaadott világ teljes legyen. A
     * {@code towersBuilt} mező hiányozhat egy régebbi mentésből, ezt a
     * metódus kezeli.
     *
     * @param data a betöltött mentési adatok
     * @return a mentett állapotnak megfelelő új játékvilág
     */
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

