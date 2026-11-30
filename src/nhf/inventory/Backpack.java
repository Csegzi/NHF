package nhf.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nhf.item.ItemType;

/**
 * A játékos hátizsákja, amely korlátozott számú tárgyat tárol.
 *
 * <p>A tárgyakat darabonként egy listában, berakási sorrendben tárolja. A
 * kapacitás 10-ről indul, és a játékos minden szintlépéskor 5-tel növeli.
 */
public class Backpack {
    /** A hátizsákban egyszerre tárolható tárgyak maximális száma. */
    private int capacity;
    /** A hátizsákban lévő tárgyak berakási sorrendben, darabonként egy elemmel. */
    private List<ItemType> items;

    /** Létrehoz egy üres, 10 tárgy befogadására képes hátizsákot. */
    public Backpack(){
        capacity = 10;
        items = new ArrayList<>();
    }

    /**
     * Visszaadja a hátizsákban lévő tárgyak számát.
     *
     * @return a tárgyak darabszáma
     */
    public int size(){
        return items.size();
    }

    /**
     * Visszaadja a hátizsák kapacitását.
     *
     * @return az egyszerre tárolható tárgyak maximális száma
     */
    public int getCapacity(){
        return capacity;
    }

    /**
     * Beállítja a hátizsák kapacitását.
     *
     * <p>A már bent lévő tárgyakat akkor sem veszi ki, ha az új kapacitás kisebb a tárgyak számánál.
     *
     * @param cap az új kapacitás
     */
    public void setCapacity(int cap){
        capacity = cap;
    }

    /**
     * Visszaadja a hátizsák tartalmát csak olvasható nézetként.
     *
     * <p>A nézet nem módosítható, így a tartalom csak a hátizsák metódusain keresztül változhat.
     *
     * @return a tárgyak nem módosítható listája berakási sorrendben
     */
    public List<ItemType> getItems(){
        return Collections.unmodifiableList(items);
    }
    
    /**
     * Megadja, hogy a hátizsák megtelt-e.
     *
     * @return {@code true}, ha a tárgyak száma eléri a kapacitást
     */
    public boolean isFull(){
        return items.size() >= capacity;
    }

    /**
     * Berak egy tárgyat a hátizsákba, ha van még benne hely.
     *
     * @param i a berakandó tárgy típusa
     * @return {@code true}, ha a tárgy bekerült; {@code false}, ha a hátizsák tele van
     */
    public boolean add(ItemType i){
        if(this.isFull()){
            return false;
        }
        items.add(i);
        return true;
    }
    /**
     * Megszámolja, hány adott típusú tárgy van a hátizsákban.
     *
     * @param t a keresett tárgytípus
     * @return az adott típusú tárgyak száma
     */
    public int count(ItemType t){
        int count = 0;
        for(ItemType item : items){
            if(item == t){
                count++;
            }
        }
        return count;
    }

    /**
     * Kivesz a hátizsákból legfeljebb {@code max} darab adott típusú tárgyat.
     *
     * <p>Ha kevesebb van belőle, az összeset kiveszi.
     *
     * @param t a kiveendő tárgytípus
     * @param max a kiveendő tárgyak legnagyobb száma
     * @return a ténylegesen kivett tárgyak száma
     */
    public int remove(ItemType t, int max){
        int removed = 0;
        for(int i = 0; i<max;i++){
            if(items.remove(t)){
                removed++;
            }else{
                break;
            }
        }
        return removed;
    }

    /** Kiüríti a hátizsákot. */
    public void clear(){
        items.clear();
    }

}
