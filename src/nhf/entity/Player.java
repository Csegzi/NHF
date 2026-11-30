package nhf.entity;

import java.awt.Color;
import java.awt.Graphics2D;
import java.util.ArrayList;
import java.util.List;

import nhf.combat.ArmorLevel;
import nhf.combat.Damageable;
import nhf.combat.Health;
import nhf.combat.Weapon;
import nhf.combat.WeaponLevel;
import nhf.inventory.Backpack;
import nhf.item.ItemDrop;
import nhf.item.ItemType;
import nhf.ui.Assets;

public class Player extends Entity implements Damageable{
    private double v = 200;
    private boolean facingRight;
    private double dirX = 0;
    private double dirY = 0;
    private Entity target;
    private List<WeaponLevel> swordlist;
    private Weapon sword;
    private int swordLevel;
    private List<WeaponLevel> axelist;
    private Weapon axe;
    private int axeLevel;
    private Backpack backpack = new Backpack();
    private int money;
    private Health hp;
    private int level;
    private int armorLevel;
    private List<ArmorLevel> armorlist;
    private Dog dog;
    private double frameTime =0.12;
    private double attackTime=0.15;
    private double animTimer;
    private double attackTimer;

    public Player(double x, double y, double w, double h) {
        super(x, y, w, h);
        swordlist = new ArrayList<>();
        swordlist.add(new WeaponLevel(new Weapon(5, 50, 0.5), 100));
        swordlist.add(new WeaponLevel(new Weapon(10, 50, 0.5), 200));
        swordlist.add(new WeaponLevel(new Weapon(10, 50, 0.35), 500));
        swordlist.add(new WeaponLevel(new Weapon(15, 50, 0.35), 750));
        swordlist.add(new WeaponLevel(new Weapon(15, 50, 0.15), 0));
        setSwordLevel(0);
        axelist = new ArrayList<>();
        axelist.add(new WeaponLevel(null, 100));
        axelist.add(new WeaponLevel(new Weapon(0.5, 5, 0.1), 200));
        axelist.add(new WeaponLevel(new Weapon(1, 5, 0.1), 300 ));
        axelist.add(new WeaponLevel(new Weapon(2, 10, 0.1), 500));
        axelist.add(new WeaponLevel(new Weapon(2, 10, 0.05), 0));
        setAxeLevel(1);
        facingRight = true;
        hp = new Health(100, 100);
        level = 1;
        armorLevel = 0;
        armorlist = new ArrayList<>();
        armorlist.add(new ArmorLevel(0, 150));
        armorlist.add(new ArmorLevel(20, 250));
        armorlist.add(new ArmorLevel(40, 350));
        armorlist.add(new ArmorLevel(60, 500));
        armorlist.add(new ArmorLevel(80, 0));
        dog = null;
    }

    public double getDirX() {
        return dirX;
    }

    public double getDirY() {
        return dirY;
    }

    public double getV() {
        return v;
    }

    public Weapon getSword(){
        return sword;
    }

    public void setSword(Weapon sword){
        this.sword =sword;
    }

    public Weapon getAxe(){
        return axe;
    }

    public void setAxe(Weapon axe){
        this.axe = axe;
    }

    public Entity getTarget(){
        return target;
    }

    public int getMoney(){
        return money;
    }

    public void setMoney(int money){
        this.money = money;
    }

    public void addMoney(int amount){
        money+=amount;
    }

    public boolean spendMoney(int amount){
        if(amount<=money){
            money-=amount;
            return true;
        }
        return false;
    }

    public <T extends Entity&Damageable> void setTarget(T e){
        target=e;
    }

    public Backpack getBackpack(){
        return backpack;
    }

    public boolean getFacingRight(){
        return facingRight;
    }

    public void setFacingRight(boolean b){
        facingRight = b;
    }

    @Override
    public boolean isMovable() {
        return true;
    }

    @Override 
    public boolean isSolid(){
        return false;
    }

    public int getLevel(){
        return level;
    }

    public void addLevel(){
        level++;
        hp.addMax(20);
        hp.heal(hp.getMax());
        backpack.setCapacity(backpack.getCapacity()+5);
    }

    public void setDirection(double dX, double dY) {
        double ilength = Math.sqrt(dX * dX + dY * dY);
        if (ilength != 0) {
            // normalizacio, iranyvektor hosssza 1
            dirX = dX / ilength;
            dirY = dY / ilength;
        } else {
            dirX = 0;
            dirY = 0;
        }
        if(dirX<0){
            setFacingRight(false);
        }else if(dirX>0){
            setFacingRight(true);
        }
    }

    public void setSwordLevel(int sl){
        swordLevel = Math.max(Math.min(sl,4),0);
        sword = swordlist.get(swordLevel).getWeapon();
    }

    public void setAxeLevel(int al){
        axeLevel = Math.max(Math.min(al,4),0);
        if(axeLevel!=0){
            axe = axelist.get(axeLevel).getWeapon();
            return;
        }
        axe = null;
    }

    public void setArmorLevel(int armlevel){
        armorLevel = Math.max(Math.min(armlevel,4),0);
        getHealth().setProtection(armorlist.get(armorLevel).getProtection());
    }

    public int getSwordLevel(){
        return swordLevel;
    }

    public int getAxeLevel(){
        return axeLevel;
    }

    public int getArmorLevel(){
        return armorLevel;
    }

    public List<WeaponLevel> getSwordList(){
        return swordlist;
    }

    public List<WeaponLevel> getAxeList(){
        return axelist;
    }

    public List<ArmorLevel> getArmorList(){
        return armorlist;
    }

    public Health getHealth(){
        return hp;
    }

    public Dog getDog(){
        return dog;
    }

    public void setDog(Dog d){
        dog = d;
    }

    public void onAttack(){
        attackTimer = attackTime;
    }

    @Override
    public void update(double dt) {
        x = x + v * dirX * dt;
        y = y + v * dirY * dt;
        if(dirX != 0 || dirY !=0){
            animTimer+=dt;
        }else{
            animTimer =0;
        }
        attackTimer = Math.max(0,attackTimer-=dt);
    }

    @Override
    public void render(Graphics2D g) {
        double drawX =x;
        double drawWidth = width;
        if(!facingRight){
            drawX = x+width;
            drawWidth = -width;
        }
        if(attackTimer>0){
            if(Assets.PLAYER_ATTACK == null){
                    g.setColor(Color.BLUE);
                    g.fillRect((int) x, (int) y, (int) width, (int) height);
                }else{
                    g.drawImage(Assets.PLAYER_ATTACK, (int)drawX, (int)y,(int)drawWidth,(int)height,null);
            }
        }
        if(animTimer>0){
            if(Assets.movement == null){
                g.setColor(Color.BLUE);
                g.fillRect((int) x, (int) y, (int) width, (int) height);
            }else{
                int idx = (int)(animTimer/frameTime)%4;
                g.drawImage(Assets.movement.get(idx), (int)drawX, (int)y,(int)drawWidth,(int)height,null);
            }
        }else{
            if(Assets.PLAYER == null){
                g.setColor(Color.BLUE);
                g.fillRect((int) x, (int) y, (int) width, (int) height);
            }else{
                g.drawImage(Assets.PLAYER, (int)drawX, (int)y,(int)drawWidth,(int)height,null);
            }
        }
        int offset = 0;
        for(ItemType i : backpack.getItems()){
            switch(i){
                case RAW_MEAT:{
                    g.setColor(ItemDrop.RAW_MEAT_COLOR);
                    break;
                }
                case WOOD:{
                    g.setColor(ItemDrop.WOOD_COLOR);
                    break;
                }
                case GROUND_MEAT:{
                    g.setColor(ItemDrop.GROUND_MEAT_COLOR);
                    break;
                }
                case COOKED_MEAT:{
                    g.setColor(ItemDrop.COOKED_MEAT_COLOR);
                    break;
                }
                case PLANK:{
                    g.setColor(ItemDrop.PLANK_COLOR);
                    break;
                }
            }
            if(facingRight){
                ItemDrop.draw(g, x-25, getCenterY()-offset,i);
            }else{
                ItemDrop.draw(g, x+width+5, getCenterY()-offset,i);
            }
            offset+=4;
        }
        for(int i=0;i<money;i+=5){
            g.setColor(Color.GREEN);
            if(facingRight){
                ItemDrop.draw(g, x-25, getCenterY()-offset, ItemType.MONEY );
            }else{
                ItemDrop.draw(g, x+width+5, getCenterY()-offset,ItemType.MONEY);
            }
            offset+=4;
        }
    }
}
