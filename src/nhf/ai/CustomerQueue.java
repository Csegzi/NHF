package nhf.ai;

import java.util.ArrayDeque;
import java.util.Deque;
import java.util.Random;

import nhf.station.Counter;
import nhf.world.Level;
import nhf.entity.Customer;
import nhf.item.ItemType;

public class CustomerQueue {
    private Deque<Customer> deque;
    private int maxLength;
    private double spawnInterval;
    private double spawnTimer;
    private static final double DOOR_X = 10;
    private static final double LEAVE_Y = 10;
    private static final double QUEUE_Y = 90;
    private double firstX;
    private double gap;
    private double buyTime;
    private double buyTimer;
    private Random random;
    private Counter counter;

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

    public Deque<Customer>getDeque(){
        return deque;
    }

    public Counter getCounter(){
        return counter;
    }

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
