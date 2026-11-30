package nhf.save;

import java.util.List;
import java.util.Map;

import nhf.combat.Health;
import nhf.item.ItemType;
import nhf.quest.Quest;

public class SaveData {
    //map
    public long seed;
    //player
    public double x,y;
    public int playerMoney, swordLevel, axeLevel, armorLevel;
    public List<ItemType> backpack;
    public double playerhp;
    public int level;
    //fences
    public List<Double> fencesHp;
    //trees
    public List<Double> treesHp;
    public List<Double> regrowTimers;
    //machines
    public List<Integer> inputCount;
    public List<Integer> outputCount;
    public List<Double> progress;
    //counter
    public int stock, counterMoney;
    //regions
    public Map<String,Boolean> isLocked;
    //updateZones
    public List<Integer> moneyCosts;
    public List<Integer> plankCosts;
    public List<Integer> moneyPaid;
    public List<Integer> plankPaid;
    public List<Boolean> completed;
    //bears
    public List<Double> xBears;
    public List<Double> yBears;
    public List<Double> hps;
    //ItemDrops
    public List<Double> xItems;
    public List<Double> yItems;
    public List<ItemType> itemtypes;
    //towers
    public List<Boolean> towersBuilt;
    //campfire
    public boolean campfireBuilt;
    //quests
    public int currentIdX;
    public List<Integer> currents;
    public List<Double> timeLefts;
    public List<Quest.State> states;
    //kutya
    public Double dogX;
    public Double dogY;
}
