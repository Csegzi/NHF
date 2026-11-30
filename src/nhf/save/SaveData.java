package nhf.save;

import java.util.List;
import java.util.Map;

import nhf.combat.Health;
import nhf.item.ItemType;
import nhf.quest.Quest;

/**
 * Egy mentés teljes tartalmát leíró egyszerű adatobjektum.
 *
 * <p>Szándékosan csak publikus mezőket tartalmaz, metódusok nélkül, mert a Gson
 * reflexióval, közvetlenül a mezőkből készíti el a JSON-t, és betöltéskor
 * ugyanígy tölti vissza őket. Az objektumot a
 * {@link nhf.core.GameWorld#toSaveData()} tölti ki, és a
 * {@link nhf.core.GameWorld#fromSaveData(SaveData)} alkalmazza.
 *
 * <p>Maga a pálya nem kerül a mentésbe, csak a generálásához használt
 * {@link #seed}. Betöltéskor ebből a pálya ugyanúgy újragenerálódik, és csak a
 * változó állapotot kell visszaírni rá. Ezért az állapotlisták (kerítések, fák,
 * gépek, fejlesztési zónák, tornyok, küldetések) indexsorrendben követik a világ
 * megfelelő objektumait: a lista {@code i}-edik eleme a pálya {@code i}-edik
 * ilyen objektumához tartozik. Az összetartozó párhuzamos listák (például
 * {@link #xBears}, {@link #yBears} és {@link #hps}) azonos hosszúak. A medvék és
 * a földön lévő tárgyak nem a generált pálya részei, ezeket betöltéskor újonnan
 * hozza létre a világ. A régiók zároltsága kivétel, azt azonosító szerint tárolja
 * a {@link #isLocked} tábla.
 */
public class SaveData {
    /** Létrehoz egy üres mentési objektumot. A Gson betöltéskor ezzel hozza létre a példányt, majd kitölti a mezőit. */
    public SaveData() {
    }

    //map
    /** A pálya generálásához használt kezdőérték (seed), amelyből betöltéskor ugyanaz a pálya áll elő. */
    public long seed;
    //player
    /** A játékos pozíciója (bal felső sarka) világkoordinátában, képpontban. */
    public double x,y;
    /** A játékos pénze, valamint a kard, a fejsze és a páncél fejlesztési szintje. */
    public int playerMoney, swordLevel, axeLevel, armorLevel;
    /** A játékos hátizsákjában lévő tárgyak, elemenként egy darab. */
    public List<ItemType> backpack;
    /** A játékos aktuális életereje. */
    public double playerhp;
    /**
     * A játékos szintje.
     *
     * <p>Betöltéskor a világ a kezdő szinttől egyesével lépteti a játékost eddig a
     * szintig, így a szintlépéssel járó bónuszok (maximális életerő, hátizsák
     * mérete) is visszaállnak.
     */
    public int level;
    //fences
    /** A kerítések aktuális életereje a pálya kerítéseinek sorrendjében. */
    public List<Double> fencesHp;
    //trees
    /** A fák aktuális életereje a pálya fáinak sorrendjében. */
    public List<Double> treesHp;
    /** A kivágás óta eltelt idő másodpercben a pálya fáinak sorrendjében, ez alapján nő vissza a fa. */
    public List<Double> regrowTimers;
    //machines
    /** A gépek bemeneti tárolójában feldolgozásra váró tárgyak száma a pálya gépeinek sorrendjében. */
    public List<Integer> inputCount;
    /** A gépek kimeneti tárolójában lévő kész tárgyak száma a pálya gépeinek sorrendjében. */
    public List<Integer> outputCount;
    /** Az aktuális feldolgozásból eltelt idő másodpercben a pálya gépeinek sorrendjében. */
    public List<Double> progress;
    //counter
    /** A pulton eladásra váró hús mennyisége és a pultnál összegyűlt, még fel nem vett pénz. */
    public int stock, counterMoney;
    //regions
    /** A régiók zároltsága a régió azonosítója szerint; {@code true}, ha a régió még zárolt. */
    public Map<String,Boolean> isLocked;
    //updateZones
    /** A fejlesztési zónák pénzköltsége a pálya fejlesztési zónáinak sorrendjében. */
    public List<Integer> moneyCosts;
    /** A fejlesztési zónák deszkaköltsége (darabszám) a pálya fejlesztési zónáinak sorrendjében. */
    public List<Integer> plankCosts;
    /** A fejlesztési zónákba eddig befizetett pénz a pálya fejlesztési zónáinak sorrendjében. */
    public List<Integer> moneyPaid;
    /** A fejlesztési zónákba eddig leadott deszkák száma a pálya fejlesztési zónáinak sorrendjében. */
    public List<Integer> plankPaid;
    /** Igaz, ha az adott fejlesztési zóna már teljesült, a pálya fejlesztési zónáinak sorrendjében. */
    public List<Boolean> completed;
    //bears
    /** Az élő medvék x koordinátája képpontban. */
    public List<Double> xBears;
    /** Az élő medvék y koordinátája képpontban, az {@link #xBears} sorrendjében. */
    public List<Double> yBears;
    /** Az élő medvék aktuális életereje, az {@link #xBears} sorrendjében. */
    public List<Double> hps;
    //ItemDrops
    /** A földön lévő tárgyak x koordinátája képpontban. */
    public List<Double> xItems;
    /** A földön lévő tárgyak y koordinátája képpontban, az {@link #xItems} sorrendjében. */
    public List<Double> yItems;
    /** A földön lévő tárgyak típusa, az {@link #xItems} sorrendjében. */
    public List<ItemType> itemtypes;
    //towers
    /**
     * Igaz, ha az adott torony már fel van építve, a pálya tornyainak sorrendjében.
     *
     * <p>Lehet {@code null}, ha a mentés nem tartalmazza ezt a mezőt; ilyenkor a
     * betöltés egyik tornyot sem építi fel.
     */
    public List<Boolean> towersBuilt;
    //campfire
    /** Igaz, ha a tábortűz már fel van építve. */
    public boolean campfireBuilt;
    //quests
    /** Az aktuális küldetés indexe a küldetéslistában; ha eléri a küldetések számát, minden küldetés lezárult. */
    public int currentIdX;
    /** A küldetések haladása (eddig beszámított események száma) a küldetéslista sorrendjében. */
    public List<Integer> currents;
    /** A küldetésekből hátralévő idő másodpercben a küldetéslista sorrendjében. */
    public List<Double> timeLefts;
    /** A küldetések állapota a küldetéslista sorrendjében. */
    public List<Quest.State> states;
    //kutya
    /**
     * A kutya x koordinátája képpontban, vagy {@code null}, ha a játékosnak nincs kutyája.
     *
     * <p>Burkolóosztály ({@link Double}) típusú, hogy a hiányzó kutya
     * {@code null} értékkel jelölhető legyen.
     */
    public Double dogX;
    /** A kutya y koordinátája képpontban, vagy {@code null}, ha a játékosnak nincs kutyája. */
    public Double dogY;
}
