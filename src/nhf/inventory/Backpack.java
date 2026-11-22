package nhf.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nhf.item.ItemType;

public class Backpack {
    int capacity;
    List<ItemType> items;

    public Backpack(){
        capacity = 10;
        items = new ArrayList<>();
    }

    public int size(){
        return items.size();
    }

    public int getCapacity(){
        return capacity;
    }

    public List<ItemType> getItems(){
        return Collections.unmodifiableList(items);
    }
    
    public boolean isFull(){
        return items.size() == capacity;
    }

    public boolean add(ItemType i){
        if(this.isFull()){
            return false;
        }
        items.add(i);
        return true;
    }
    public int count(ItemType t){
        int count = 0;
        for(ItemType item : items){
            if(item == t){
                count++;
            }
        }
        return count;
    }

    public int remove(ItemType t, int max){
        int removed=0;
        List<ItemType> delete = new ArrayList<>();
        for(ItemType item : items){
            if(item==t && removed < max){
                delete.add(item);
                removed++;
            }
        }
        items.removeAll(delete);
        return removed;
    }

}
