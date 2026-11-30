package nhf.upgrade;

import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.world.Zone;

import java.awt.Color;
import java.awt.Graphics2D;

/**
 * Fejlesztési zóna, amelyben a játékos részletekben, pénzzel és deszkával fizeti ki egy fejlesztés árát.
 *
 * <p>Amíg a játékos a zónában áll, a játékvilág {@link #getPayInterval()}
 * másodpercenként egy kis részletet fizet be (5 pénzt és 1 deszkát, amíg az adott
 * fajtából van hiány). Ha a teljes ár ki van fizetve ({@link #isPaid()}), a
 * játékvilág végrehajtja a {@link #getType()} szerinti fejlesztést. A többszintű
 * fejlesztéseknél (kard, fejsze, páncél) a zóna a {@link #reset(int, int)}
 * hívással a következő szint árával indul újra, az utolsó szint után pedig a
 * {@link #complete()} hívással véglegesen lezárul. A zóna csak akkor használható,
 * ha a játékos szintje eléri a {@link #getRequiredLevel()} értéket.
 */
public class UpgradeZone{
    /** A fejlesztési zónák szélessége pixelben. */
    public static final double UPGRADEZONE_WIDTH = 50;
    /** A fejlesztési zónák magassága pixelben. */
    public static final double UPGRADEZONE_HEIGTH = 50;
    /** A zóna területe, amelybe belépve a játékos fizet. */
    private Zone zone;
    /** A zónában megvásárolható fejlesztés fajtája. */
    private UpgradeType type;
    /** Az aktuális szint pénzben fizetendő ára. */
    private int moneyCost;
    /** Az aktuális szint deszkában fizetendő ára. */
    private int plankCost;
    /** Az aktuális szintre eddig befizetett pénz. */
    private int moneyPaid;
    /** Az aktuális szintre eddig befizetett deszkák száma. */
    private int plankPaid;
    /** Igaz, ha a fejlesztés véglegesen elkészült; ekkor a zóna már nem fogad befizetést. */
    private boolean completed = false;
    /** Két befizetési részlet között eltelő idő másodpercben. */
    private double payInterval;
    /** Az utolsó befizetés óta a zónában töltött idő másodpercben. */
    private double payTimer;
    /** A megépítendő torony indexe a pálya tornyainak listájában ({@link UpgradeType#TOWER} típusnál). */
    private int towerIndex;
    /** A feloldandó terület azonosítója ({@link UpgradeType#UNLOCK_REGION} típusnál). */
    private String regionID;
    /** A zóna használatához szükséges legkisebb játékosszint; alapértéke 0. */
    private int requiredLevel = 0;

    /**
     * Létrehoz egy fejlesztési zónát a megadott helyen és árral, befizetés nélkül.
     *
     * <p>A zóna mérete {@link #UPGRADEZONE_WIDTH} x {@link #UPGRADEZONE_HEIGTH}
     * pixel, a befizetési időköz 0,3 másodperc.
     *
     * @param x a zóna bal felső sarkának x koordinátája pixelben
     * @param y a zóna bal felső sarkának y koordinátája pixelben
     * @param type a megvásárolható fejlesztés fajtája
     * @param moneyCost az első szint pénzben fizetendő ára
     * @param plankCost az első szint deszkában fizetendő ára
     */
    public UpgradeZone(double x, double y,UpgradeType type, int moneyCost, int plankCost){
        zone = new Zone(x, y, UPGRADEZONE_WIDTH, UPGRADEZONE_HEIGTH);
        this.type = type;
        this.moneyCost = moneyCost;
        this.plankCost = plankCost;
        payInterval = 0.3;
        completed = false;
    }

    /**
     * Visszaadja az aktuális szint pénzben fizetendő árát.
     *
     * @return a pénzár
     */
    public int getMoneyCost(){
        return moneyCost;
    }

    /**
     * Visszaadja az aktuális szint deszkában fizetendő árát.
     *
     * @return a deszkaár darabszámban
     */
    public int getPlankCost(){
        return plankCost;
    }

    /**
     * Visszaadja az aktuális szintre eddig befizetett pénzt.
     *
     * @return a befizetett pénz
     */
    public int getMoneyPaid(){
        return moneyPaid;
    }

    /**
     * Visszaadja az aktuális szintre eddig befizetett deszkák számát.
     *
     * @return a befizetett deszkák száma
     */
    public int getPlankPaid(){
        return plankPaid;
    }

    /**
     * Visszaadja a zóna területét.
     *
     * @return az a terület, amelybe belépve a játékos fizet
     */
    public Zone getZone(){
        return zone;
    }

    /**
     * Visszaadja a megvásárolható fejlesztés fajtáját.
     *
     * @return a fejlesztés fajtája
     */
    public UpgradeType getType(){
        return type;
    }

    /**
     * Beállítja az aktuális szint árát; a mentés visszatöltésekor használja a játék.
     *
     * <p>A befizetett összegeket nem módosítja.
     *
     * @param moneyCost az új pénzár
     * @param plankCost az új deszkaár
     */
    public void setCost(int moneyCost, int plankCost){
        this.moneyCost = moneyCost;
        this.plankCost = plankCost;
    }

    /**
     * Beállítja az eddig befizetett összegeket; a mentés visszatöltésekor használja a játék.
     *
     * @param moneyPaid a befizetett pénz
     * @param plankPaid a befizetett deszkák száma
     */
    public void setPaid(int moneyPaid, int plankPaid){
        this.moneyPaid = moneyPaid;
        this.plankPaid = plankPaid;
    }

    /**
     * Hozzáad egy pénzbeli részletet a befizetett összeghez.
     *
     * @param money a befizetett pénz
     */
    public void addMoneyPaid(int money){
        moneyPaid+=money;
    }

    /**
     * Hozzáad egy deszkában fizetett részletet a befizetett összeghez.
     *
     * @param plank a befizetett deszkák száma
     */
    public void addPlankPaid(int plank){
        plankPaid += plank;
    }

    /**
     * Megadja, hogy az aktuális szint teljes ára ki van-e fizetve.
     *
     * @return {@code true}, ha a pénzben és a deszkában fizetett összeg is eléri az árat
     */
    public boolean isPaid(){
        return moneyCost <= moneyPaid && plankCost <= plankPaid;
    }

    /**
     * Visszaadja, mennyi pénz hiányzik még az aktuális szint árából.
     *
     * @return a hiányzó pénz; negatív, ha a befizetés meghaladta az árat
     */
    public int moneyNeeded(){
        return moneyCost-moneyPaid;
    }

    /**
     * Visszaadja, hány deszka hiányzik még az aktuális szint árából.
     *
     * @return a hiányzó deszkák száma; negatív, ha a befizetés meghaladta az árat
     */
    public int plankNeeded(){
        return plankCost-plankPaid;
    }

    /**
     * Megadja, hogy a fejlesztés véglegesen elkészült-e.
     *
     * @return {@code true}, ha a zóna lezárult, és már nem fogad befizetést
     */
    public boolean isCompleted(){
        return completed;
    }

    /**
     * Véglegesen lezárja a zónát.
     *
     * <p>Ezután a zóna nem fogad befizetést, és a játék nem rajzolja ki.
     */
    public void complete(){
        completed = true;
    }

    /**
     * Hozzáadja a megadott időt a befizetési időzítőhöz.
     *
     * <p>Negatív értékkel az időzítő csökkenthető: a játékvilág így vonja le belőle a
     * befizetési időközt minden részlet után, és így nullázza, amikor a játékos
     * elhagyja a zónát.
     *
     * @param add a hozzáadandó idő másodpercben, lehet negatív is
     */
    public void addPayTimer(double add){
        payTimer+=add;
    }

    /**
     * Visszaadja az utolsó befizetés óta a zónában töltött időt.
     *
     * @return az eltelt idő másodpercben
     */
    public double getPayTimer(){
        return payTimer;
    }

    /**
     * Visszaadja két befizetési részlet között eltelő időt.
     *
     * @return a befizetési időköz másodpercben
     */
    public double getPayInterval(){
        return payInterval;
    }

    /**
     * Beállítja, melyik tornyot építi meg a zóna.
     *
     * @param i a torony indexe a pálya tornyainak listájában
     */
    public void setTowerIndex(int i){
        towerIndex = i;
    }

    /**
     * Visszaadja a zóna által megépítendő torony indexét.
     *
     * @return a torony indexe a pálya tornyainak listájában
     */
    public int getTowerIndex(){
        return towerIndex;
    }

    /**
     * Beállítja, melyik területet oldja fel a zóna.
     *
     * @param s a feloldandó terület azonosítója
     */
    public void setRegionId(String s){
        regionID = s;
    }

    /**
     * Visszaadja a zóna által feloldandó terület azonosítóját.
     *
     * @return a terület azonosítója, vagy {@code null}, ha nincs beállítva
     */
    public String getRegionId(){
        return regionID;
    }

    /**
     * Visszaadja a zóna használatához szükséges legkisebb játékosszintet.
     *
     * @return a szükséges játékosszint
     */
    public int getRequiredLevel(){
        return requiredLevel;
    }

    /**
     * Beállítja a zóna használatához szükséges legkisebb játékosszintet.
     *
     * @param i a szükséges játékosszint
     */
    public void setRequiredLevel(int i){
        requiredLevel = i;
    }

    /**
     * Új árat állít be és nullázza a befizetéseket, hogy a zóna a következő vásárlásra induljon újra.
     *
     * <p>A többszintű fejlesztések a következő szint árával, az ismételhető
     * kerítésjavítás ugyanazzal az árral hívja.
     *
     * @param newMoneyCost a következő vásárlás pénzben fizetendő ára
     * @param newPlankCost a következő vásárlás deszkában fizetendő ára
     */
    public void reset(int newMoneyCost, int newPlankCost){
        moneyCost = newMoneyCost;
        plankCost = newPlankCost;
        moneyPaid=0;
        plankPaid=0;
    }

    /**
     * Kirajzolja a zónát félig átlátszó zöld téglalapként, rajta a befizetett és a teljes árat.
     *
     * <p>A pénz és a deszka állása egymás alatt, {@code befizetett/ár} alakban jelenik meg.
     *
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    public void render(Graphics2D g){
        g.setColor(new Color(0,111,0,99));
        g.fillRect((int)zone.getX(), (int)zone.getY(), (int)zone.getWidth(), (int)zone.getHeight());
        g.setColor(Color.GREEN);
        g.drawString(moneyPaid+"/"+moneyCost,(int)zone.getX(), (int)zone.getY()+20);
        g.setColor(ItemDrop.PLANK_COLOR);
        g.drawString(plankPaid+"/"+plankCost, (int)zone.getX(), (int)zone.getY()+60);
    }
}
