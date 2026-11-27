package nhf.upgrade;

import nhf.world.Zone;

public class UpgradeZone{
    private Zone zone;
    private UpgradeType type;
    private int moneyCost;
    private int plankCost;
    private int moneyPaid;
    private int plankPaid;
    private boolean completed = false;
    private double payInterval;
    private double payTimer;
    private String regionID;

    public UpgradeZone(Zone zone,UpgradeType type, int moneyCost, int plankCost){
        this.zone = zone;
        this.type = type;
        this.moneyCost = moneyCost;
        this.plankCost = plankCost;
        payInterval = 0.3;
        completed = false;
    }

    public Zone getZone(){
        return zone;
    }

    public UpgradeType getType(){
        return type;
    }

    public void setCost(int moneyCost, int plankCost){
        this.moneyCost = moneyCost;
        this.plankCost = plankCost;
    }

    public void addMoneyPaid(int money){
        moneyPaid+=money;
    }

    public void addPlankPaid(int plank){
        plankPaid += plank;
    }

    public boolean isPaid(){
        return moneyCost == moneyPaid && plankCost == plankPaid;
    }

    public int moneyNeeded(){
        return moneyCost-moneyPaid;
    }

    public int plankNeeded(){
        return plankCost-plankPaid;
    }

    public boolean isCompleted(){
        return completed;
    }

    public void complete(){
        completed = true;
    }

    public void addPayTimer(double add){
        payTimer+=add;
    }

    public double getPayTimer(){
        return payTimer;
    }

    public double getPayInterval(){
        return payInterval;
    }

    public void setRegionId(String s){
        regionID = s;
    }

    public String getRegionId(){
        return regionID;
    }

    public void pay(double money, double plank){
        moneyPaid = Math.min(moneyPaid+=money,moneyCost);
        plankPaid = Math.min(plankPaid+=plank,plankCost);
    }

    public void reset(int newMoneyCost, int newPlankCost){
        moneyCost = newMoneyCost;
        plankCost = newPlankCost;
    }
}
