package nhf.station;

import java.awt.Color;
import java.awt.Graphics2D;
import nhf.entity.Entity;
import nhf.ui.Assets;
import nhf.world.Zone;

public class Counter extends Entity {
    private int stock;
    private int maxStock;
    private int money;
    private Zone sellZone;
    private Zone moneyZone;
    private Color color;
    private int soldThisFrame;
    
    public Counter(double x, double y, double width, double height, int maxStock, Zone sz, Zone mz,Color color){
        super(x,y,width,height);
        this.maxStock = maxStock;
        this.sellZone = sz;
        this.moneyZone=mz;
        this.color = color;
    }

    public int getStock(){
        return stock;
    }

    public void setStock(int stock){
        this.stock = stock;
    }

    public int getMaxStock(){
        return maxStock;
    }

    public Zone getSellZone(){
        return sellZone;
    }

    public Zone getMoneyZone(){
        return moneyZone;
    }

    public boolean isSolid(){
        return true;
    }

    public int getMoney(){
        return money;
    }

    public void setMoney(int money){
        this.money = money;
    }

    public void addStock(int amount){
        if((stock+amount)>=maxStock){
            stock=maxStock;
        }else{
            stock+=amount;
        }
    }

    public int takeStock(int max){
        if(stock<max){
            int current = stock;
            stock = 0;
            return current;
        }else{
            stock -= max;
            return max;
        }
    }

    public void addMoney(int amount){
        money+=amount;
    }

    public int takeMoney(){
        int take = money;
        money = 0;
        return take;
    }

    public void addSoldThisFrame(){
        soldThisFrame++;
    }

    public int getSoldThisFrame(){
        return soldThisFrame;
    }

    public void clearSoldThisFrame(){
        soldThisFrame = 0;
    }

    public void update(double dt){
    }

    public void render(Graphics2D g){
        if(Assets.COUNTER == null){
            g.setColor(color);
            g.fillRect((int)x,(int)y,(int)width,(int)height);
        }else{
            g.drawImage(Assets.COUNTER, (int)x, (int)y,(int)width,(int)height,null);
        }
        g.setColor(new Color(0,255,0,99));
        g.fillRect((int)sellZone.getX(),(int)sellZone.getY(),(int)sellZone.getWidth(),(int)sellZone.getHeight());
        g.fillRect((int)moneyZone.getX(),(int)moneyZone.getY(),(int)moneyZone.getWidth(),(int)moneyZone.getHeight());
    }

}