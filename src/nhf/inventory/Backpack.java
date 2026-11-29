package nhf.inventory;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import nhf.item.ItemType;

public class Backpack {
    private int capacity;
    private List<ItemType> items;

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

    public void setCapacity(int cap){
        capacity = cap;
    }

    public List<ItemType> getItems(){
        return Collections.unmodifiableList(items);
    }
    
    public boolean isFull(){
        return items.size() >= capacity;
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

    public void clear(){
        items.clear();
    }

}
