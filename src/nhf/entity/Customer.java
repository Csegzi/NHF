package nhf.entity;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.util.List;
import java.util.ArrayList;

import nhf.item.ItemType;
import nhf.ui.Assets;

/**
 * A pult előtt sorban álló vásárló, aki adott darabszámú terméket vásárol meg.
 * <p>
 * A vásárlókat a {@link nhf.ai.CustomerQueue} hozza létre és irányítja: minden
 * képkockában beállítja a sorbeli helyüket célpontként
 * ({@link #setGoal(double, double)}), és a pult készletéből darabonként
 * csökkenti a sor elején álló vásárló hátralévő mennyiségét. Amikor a vásárló
 * minden darabot megkapott, a sor {@link Status#LEAVING_UP} állapotba teszi,
 * és kiveszi a sorból. Ezután a vásárló maga intézi a távozást: felfelé
 * elsétál, majd balra kimegy a pályáról, és ott eltávolításra jelöli magát.
 */
public class Customer extends Entity {
    /**
     * A vásárló szélessége pixelben.
     */
    private static final double CUSTOMER_WIDTH = 25;
    /**
     * A vásárló magassága pixelben.
     */
    private static final double CUSTOMER_HEIGHT = 50;

    /**
     * A vásárló által kért termék típusa.
     */
    private final ItemType wanted;
    /**
     * Az összesen kért darabszám; a sor ennek és az egységárnak a szorzatát fizeti ki a pultnak.
     */
    private int max;
    /**
     * A még hiányzó darabok száma; 0 esetén a vásárló elégedett, és távozhat.
     */
    private int remaining;
    /**
     * A vásárló sétálási sebessége pixel/másodpercben.
     */
    private final double v = 80;
    /**
     * Az aktuális célpont koordinátái pixelben, amely felé a vásárló bal felső sarka egyenes vonalban halad.
     */
    private double goalX, goalY;
    /**
     * A vásárló mozgási állapota, amely meghatározza, mi történik a célpont elérésekor.
     */
    public enum Status {/** Sorban áll, és várja a kért termékeket. */QUEUEING, /** Balra kisétál a pályáról, a célpont elérésekor eltávolításra jelöli magát. */LEAVING_LEFT, /** Felfelé elhagyja a pultot, a célpont elérésekor {@link #LEAVING_LEFT} állapotba vált. */LEAVING_UP}
    /**
     * A vásárló aktuális állapota.
     */
    private Status status;

    /**
     * Létrehoz egy sorban álló vásárlót.
     * <p>
     * A hátralévő és a teljes darabszám kezdetben megegyezik, az állapot
     * {@link Status#QUEUEING}.
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param i a kért termék típusa
     * @param r a kért darabszám
     */
    public Customer(double x, double y, ItemType i, int r){
        super(x,y,CUSTOMER_WIDTH,CUSTOMER_HEIGHT);
        wanted = i;
        remaining = r;
        max = remaining;
        status = Status.QUEUEING;
    }

    /**
     * Beállítja a vásárló állapotát.
     * @param s az új állapot
     */
    public void setStatus(Status s){
        status = s;
    }

    /**
     * Visszaadja a kért termék típusát.
     * @return a kért termék típusa
     */
    public ItemType getWanted(){
        return wanted;
    }

    /**
     * Visszaadja a még hiányzó darabok számát.
     * @return a hátralévő darabszám
     */
    public int getRemaining(){
        return remaining;
    }

    /**
     * Visszaadja az összesen kért darabszámot.
     * @return a teljes kért darabszám
     */
    public int getMax(){
        return max;
    }

    /**
     * Beállítja a még hiányzó darabok számát.
     * @param amount az új hátralévő darabszám
     */
    public void setRemaining(int amount){
        remaining = amount;
    }

    /**
     * Beállítja a célpontot, amely felé a vásárló sétál.
     * @param x a célpont x koordinátája pixelben, a bal felső sarokra vonatkozóan
     * @param y a célpont y koordinátája pixelben, a bal felső sarokra vonatkozóan
     */
    public void setGoal(double x, double y){
        goalX = x;
        goalY = y;
    }

    /**
     * Megadja, hogy a vásárló pontosan elérte-e a célpontját.
     * <p>
     * Pontos egyenlőséggel hasonlít, ami azért működik, mert az
     * {@link #update(double)} a célpont közelében a pozíciót a célpontra igazítja.
     * @return {@code true}, ha a pozíció megegyezik a célponttal
     */
    public boolean hasArrived(){
        return x==goalX && y==goalY;
    }

    /**
     * Egyenes vonalban a célpont felé mozgatja a vásárlót, és kezeli az állapotváltást.
     * <p>
     * Ha a célpont legfeljebb {@code v * dt} pixelre van, a vásárló pontosan a
     * célpontra ugrik, így nem lő túl rajta; különben {@code v * dt} pixelt halad
     * felé. Célba éréskor {@link Status#LEAVING_UP} állapotban balra fordul
     * ({@link Status#LEAVING_LEFT}, cél x = -25, vagyis a pálya bal szélén túl),
     * {@link Status#LEAVING_LEFT} állapotban eltávolításra jelöli magát,
     * {@link Status#QUEUEING} állapotban pedig semmi nem történik.
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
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

    /**
     * Kirajzolja a vásárlót, sorban állás közben a teljesítés állását is.
     * <p>
     * Ha a kép nem töltődött be, bíbor téglalapot rajzol helyette. Sorban állás
     * közben a feje fölé fekete, félkövér Arial betűvel kiírja a
     * {@code kapott/összes} darabszámot.
     * @param g a rajzoláshoz használt grafikus kontextus
     */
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
