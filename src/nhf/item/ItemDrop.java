package nhf.item;

import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Graphics2D;

import nhf.entity.Entity;
import nhf.ui.Assets;

/**
 * A földön heverő tárgy, amelyet a játékos rálépve a hátizsákjába tesz, ha van benne hely.
 *
 * <p>Ilyen tárgy esik ki az elejtett medvéből (nyers hús) és a kivágott fából
 * (fa), a játékos halálakor pedig a hátizsák teljes tartalma a földre kerül. A
 * statikus {@link #draw(Graphics2D, double, double, ItemType)} metódus a
 * tárgyikonokat a játékos által cipelt tárgyakhoz is kirajzolja.
 */
public class ItemDrop extends Entity {
    /** A földön heverő tárgyak és a tárgyikonok szélessége pixelben. */
    public static final double ITEM_WIDTH = 20;
    /** A földön heverő tárgyak és a tárgyikonok magassága pixelben. */
    public static final double ITEM_HEIGHT = 20;

    /** A nyers hús tartalékszíne, ha a képe nem töltődött be. */
    public static final Color RAW_MEAT_COLOR = new Color(255,111,111);
    /** A darált hús tartalékszíne, ha a képe nem töltődött be. */
    public static final Color GROUND_MEAT_COLOR = new Color(255,1,90);
    /** A sült hús tartalékszíne, ha a képe nem töltődött be. */
    public static final Color COOKED_MEAT_COLOR = new Color(151,93,93);
    /** A fa tartalékszíne, ha a képe nem töltődött be. */
    public static final Color WOOD_COLOR = new Color(96,59,42);
    /**
     * A deszka tartalékszíne, ha a képe nem töltődött be.
     *
     * <p>A fejlesztési zónák a deszkaárat is ezzel a színnel írják ki.
     */
    public static final Color PLANK_COLOR = new Color(186,140,99);

    /** A tárgy típusa; felvételkor ez kerül a hátizsákba. */
    private final ItemType type;

    /**
     * Létrehoz egy földön heverő tárgyat a megadott helyen, {@link #ITEM_WIDTH} x {@link #ITEM_HEIGHT} pixel méretben.
     *
     * @param x a tárgy bal felső sarkának x koordinátája pixelben
     * @param y a tárgy bal felső sarkának y koordinátája pixelben
     * @param i a tárgy típusa
     */
    public ItemDrop(double x, double y, ItemType i){
        super(x,y,ITEM_WIDTH,ITEM_HEIGHT);
        type = i;
    }

    /**
     * Megadja, hogy a tárgy akadály-e; a földön heverő tárgyon a szereplők átmehetnek.
     *
     * @return mindig {@code false}
     */
    @Override 
    public boolean isSolid(){
        return false;
    }

    /**
     * Megadja, hogy a tárgy mozgó entitás-e; a földön heverő tárgy egy helyben marad.
     *
     * @return mindig {@code false}
     */
    @Override 
    public boolean isMovable(){
        return false;
    }

    /**
     * Visszaadja a tárgy típusát.
     *
     * @return a tárgy típusa
     */
    public ItemType getType(){
        return type;
    }

    /**
     * Frissíti a tárgyat; a földön heverő tárgynak nincs időfüggő viselkedése, ezért nem csinál semmit.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    @Override 
    public void update(double dt){
        //empty
    }

    /**
     * Kirajzolja a megadott típusú tárgy ikonját a megadott helyre, {@link #ITEM_WIDTH} x {@link #ITEM_HEIGHT} pixel méretben.
     *
     * <p>Azért statikus, mert a játékos által cipelt tárgyak és pénz kirajzolásához
     * is ezt használja a játék. Ha a típus képe nem töltődött be, a típus
     * tartalékszínével kitöltött, sötét keretes négyzetet rajzol.
     *
     * @param g a rajzoláshoz használt grafikus kontextus
     * @param x az ikon bal felső sarkának x koordinátája pixelben
     * @param y az ikon bal felső sarkának y koordinátája pixelben
     * @param i a kirajzolandó tárgy típusa
     */
    public static void draw(Graphics2D g, double x, double y, ItemType i){
        switch(i){
            case RAW_MEAT:{
                if(Assets.RAW_MEAT == null){
                    g.setColor(RAW_MEAT_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.RAW_MEAT, (int)x, (int)y,(int)ItemDrop.ITEM_WIDTH,(int)ITEM_WIDTH,null);
                }
                break;
            }
            case WOOD:{
                if(Assets.WOOD == null){
                    g.setColor(WOOD_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.WOOD, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case GROUND_MEAT:{
                if(Assets.GROUND_MEAT == null){
                    g.setColor(GROUND_MEAT_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.GROUND_MEAT, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case COOKED_MEAT:{
                if(Assets.COOKED_MEAT == null){
                    g.setColor(COOKED_MEAT_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.COOKED_MEAT, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case PLANK:{
                if(Assets.PLANK == null){
                    g.setColor(PLANK_COLOR);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.PLANK, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
            case MONEY:{
                if(Assets.PLANK == null){
                    g.setColor(Color.GREEN);
                    g.fillRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                    g.setColor(new Color(84,45,45));
                    g.setStroke(new BasicStroke(2));
                    g.drawRect((int)x, (int)y, (int)ItemDrop.ITEM_WIDTH, (int)ItemDrop.ITEM_HEIGHT);
                }else{
                    g.drawImage(Assets.MONEY, (int)x, (int)y,(int)ITEM_WIDTH,(int)ITEM_HEIGHT,null);
                }
                break;
            }
        }
    }
 
    /**
     * Kirajzolja a tárgyat a saját helyén a {@link #draw(Graphics2D, double, double, ItemType)} metódussal.
     *
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    public void render(Graphics2D g){
        draw(g,x,y,type);
    } 
}
