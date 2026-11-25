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
        maxLength = 5;
        spawnInterval = 0;
        buyTime = 0.5;
        buyTimer=0;
        random = new Random();
        gap = 35;
        firstX = counter.getX()-10;
    }

    public Deque<Customer>getDeque(){
        return deque;
    }

    public Customer update(double dt){
        if(spawnInterval == spawnTimer && deque.size()!=maxLength){
            Customer cust = new Customer(DOOR_X,QUEUE_Y,ItemType.COOKED_MEAT,random.nextInt(5, 30));
            deque.addLast(cust);
            return cust;
        }
        for(int i = 0;i<deque.size();i++){
            Customer c = deque.stream().skip(i).findFirst().orElse(null);
            c.setGoal(firstX-gap*i, QUEUE_Y);
        }
        if(deque.peekFirst().hasArrived() && counter.getStock()!=0){
            if(buyTime == buyTimer){
                counter.takeStock(1);
                deque.peekFirst().setRemaining(deque.peekFirst().getRemaining()-1);
                counter.addMoney(deque.peekFirst().getWanted().getPrice());
            }
        }else{
            buyTimer=0;
        }
        if(deque.peekFirst().getRemaining()==0){
            deque.peekFirst().setStatus(Customer.Status.LEAVING_UP);
            deque.peekFirst().setGoal(firstX, LEAVE_Y);
            deque.pollFirst();
        }
        spawnTimer+=dt;
        buyTimer+=dt;
        return null;
    }
}
