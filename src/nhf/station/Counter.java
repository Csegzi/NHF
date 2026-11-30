package nhf.station;

import java.awt.Color;
import java.awt.Graphics2D;
import nhf.entity.Entity;
import nhf.ui.Assets;
import nhf.world.Zone;

/**
 * A pult, amelyen keresztül a játékos a vevőknek eladja az árut.
 *
 * <p>A játékos az eladási zónába lépve a pultra rakja a sor elején álló vevő
 * által kért árut, a vevők a {@link nhf.ai.CustomerQueue} vezérlésével innen
 * vásárolnak, a kifizetett pénz pedig a pulton gyűlik, amíg a játékos a
 * pénzzónába lépve fel nem veszi. A pult szilárd akadály.
 */
public class Counter extends Entity {
    /** A pulton lévő, eladásra váró áruk darabszáma. */
    private int stock;
    /** A pulton egyszerre tárolható áruk maximális darabszáma. */
    private int maxStock;
    /** A vevők által kifizetett, a játékos által még fel nem vett pénz. */
    private int money;
    /** Az a terület, ahová belépve a játékos a pultra rakja az árut. */
    private Zone sellZone;
    /** Az a terület, ahová belépve a játékos felveszi a pulton gyűlt pénzt. */
    private Zone moneyZone;
    /** A pult tartalékszíne, amellyel akkor rajzolódik ki, ha a képe nem töltődött be. */
    private Color color;
    /**
     * Az aktuális képkockában eladott áruk száma.
     *
     * <p>A küldetésrendszer ebből számolja az eladási eseményeket, ezért a
     * {@link nhf.ai.CustomerQueue} minden frissítés elején nullázza.
     */
    private int soldThisFrame;
    
    /**
     * Létrehoz egy üres pultot, nulla készlettel és pénzzel.
     *
     * @param x a pult bal felső sarkának x koordinátája pixelben
     * @param y a pult bal felső sarkának y koordinátája pixelben
     * @param width a pult szélessége pixelben
     * @param height a pult magassága pixelben
     * @param maxStock a pulton egyszerre tárolható áruk maximális száma
     * @param sz az eladási zóna, ahol a játékos a pultra rakja az árut
     * @param mz a pénzzóna, ahol a játékos felveszi a pénzt
     * @param color a pult tartalékszíne arra az esetre, ha a képe nem érhető el
     */
    public Counter(double x, double y, double width, double height, int maxStock, Zone sz, Zone mz,Color color){
        super(x,y,width,height);
        this.maxStock = maxStock;
        this.sellZone = sz;
        this.moneyZone=mz;
        this.color = color;
    }

    /**
     * Visszaadja a pulton lévő áruk számát.
     *
     * @return a pulton lévő áruk darabszáma
     */
    public int getStock(){
        return stock;
    }

    /**
     * Beállítja a pulton lévő áruk számát; a mentés visszatöltésekor használja a játék.
     *
     * <p>Az értéket nem korlátozza a {@link #getMaxStock()} értékére.
     *
     * @param stock az új készlet darabszáma
     */
    public void setStock(int stock){
        this.stock = stock;
    }

    /**
     * Visszaadja a pulton egyszerre tárolható áruk maximális számát.
     *
     * @return a maximális készlet darabszáma
     */
    public int getMaxStock(){
        return maxStock;
    }

    /**
     * Visszaadja az eladási zónát.
     *
     * @return az a zóna, ahová belépve a játékos a pultra rakja az árut
     */
    public Zone getSellZone(){
        return sellZone;
    }

    /**
     * Visszaadja a pénzzónát.
     *
     * @return az a zóna, ahová belépve a játékos felveszi a pulton gyűlt pénzt
     */
    public Zone getMoneyZone(){
        return moneyZone;
    }

    /**
     * Megadja, hogy a pult akadály-e; a pult mindig szilárd, a szereplők nem mehetnek át rajta.
     *
     * @return mindig {@code true}
     */
    public boolean isSolid(){
        return true;
    }

    /**
     * Visszaadja a pulton gyűlt, még fel nem vett pénzt.
     *
     * @return a pulton lévő pénzösszeg
     */
    public int getMoney(){
        return money;
    }

    /**
     * Beállítja a pulton lévő pénzt; a mentés visszatöltésekor használja a játék.
     *
     * @param money az új pénzösszeg
     */
    public void setMoney(int money){
        this.money = money;
    }

    /**
     * Árut rak a pultra, legfeljebb a maximális készletig.
     *
     * <p>A {@link #getMaxStock()} feletti mennyiség elvész, és a metódus nem jelzi,
     * hogy mennyi fért el.
     *
     * @param amount a pultra rakandó áruk száma
     */
    public void addStock(int amount){
        if((stock+amount)>=maxStock){
            stock=maxStock;
        }else{
            stock+=amount;
        }
    }

    /**
     * Levesz a pultról legfeljebb {@code max} darab árut.
     *
     * <p>Ha nincs elég készlet, a teljes maradékot adja ki, és a készlet nullára csökken.
     *
     * @param max a levenni kívánt áruk legnagyobb száma
     * @return a ténylegesen levett áruk száma
     */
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

    /**
     * Hozzáadja a pulthoz egy vevő kifizetett vásárlását.
     *
     * @param amount a kifizetett pénzösszeg
     */
    public void addMoney(int amount){
        money+=amount;
    }

    /**
     * Kiveszi a pulton gyűlt összes pénzt, és a pult pénzét nullázza.
     *
     * @return a felvett pénzösszeg
     */
    public int takeMoney(){
        int take = money;
        money = 0;
        return take;
    }

    /** Eggyel növeli az aktuális képkockában eladott áruk számát. */
    public void addSoldThisFrame(){
        soldThisFrame++;
    }

    /**
     * Visszaadja az aktuális képkockában eladott áruk számát.
     *
     * @return az aktuális képkockában eladott áruk száma
     */
    public int getSoldThisFrame(){
        return soldThisFrame;
    }

    /** Nullázza az aktuális képkockában eladott áruk számlálóját. */
    public void clearSoldThisFrame(){
        soldThisFrame = 0;
    }

    /**
     * Frissíti a pult állapotát; a pultnak nincs időfüggő viselkedése, ezért nem csinál semmit.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    public void update(double dt){
    }

    /**
     * Kirajzolja a pultot, valamint félig átlátszó zöld téglalapként az eladási és a pénzzónát.
     *
     * <p>Ha a pult képe nem töltődött be, a tartalékszínnel kitöltött téglalapot rajzol.
     *
     * @param g a rajzoláshoz használt grafikus kontextus
     */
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