package nhf.station;

import nhf.entity.Entity;
import java.awt.Graphics2D;
import java.awt.Color;
import nhf.item.ItemType;
import nhf.ui.Assets;
import nhf.world.Zone;

/**
 * Feldolgozó gép, amely a bemeneti tárgyakat munkaidő alatt egyenként kimeneti tárgyakká alakítja.
 *
 * <p>A játékos a bemeneti zónába lépve leadja a hátizsákjában lévő bemeneti
 * tárgyakat, a kimeneti zónába lépve pedig felveszi a kész termékeket. A gép csak
 * akkor dolgozik, ha van bemenete és a kimeneti tára nincs tele; egy darab
 * elkészítése {@link #getWorkTime()} másodpercig tart. A játékban három ilyen gép
 * van: a daráló nyers húsból darált húst, a kemence darált húsból sült húst, a
 * fűrészmalom fából deszkát készít.
 */
public class Machine extends Entity {
    /**
     * A gép fajtája ({@code "Grounder"}, {@code "Furnace"} vagy {@code "Sawmill"}); ez alapján választja ki a kirajzolás a képet.
     */
    private String type;
    /** A gép által feldolgozott bemeneti tárgytípus. */
    private ItemType input;
    /** A gép által előállított kimeneti tárgytípus. */
    private ItemType output;
    /** Egy darab feldolgozásának ideje másodpercben; minden gépnél 5. */
    private double workTime = 5;
    /** Az aktuális darab feldolgozásával eddig eltelt idő másodpercben. */
    private double progress;
    /** A gépben feldolgozásra váró bemeneti tárgyak száma. */
    private int inputCount=0;
    /** A gépben felvételre váró kész tárgyak száma. */
    private int outputCount=0;
    /** A gépben egyszerre tárolható bemeneti tárgyak maximális száma. */
    private int maxInput;
    /** A gépben egyszerre tárolható kész tárgyak maximális száma; ha betelik, a gép leáll. */
    private int maxOutput;
    /** Az a terület, ahová belépve a játékos leadja a bemeneti tárgyakat. */
    private Zone inputZone;
    /** Az a terület, ahová belépve a játékos felveszi a kész tárgyakat. */
    private Zone outputZone;

    /**
     * Létrehoz egy üres, álló gépet.
     *
     * @param x a gép bal felső sarkának x koordinátája pixelben
     * @param y a gép bal felső sarkának y koordinátája pixelben
     * @param w a gép szélessége pixelben
     * @param h a gép magassága pixelben
     * @param i a feldolgozott bemeneti tárgytípus
     * @param o az előállított kimeneti tárgytípus
     * @param mi a tárolható bemeneti tárgyak maximális száma
     * @param mo a tárolható kész tárgyak maximális száma
     * @param iz a bemeneti zóna, ahol a játékos leadja a tárgyakat
     * @param oz a kimeneti zóna, ahol a játékos felveszi a kész tárgyakat
     * @param type a gép fajtája ({@code "Grounder"}, {@code "Furnace"} vagy {@code "Sawmill"})
     */
    public Machine(double x, double y, double w, double h, ItemType i, ItemType o, int mi, int mo, Zone iz, Zone oz, String type){
        super(x,y,w,h);
        input = i;
        output = o;
        maxInput = mi;
        maxOutput = mo;
        inputZone = iz;
        outputZone = oz;
        this.type = type;
    }

    /**
     * Visszaadja az aktuális darab feldolgozásával eddig eltelt időt.
     *
     * @return az eltelt idő másodpercben
     */
    public double getProgress(){
        return progress;
    }

    /**
     * Beállítja az aktuális darab feldolgozásával eltelt időt; a mentés visszatöltésekor használja a játék.
     *
     * @param prog az eltelt idő másodpercben
     */
    public void setProgress(double prog){
        progress = prog;
    }

    /**
     * Visszaadja a gép által feldolgozott tárgytípust.
     *
     * @return a bemeneti tárgytípus
     */
    public ItemType getInputType(){
        return input;
    }

    /**
     * Visszaadja a gép által előállított tárgytípust.
     *
     * @return a kimeneti tárgytípus
     */
    public ItemType getOutputType(){
        return output;
    }

    /**
     * Visszaadja egy darab feldolgozásának idejét.
     *
     * @return a munkaidő másodpercben
     */
    public double getWorkTime(){
        return workTime;
    }

    /**
     * Visszaadja a feldolgozásra váró bemeneti tárgyak számát.
     *
     * @return a gépben lévő bemeneti tárgyak száma
     */
    public int getInputCount(){
        return inputCount;
    }

    /**
     * Beállítja a feldolgozásra váró bemeneti tárgyak számát; a mentés visszatöltésekor használja a játék.
     *
     * @param count a bemeneti tárgyak új száma
     */
    public void setInputCount(int count){
        inputCount = count;
    }

    /**
     * Visszaadja a felvételre váró kész tárgyak számát.
     *
     * @return a gépben lévő kész tárgyak száma
     */
    public int getOutputCount(){
        return outputCount;
    }

    /**
     * Beállítja a felvételre váró kész tárgyak számát; a mentés visszatöltésekor használja a játék.
     *
     * @param count a kész tárgyak új száma
     */
    public void setOutputCount(int count){
        outputCount = count;
    }

    /**
     * Eggyel csökkenti a kész tárgyak számát, amikor a játékos felvesz egyet.
     *
     * <p>Nem ellenőrzi, hogy a szám nulla alá csökken-e; ezt a hívónak kell biztosítania.
     */
    public void decreaseOutputCount(){
        outputCount--;
    }

    /**
     * Visszaadja a tárolható bemeneti tárgyak maximális számát.
     *
     * @return a bemeneti tár mérete
     */
    public int getMaxInput(){
        return maxInput;
    }

    /**
     * Visszaadja a tárolható kész tárgyak maximális számát.
     *
     * @return a kimeneti tár mérete
     */
    public int getMaxOutput(){
        return maxOutput;
    }

    /**
     * Visszaadja a bemeneti zónát.
     *
     * @return az a zóna, ahol a játékos leadja a bemeneti tárgyakat
     */
    public Zone getInputZone(){
        return inputZone;
    }

    /**
     * Visszaadja a kimeneti zónát.
     *
     * @return az a zóna, ahol a játékos felveszi a kész tárgyakat
     */
    public Zone getOutputZone(){
        return outputZone;
    }

    /**
     * Visszaadja az aktuális darab elkészültségét a munkaidőhöz viszonyítva.
     *
     * @return 0 és 1 közötti arány; ebből számolja a kirajzolás a folyamatjelző hosszát
     */
    public double getProgressRatio(){
        return progress/workTime;
    }

    /**
     * Befogad legfeljebb {@code amount} darab bemeneti tárgyat, a bemeneti tár szabad helyéig.
     *
     * <p>A visszatérési érték alapján a hívó pontosan annyi tárgyat vesz ki a játékos
     * hátizsákjából, amennyit a gép befogadott.
     *
     * @param amount a leadni kívánt tárgyak száma
     * @return a ténylegesen befogadott tárgyak száma
     */
    public int acceptInput(int amount){
        if(inputCount+amount>=maxInput){
            int accepted = maxInput-inputCount;
            inputCount = maxInput;
            return accepted;
        }
        inputCount+=amount;
        return amount;
    }

    /**
     * Előrehaladtatja a feldolgozást az eltelt idővel.
     *
     * <p>Ha nincs bemenet, vagy a kimeneti tár tele van, a haladás nullázódik.
     * Egyébként amikor a haladás eléri a munkaidőt, egy bemeneti tárgyból egy kész
     * tárgy lesz, és a munkaidőn felüli maradék idő átkerül a következő darabra. Egy
     * frissítés legfeljebb egy darabot készít el.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    @Override 
    public void update(double dt){
        if(inputCount == 0 || outputCount == maxOutput){
            progress = 0;
        }else{
            progress += dt;
            if(progress>=workTime){
                inputCount--;
                outputCount++;
                progress -= workTime;
            }
        }

        
    }

    /**
     * Kirajzolja a gépet a fajtájának megfelelő képpel, mellette a folyamatjelzőt, valamint a két zónát.
     *
     * <p>Ha a kép nem töltődött be, a fajtára jellemző színű téglalapot rajzol. Az 5
     * pixel széles, függőleges folyamatjelző a gép jobb oldalán csak akkor látszik,
     * ha egy darab feldolgozása folyamatban van. A bemeneti és a kimeneti zóna félig
     * átlátszó zöld téglalapként jelenik meg.
     *
     * @param g a rajzoláshoz használt grafikus kontextus
     */
    @Override 
    public void render(Graphics2D g){
        switch(type){
            case "Grounder":{
                if(Assets.GROUNDER == null){
                    g.setColor(Color.GRAY);
                    g.fillRect((int)x,(int)y,(int)width,(int)height);
                }else{
                    g.drawImage(Assets.GROUNDER, (int)x, (int)y,(int)width,(int)height,null);
                }
                break;
            }
            case "Furnace":{
                if(Assets.FURNACE == null){
                    g.setColor(Color.DARK_GRAY);
                    g.fillRect((int)x,(int)y,(int)width,(int)height);
                }else{
                    g.drawImage(Assets.FURNACE, (int)x, (int)y,(int)width,(int)height,null);
                }
                break;
            }
            case "Sawmill":{
                if(Assets.SAWMILL == null){
                    g.setColor(Color.ORANGE);
                    g.fillRect((int)x,(int)y,(int)width,(int)height);
                }else{
                    g.drawImage(Assets.SAWMILL, (int)x, (int)y,(int)width,(int)height,null);
                }
            }
        }
        if(getProgressRatio()!=0){
            g.setColor(Color.GRAY);
            g.fillRect((int)(x+width+5),(int)y,5,(int)height);
            g.setColor(Color.GREEN);
            g.fillRect((int)(x+width+5),(int)y,5,(int)(height*getProgressRatio()));
        }
        g.setColor(new Color(0,255,0,99));
        g.fillRect((int)inputZone.getX(),(int)inputZone.getY(),(int)inputZone.getWidth(),(int)inputZone.getHeight());
        g.fillRect((int)outputZone.getX(),(int)outputZone.getY(),(int)outputZone.getWidth(),(int)outputZone.getHeight());
    }

}
