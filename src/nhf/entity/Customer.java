package nhf.entity;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import java.util.ArrayList;

import nhf.item.ItemType;
import nhf.ui.Assets;

public class Customer extends Entity {
    private static final double CUSTOMER_WIDTH = 25;
    private static final double CUSTOMER_HEIGHT = 50;

    private final ItemType wanted;
    private int max;
    private int remaining;
    private final double v = 80;
    private double goalX, goalY;
    public enum Status {QUEUEING, LEAVING_LEFT, LEAVING_UP}
    private Status status;

    public Customer(double x, double y, ItemType i, int r){
        super(x,y,CUSTOMER_WIDTH,CUSTOMER_HEIGHT);
        wanted = i;
        remaining = r;
        max = remaining;
        status = Status.QUEUEING;
    }

    public void setStatus(Status s){
        status = s;
    }

    public ItemType getWanted(){
        return wanted;
    }

    public int getRemaining(){
        return remaining;
    }

    public int getMax(){
        return max;
    }

    public void setRemaining(int amount){
        remaining = amount;
    }

    public void setGoal(double x, double y){
        goalX = x;
        goalY = y;
    }

    public boolean hasArrived(){
        return x==goalX && y==goalY;
    }

    public void update(double dt){
        double distance = Math.sqrt(Math.pow(goalX-x, 2)+Math.pow(goalY-y, 2));
        if(distance<=v*dt){
            x=goalX;
            y=goalY;
        }
        if(x!= goalX){
            x=x+v*((goalX-x)/distance)*dt;
        }
        if(y!=goalY){
            y=y+v*((goalY-y)/distance)*dt;
        }
        if(hasArrived()){
            switch(status){
                case LEAVING_UP:{
                    status = Status.LEAVING_LEFT;
                    goalX = -25;
                    break;
                }
                case LEAVING_LEFT:{
                    setRemoved(true);
                }
            }
        }
    }

    public void render(Graphics2D g){
        if(Assets.CUSTOMER == null){
            g.setColor(Color.MAGENTA);
            g.fillRect((int)x, (int)y, (int)width, (int)height);
        }else{
            g.drawImage(Assets.CUSTOMER, (int)x, (int)y,(int)width,(int)height,null);
        }
        if(status == Status.QUEUEING){
            g.setFont(new Font("Arial", Font.BOLD, 26));
            int rn = max-remaining;
            g.setColor(Color.BLACK);
            g.drawString(rn+"/"+max, (int)x, (int)y-5);
        }
    }
}
