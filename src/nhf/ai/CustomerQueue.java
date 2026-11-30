package nhf.ai;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

import nhf.station.Counter;
import nhf.world.Level;
import nhf.entity.Customer;
import nhf.item.ItemType;

/**
 * A vevők sorát kezelő osztály, amely a pulton keresztül lebonyolítja az eladást.
 *
 * <p>Időközönként új vevő érkezik az ajtóhoz, és beáll a pult előtti sor végére;
 * a vevők egyenlő távolságra állnak egymástól. Ha az első vevő odaért, és a
 * pulton van áru, egyenként vásárol a pultról. Amikor megkapta az összes kért
 * darabot, a teljes árat a pultra fizeti, és elhagyja a sort.
 */
public class CustomerQueue {
    /** A sorban álló vevők; az első elem a pultnál álló vevő. */
    private Deque<Customer> deque;
    /** A sorban egyszerre álló vevők maximális száma. */
    private int maxLength;
    /** Két új vevő érkezése közötti idő másodpercben. */
    private double spawnInterval;
    /** Az utolsó vevő érkezése óta eltelt idő másodpercben. */
    private double spawnTimer;
    /** Az új vevők megjelenési helyének x koordinátája pixelben. */
    private static final double DOOR_X = 10;
    /** Az az y koordináta pixelben, ameddig a kiszolgált vevő távozáskor felfelé megy. */
    private static final double LEAVE_Y = 10;
    /** A sor y koordinátája pixelben; itt jelennek meg és itt sorakoznak a vevők. */
    private static final double QUEUE_Y = 90;
    /** Az első sorhely x koordinátája pixelben, közvetlenül a pult bal széle előtt. */
    private double firstX;
    /** Két szomszédos sorhely közötti távolság pixelben. */
    private double gap;
    /** Egy darab áru megvásárlásának ideje másodpercben. */
    private double buyTime;
    /** Az első vevő utolsó vásárlása óta eltelt idő másodpercben. */
    private double buyTimer;
    /** Véletlenszám-generátor a vevők által kért mennyiség sorsolásához. */
    private Random random;
    /** A pult, amelyről a vevők vásárolnak. */
    private Counter counter;

    /**
     * Létrehoz egy üres sort a megadott pulthoz.
     *
     * <p>Legfeljebb 6 vevő állhat sorban, 0,8 másodpercenként érkezik új vevő, és egy
     * darab megvásárlása 0,2 másodpercig tart. Az első sorhely a pult bal széle előtt
     * van, a további sorhelyek 50 pixelenként követik balra.
     *
     * @param counter a pult, amelyről a vevők vásárolnak
     */
    public CustomerQueue(Counter counter){
        deque = new ArrayDeque<>();
        maxLength = 6;
        spawnInterval = 0.8;
        buyTime = 0.2;
        buyTimer=0;
        random = new Random();
        gap = 50;
        firstX = counter.getX()-10-25;
        this.counter = counter;
    }

    /**
     * Visszaadja a sorban álló vevőket.
     *
     * @return a belső sor (nem másolat); az első elem a pultnál álló vevő
     */
    public Deque<Customer>getDeque(){
        return deque;
    }

    /**
     * Visszaadja a pultot, amelyről a vevők vásárolnak.
     *
     * @return a sorhoz tartozó pult
     */
    public Counter getCounter(){
        return counter;
    }

    /**
     * Frissíti a sort: új vevőt érkeztet, a sorhelyekre irányítja a vevőket, és lebonyolítja az első vevő vásárlását.
     *
     * <p>Minden hívás elején nullázza a pult képkockánkénti eladásszámlálóját. Ha
     * lejárt az érkezési időköz és a sor nincs tele, egy új vevő jelenik meg, aki
     * 1-3 darab sült húst kér; ekkor a metódus azonnal visszatér, és ebben a
     * képkockában a sor többi részét nem frissíti. Az első vevő csak akkor vásárol,
     * ha odaért a helyére és a pulton van áru; ha mindet megkapta, a pultra
     * {@code ár * kért darabszám} pénzt fizet, majd felfelé, aztán balra elhagyja a
     * pályát.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     * @return az újonnan érkezett vevő, akit a hívónak a világhoz kell adnia, vagy
     *         {@code null}, ha ebben a képkockában nem érkezett vevő
     */
    public Customer update(double dt){
        counter.clearSoldThisFrame();
        if(spawnInterval <= spawnTimer && deque.size()!=maxLength){
            Customer cust = new Customer(DOOR_X,QUEUE_Y,ItemType.COOKED_MEAT,random.nextInt(1,4));
            deque.addLast(cust);
            spawnTimer -= spawnInterval;
            return cust;
        }
        spawnTimer+=dt;
        int i = 0;
        for(Customer c : deque){
            c.setGoal(firstX-gap*i, QUEUE_Y);
            i++;
        }
        if(deque.isEmpty()){
            return null;
        }
        if(deque.peekFirst().hasArrived() && counter.getStock()!=0){
            if(buyTime <= buyTimer){
                counter.takeStock(1);
                counter.addSoldThisFrame();
                deque.peekFirst().setRemaining(deque.peekFirst().getRemaining()-1);
                buyTimer -= buyTime;
            }
        }else{
            buyTimer=0;
        }
        if(deque.peekFirst().getRemaining()==0){
            counter.addMoney(deque.peekFirst().getWanted().getPrice()*deque.peekFirst().getMax());
            deque.peekFirst().setStatus(Customer.Status.LEAVING_UP);
            deque.peekFirst().setGoal(firstX, LEAVE_Y);
            deque.pollFirst();
        }
        buyTimer+=dt;
        return null;
    }
}
