package nhf.upgrade;

import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.world.Zone;

import java.awt.Color;
import java.awt.Graphics2D;

public class UpgradeZone{
    public static final double UPGRADEZONE_WIDTH = 50;
    public static final double UPGRADEZONE_HEIGTH = 50;
    private Zone zone;
    private UpgradeType type;
    private int moneyCost;
    private int plankCost;
    private int moneyPaid;
    private int plankPaid;
    private boolean completed = false;
    private double payInterval;
    private double payTimer;
    private int towerIndex;
    private String regionID;
    private int requiredLevel = 0;

    public UpgradeZone(double x, double y,UpgradeType type, int moneyCost, int plankCost){
        zone = new Zone(x, y, UPGRADEZONE_WIDTH, UPGRADEZONE_HEIGTH);
        this.type = type;
        this.moneyCost = moneyCost;
        this.plankCost = plankCost;
        payInterval = 0.3;
        completed = false;
    }

    public int getMoneyCost(){
        return moneyCost;
    }

    public int getPlankCost(){
        return plankCost;
    }

    public int getMoneyPaid(){
        return moneyPaid;
    }

    public int getPlankPaid(){
        return plankPaid;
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

    public void setPaid(int moneyPaid, int plankPaid){
        this.moneyPaid = moneyPaid;
        this.plankPaid = plankPaid;
    }

    public void addMoneyPaid(int money){
        moneyPaid+=money;
    }

    public void addPlankPaid(int plank){
        plankPaid += plank;
    }

    public boolean isPaid(){
        return moneyCost <= moneyPaid && plankCost <= plankPaid;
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

    public void setTowerIndex(int i){
        towerIndex = i;
    }

    public int getTowerIndex(){
        return towerIndex;
    }

    public void setRegionId(String s){
        regionID = s;
    }

    public String getRegionId(){
        return regionID;
    }

    public int getRequiredLevel(){
        return requiredLevel;
    }

    public void setRequiredLevel(int i){
        requiredLevel = i;
    }

    public void reset(int newMoneyCost, int newPlankCost){
        moneyCost = newMoneyCost;
        plankCost = newPlankCost;
        moneyPaid=0;
        plankPaid=0;
    }

    public void render(Graphics2D g){
        g.setColor(new Color(0,111,0,99));
        g.fillRect((int)zone.getX(), (int)zone.getY(), (int)zone.getWidth(), (int)zone.getHeight());
        g.setColor(Color.GREEN);
        g.drawString(moneyPaid+"/"+moneyCost,(int)zone.getX(), (int)zone.getY()+20);
        g.setColor(ItemDrop.PLANK_COLOR);
        g.drawString(plankPaid+"/"+plankCost, (int)zone.getX(), (int)zone.getY()+60);
    }
}
