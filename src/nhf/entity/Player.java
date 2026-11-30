package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import nhf.combat.ArmorLevel;
import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.combat.WeaponLevel;
import nhf.inventory.Backpack;
import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.ui.Assets;

/**
 * A játékos által irányított karakter, aki harcol, fát vág, tárgyakat cipel és pénzt gyűjt.
 * <p>
 * A játékos közvetlenül az {@link Entity} leszármazottja, nem a
 * {@link Creature} osztályé, mert a mozgási irányát a billentyűzet adja
 * ({@link #setDirection(double, double)}), nem saját célkövetés. A támadást sem
 * maga indítja: a játékvilág minden képkockában kiválasztja a kard hatótávján
 * belüli legközelebbi medvét, ennek hiányában a fejsze hatótávján belüli
 * legközelebbi fát, és a megfelelő fegyverrel sebzi.
 * <p>
 * Fejlesztések: a kard, a fejsze és a páncél egy-egy rögzített, ötelemű
 * szintlistából választódik ({@link #getSwordList()}, {@link #getAxeList()},
 * {@link #getArmorList()}). A lista i-edik eleme az i-edik szint fegyverét,
 * illetve védelmét tartalmazza, az ára pedig a következő szintre lépés
 * költsége; az utolsó szint ára 0, mert onnan nincs továbblépés. A fejsze
 * nulladik szintjén nincs fejsze ({@code null}), ott az ár magát a fejsze
 * megvásárlását jelenti; a játékos az első fejszeszinttel indul.
 * <p>
 * Animáció: a {@link nhf.ui.Assets#PLAYER} tömb sorai a páncélszintek, oszlopai
 * a képkockák a betöltés sorrendjében (álló, négy séta, támadás). A kirajzolt
 * sor mindig az aktuális páncélszint, így a páncél megvásárlása a megjelenést
 * is megváltoztatja. A {@link #render(Graphics2D)} ütés után az 5-ös oszlopot,
 * séta közben a 0–3 oszlopokat {@link #frameTime} másodpercenként váltogatva,
 * álló helyzetben a 0-s oszlopot rajzolja. Balra nézéskor a kép tükrözve
 * jelenik meg.
 */
public class Player extends Entity implements Damageable{
    /**
     * A játékos mozgási sebessége pixel/másodpercben.
     */
    private double v = 200;
    /**
     * Igaz, ha a játékos jobbra néz; ettől függ a kép tükrözése és a cipelt tárgyak oldala.
     */
    private boolean facingRight;
    /**
     * A mozgási irányvektor x komponense; az irányvektor hossza 1, vagy álló játékosnál 0.
     */
    private double dirX = 0;
    /**
     * A mozgási irányvektor y komponense; az irányvektor hossza 1, vagy álló játékosnál 0.
     */
    private double dirY = 0;
    /**
     * A játékvilág által kiválasztott aktuális célpont, egy medve vagy egy fa, vagy {@code null}.
     */
    private Entity target;
    /**
     * A kard szintjei; az i-edik elem az i-edik szint kardját és a következő szintre lépés árát tartalmazza.
     */
    private List<WeaponLevel> swordlist;
    /**
     * A jelenleg használt kard.
     */
    private Weapon sword;
    /**
     * A kard aktuális szintje, 0 és 4 között.
     */
    private int swordLevel;
    /**
     * A fejsze szintjei; a nulladik szint fegyvere {@code null}, ami azt jelenti, hogy még nincs fejsze.
     */
    private List<WeaponLevel> axelist;
    /**
     * A jelenleg használt fejsze, vagy {@code null}, ha a játékosnak nincs fejszéje.
     */
    private Weapon axe;
    /**
     * A fejsze aktuális szintje, 0 és 4 között.
     */
    private int axeLevel;
    /**
     * A hátizsák, amelyben a játékos a felvett tárgyakat cipeli.
     */
    private Backpack backpack = new Backpack();
    /**
     * A játékosnál lévő pénz mennyisége.
     */
    private int money;
    /**
     * A játékos életereje, kezdetben 100 a maximális 100-ból.
     */
    private Health hp;
    /**
     * A játékos szintje, amely 1-ről indul, és minden szintlépéskor eggyel nő.
     */
    private int level;
    /**
     * A páncél aktuális szintje, 0 és 4 között; egyben a kirajzolt képsor indexe.
     */
    private int armorLevel;
    /**
     * A páncél szintjei; az i-edik elem a sebzéscsökkentést százalékban és a következő szint árát tartalmazza.
     */
    private List<ArmorLevel> armorlist;
    /**
     * A játékos kutyája, vagy {@code null}, ha még nem vásárolt.
     */
    private Dog dog;
    /**
     * Egy sétaképkocka megjelenítési ideje másodpercben.
     */
    private double frameTime =0.12;
    /**
     * Egy ütés után ennyi ideig, másodpercben, látszik a támadási képkocka.
     */
    private double attackTime=0.15;
    /**
     * A folyamatos séta kezdete óta eltelt idő másodpercben, ebből számolódik a sétaképkocka.
     * <p>
     * Álló helyzetben 0, így a {@link #render(Graphics2D)} ebből tudja, hogy a
     * játékos mozog-e.
     */
    private double animTimer;
    /**
     * A támadási képkockából még hátralévő idő másodpercben; amíg pozitív, a támadó kép látszik.
     */
    private double attackTimer;

    /**
     * Létrehozza a játékost a kezdő felszereléssel és a fejlesztési szintlistákkal.
     * <p>
     * A kard a nulladik, a fejsze az első, a páncél a nulladik szinten indul. Az
     * életerő 100, a szint 1, a játékos jobbra néz, és nincs kutyája.
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param w a szélesség pixelben
     * @param h a magasság pixelben
     */
    public Player(double x, double y, double w, double h) {
        super(x, y, w, h);
        swordlist = new ArrayList<>();
        swordlist.add(new WeaponLevel(new Weapon(5, 50, 0.5), 100));
        swordlist.add(new WeaponLevel(new Weapon(10, 50, 0.5), 200));
        swordlist.add(new WeaponLevel(new Weapon(10, 50, 0.35), 500));
        swordlist.add(new WeaponLevel(new Weapon(15, 50, 0.35), 750));
        swordlist.add(new WeaponLevel(new Weapon(15, 50, 0.15), 0));
        setSwordLevel(0);
        axelist = new ArrayList<>();
        axelist.add(new WeaponLevel(null, 100));
        axelist.add(new WeaponLevel(new Weapon(0.5, 5, 0.1), 200));
        axelist.add(new WeaponLevel(new Weapon(1, 5, 0.1), 300 ));
        axelist.add(new WeaponLevel(new Weapon(2, 10, 0.1), 500));
        axelist.add(new WeaponLevel(new Weapon(2, 10, 0.05), 0));
        setAxeLevel(1);
        facingRight = true;
        hp = new Health(100, 100);
        level = 1;
        armorLevel = 0;
        armorlist = new ArrayList<>();
        armorlist.add(new ArmorLevel(0, 5));
        armorlist.add(new ArmorLevel(20, 5));
        armorlist.add(new ArmorLevel(40, 5));
        armorlist.add(new ArmorLevel(60, 5));
        armorlist.add(new ArmorLevel(80, 0));
        dog = null;
    }

    /**
     * Visszaadja a mozgási irányvektor x komponensét.
     * @return az irányvektor x komponense
     */
    public double getDirX() {
        return dirX;
    }

    /**
     * Visszaadja a mozgási irányvektor y komponensét.
     * @return az irányvektor y komponense
     */
    public double getDirY() {
        return dirY;
    }

    /**
     * Visszaadja a játékos mozgási sebességét.
     * @return a sebesség pixel/másodpercben
     */
    public double getV() {
        return v;
    }

    /**
     * Visszaadja a jelenleg használt kardot.
     * @return a kard
     */
    public Weapon getSword(){
        return sword;
    }

    /**
     * Közvetlenül lecseréli a kardot, a kard szintjének módosítása nélkül.
     * @param sword az új kard
     */
    public void setSword(Weapon sword){
        this.sword =sword;
    }

    /**
     * Visszaadja a jelenleg használt fejszét.
     * @return a fejsze, vagy {@code null}, ha a játékosnak nincs fejszéje
     */
    public Weapon getAxe(){
        return axe;
    }

    /**
     * Közvetlenül lecseréli a fejszét, a fejsze szintjének módosítása nélkül.
     * @param axe az új fejsze, vagy {@code null}
     */
    public void setAxe(Weapon axe){
        this.axe = axe;
    }

    /**
     * Visszaadja a játékos aktuális célpontját.
     * @return a célpont, vagy {@code null}, ha nincs hatótávon belül megtámadható medve vagy fa
     */
    public Entity getTarget(){
        return target;
    }

    /**
     * Visszaadja a játékosnál lévő pénz mennyiségét.
     * @return a pénz mennyisége
     */
    public int getMoney(){
        return money;
    }

    /**
     * Beállítja a játékosnál lévő pénz mennyiségét.
     * @param money az új pénzmennyiség
     */
    public void setMoney(int money){
        this.money = money;
    }

    /**
     * Hozzáadja a megadott összeget a játékos pénzéhez.
     * @param amount a hozzáadandó összeg
     */
    public void addMoney(int amount){
        money+=amount;
    }

    /**
     * Levonja a megadott összeget, ha a játékosnak van rá fedezete.
     * <p>
     * Fedezet hiányában a pénz nem változik, így a pénz sosem lesz negatív.
     * @param amount a levonandó összeg
     * @return {@code true}, ha a levonás megtörtént, {@code false}, ha nincs elég pénz
     */
    public boolean spendMoney(int amount){
        if(amount<=money){
            money-=amount;
            return true;
        }
        return false;
    }

    /**
     * Beállítja a játékos célpontját.
     * @param <T> a célpont típusa, amely egyszerre {@link Entity} és {@link Damageable}, hogy a fegyver sebezni tudja
     * @param e az új célpont, vagy {@code null}
     */
    public <T extends Entity&Damageable> void setTarget(T e){
        target=e;
    }

    /**
     * Visszaadja a játékos hátizsákját.
     * @return a hátizsák
     */
    public Backpack getBackpack(){
        return backpack;
    }

    /**
     * Megadja, hogy a játékos jobbra néz-e.
     * @return {@code true}, ha a játékos jobbra néz
     */
    public boolean getFacingRight(){
        return facingRight;
    }

    /**
     * Beállítja, hogy a játékos jobbra nézzen-e.
     * @param b {@code true} esetén jobbra, {@code false} esetén balra néz
     */
    public void setFacingRight(boolean b){
        facingRight = b;
    }

    /**
     * {@inheritDoc}
     * <p>
     * A játékos mindig mozgó, ezért az ütközéskezelő minden frissítés után
     * ellenőrzi a pozícióját.
     * @return mindig {@code true}
     */
    @Override
    public boolean isMovable() {
        return true;
    }

    /**
     * A játékos nem szilárd akadály, így más entitások áthaladhatnak rajta.
     * @return mindig {@code false}
     */
    @Override 
    public boolean isSolid(){
        return false;
    }

    /**
     * Visszaadja a játékos szintjét.
     * @return a szint, legalább 1
     */
    public int getLevel(){
        return level;
    }

    /**
     * Eggyel növeli a játékos szintjét, és kiosztja a szintlépés jutalmait.
     * <p>
     * A maximális életerő 20-szal nő, a játékos teljesen meggyógyul, a hátizsák
     * kapacitása pedig 5-tel nő.
     */
    public void addLevel(){
        level++;
        hp.addMax(20);
        hp.heal(hp.getMax());
        backpack.setCapacity(backpack.getCapacity()+5);
    }

    /**
     * Beállítja a mozgási irányt a megadott vektor normalizálásával, és frissíti a nézési irányt.
     * <p>
     * A normalizálás miatt átlós mozgásnál sem gyorsabb a játékos. Negatív
     * vízszintes komponensnél balra, pozitívnál jobbra fordul; ha a vízszintes
     * komponens 0, a nézési irány nem változik.
     * @param dX a kívánt irány x komponense, tetszőleges hosszal
     * @param dY a kívánt irány y komponense, tetszőleges hosszal
     */
    public void setDirection(double dX, double dY) {
        double ilength = Math.sqrt(dX * dX + dY * dY);
        if (ilength != 0) {
            // normalizacio, iranyvektor hosssza 1
            dirX = dX / ilength;
            dirY = dY / ilength;
        } else {
            dirX = 0;
            dirY = 0;
        }
        if(dirX<0){
            setFacingRight(false);
        }else if(dirX>0){
            setFacingRight(true);
        }
    }

    /**
     * Beállítja a kard szintjét, és a szintlistából kiválasztja a hozzá tartozó kardot.
     * <p>
     * A szintet a 0–4 tartományba szorítja, így túl nagy vagy negatív érték esetén
     * sem dob kivételt.
     * @param sl a kívánt kardszint
     */
    public void setSwordLevel(int sl){
        swordLevel = Math.max(Math.min(sl,4),0);
        sword = swordlist.get(swordLevel).getWeapon();
    }

    /**
     * Beállítja a fejsze szintjét, és a szintlistából kiválasztja a hozzá tartozó fejszét.
     * <p>
     * A szintet a 0–4 tartományba szorítja. A nulladik szinten a fejsze
     * {@code null}, vagyis a játékos nem tud fát vágni.
     * @param al a kívánt fejszeszint
     */
    public void setAxeLevel(int al){
        axeLevel = Math.max(Math.min(al,4),0);
        if(axeLevel!=0){
            axe = axelist.get(axeLevel).getWeapon();
            return;
        }
        axe = null;
    }

    /**
     * Beállítja a páncél szintjét, és ennek megfelelően frissíti az életerő védelmét.
     * <p>
     * A szintet a 0–4 tartományba szorítja. A védelem a szintlistából származó
     * százalékos sebzéscsökkentés; a szint a kirajzolt képsort is meghatározza.
     * @param armlevel a kívánt páncélszint
     */
    public void setArmorLevel(int armlevel){
        armorLevel = Math.max(Math.min(armlevel,4),0);
        getHealth().setProtection(armorlist.get(armorLevel).getProtection());

    }

    /**
     * Visszaadja a kard aktuális szintjét.
     * @return a kardszint, 0 és 4 között
     */
    public int getSwordLevel(){
        return swordLevel;
    }

    /**
     * Visszaadja a fejsze aktuális szintjét.
     * @return a fejszeszint, 0 és 4 között
     */
    public int getAxeLevel(){
        return axeLevel;
    }

    /**
     * Visszaadja a páncél aktuális szintjét.
     * @return a páncélszint, 0 és 4 között
     */
    public int getArmorLevel(){
        return armorLevel;
    }

    /**
     * Visszaadja a kard szintlistáját.
     * <p>
     * A fejlesztési zónák ebből olvassák ki a következő szint árát. A visszaadott
     * lista nem másolat.
     * @return a kard szintjeinek listája
     */
    public List<WeaponLevel> getSwordList(){
        return swordlist;
    }

    /**
     * Visszaadja a fejsze szintlistáját.
     * <p>
     * A fejlesztési zónák ebből olvassák ki a következő szint árát. A visszaadott
     * lista nem másolat.
     * @return a fejsze szintjeinek listája
     */
    public List<WeaponLevel> getAxeList(){
        return axelist;
    }

    /**
     * Visszaadja a páncél szintlistáját.
     * <p>
     * A fejlesztési zónák ebből olvassák ki a következő szint árát. A visszaadott
     * lista nem másolat.
     * @return a páncél szintjeinek listája
     */
    public List<ArmorLevel> getArmorList(){
        return armorlist;
    }

    /**
     * Visszaadja a játékos életerejét.
     * @return a játékos életereje
     */
    public Health getHealth(){
        return hp;
    }

    /**
     * Visszaadja a játékos kutyáját.
     * @return a kutya, vagy {@code null}, ha még nem vásárolt
     */
    public Dog getDog(){
        return dog;
    }

    /**
     * Beállítja a játékos kutyáját.
     * @param d az új kutya, vagy {@code null}
     */
    public void setDog(Dog d){
        dog = d;
    }

    /**
     * Jelzi, hogy a játékos ütött, ezért {@link #attackTime} másodpercig a támadási képkocka látszik.
     * <p>
     * A játékvilág hívja meg sikeres kardcsapás után.
     */
    public void onAttack(){
        attackTimer = attackTime;
    }

    /**
     * {@inheritDoc}
     * <p>
     * Az irányvektor mentén {@code v * dt} pixelt mozdítja el a játékost; az
     * ütközést utána a játékvilág kezeli. Mozgás közben lépteti, álló helyzetben
     * nullázza a sétaanimáció időzítőjét, és csökkenti a támadási képkockából
     * hátralévő időt, legfeljebb 0-ig.
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    @Override
    public void update(double dt) {
        x = x + v * dirX * dt;
        y = y + v * dirY * dt;
        if(dirX != 0 || dirY !=0){
            animTimer+=dt;
        }else{
            animTimer =0;
        }
        attackTimer = Math.max(0,attackTimer-=dt);
    }

    /**
     * Kirajzolja a játékost, a nála lévő tárgyakat és a pénzét.
     * <p>
     * A kép kiválasztásának sorrendje: ütés után a támadási, séta közben a soron
     * következő séta-, egyébként az álló képkocka, mindig az aktuális páncélszint
     * sorából. Balra nézéskor a képet negatív szélességgel, tükrözve rajzolja. Ha a
     * képtömb nincs betöltve, kék téglalapot rajzol.
     * <p>
     * Ezután a hátizsák tárgyait, majd minden megkezdett 5 pénzegység után egy
     * pénzikont rajzol egymás fölé, 4 pixelenként feljebb, a játékos háta mögé:
     * jobbra nézéskor a bal, balra nézéskor a jobb oldalára.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    @Override
    public void render(Graphics2D g) {
        double drawX =x;
        double drawWidth = width;
        if(!facingRight){
            drawX = x+width;
            drawWidth = -width;
        }
        if(Assets.PLAYER == null){
            g.setColor(Color.BLUE);
            g.fillRect((int) x, (int) y, (int) width, (int) height);
        }else{
            if(attackTimer>0){
                g.drawImage(Assets.PLAYER[armorLevel][5], (int)drawX, (int)y,(int)drawWidth,(int)height,null);
            }else if(animTimer>0){
                int idx = (int)(animTimer/frameTime)%4;
                g.drawImage(Assets.PLAYER[armorLevel][1+idx], (int)drawX, (int)y,(int)drawWidth,(int)height,null);
            }else{
                g.drawImage(Assets.PLAYER[armorLevel][0], (int)drawX, (int)y,(int)drawWidth,(int)height,null);
            }
        }
        int offset = 0;
        for(ItemType i : backpack.getItems()){
            switch(i){
                case RAW_MEAT:{
                    g.setColor(ItemDrop.RAW_MEAT_COLOR);
                    break;
                }
                case WOOD:{
                    g.setColor(ItemDrop.WOOD_COLOR);
                    break;
                }
                case GROUND_MEAT:{
                    g.setColor(ItemDrop.GROUND_MEAT_COLOR);
                    break;
                }
                case COOKED_MEAT:{
                    g.setColor(ItemDrop.COOKED_MEAT_COLOR);
                    break;
                }
                case PLANK:{
                    g.setColor(ItemDrop.PLANK_COLOR);
                    break;
                }
            }
            if(facingRight){
                ItemDrop.draw(g, x-25, getCenterY()-offset,i);
            }else{
                ItemDrop.draw(g, x+width+5, getCenterY()-offset,i);
            }
            offset+=4;
        }
        for(int i=0;i<money;i+=5){
            g.setColor(Color.GREEN);
            if(facingRight){
                ItemDrop.draw(g, x-25, getCenterY()-offset, ItemType.MONEY );
            }else{
                ItemDrop.draw(g, x+width+5, getCenterY()-offset,ItemType.MONEY);
            }
            offset+=4;
        }
    }
}
