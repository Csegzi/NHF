package nhf.quest;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * A küldetések sorrendjét és az aktuális küldetést kezelő osztály.
 *
 * <p>A küldetések rögzített listában, egymás után következnek: egyszerre mindig
 * csak egy aktív, és amikor teljesül vagy elbukik, a következő indul. A
 * játékvilág a medve megölését, a fa kivágását és a hús eladását a
 * {@link #onEvent(QuestType)} metóduson keresztül jelzi, az időt pedig az
 * {@link #update(double)} lépteti.
 */
public class QuestManager {
    /** A küldetések rögzített sorrendű listája. */
    private List<Quest> quests;
    /** Az aktuális küldetés indexe; ha eléri a lista méretét, nincs több küldetés. */
    private int currentIdx;

    /**
     * Létrehozza a három alapküldetést, és elindítja az elsőt.
     *
     * <p>A sorrend: 8 medve megölése, 7 hús eladása, majd 3 fa kivágása,
     * mindegyik 90 másodperc alatt.
     */
    public QuestManager(){
        currentIdx=0;
        quests = new ArrayList<>();
        quests.add(new Quest(QuestType.KILL_BEARS,90,8));
        quests.add(new Quest(QuestType.SELL_MEAT, 90, 7));
        quests.add(new Quest(QuestType.CHOP_TREES, 90, 3));
        getCurrent().start();
    }

    /** Továbblép a következő küldetésre, és elindítja, ha van még ilyen. */
    public void next(){
        currentIdx++;
        if(currentIdx<quests.size()){
            getCurrent().start();
        }
    }

    /**
     * Visszaadja az aktuális küldetés indexét.
     *
     * @return az aktuális index, a küldetések számával egyenlő, ha már nincs több küldetés
     */
    public int getCurrentIdx(){
        return currentIdx;
    }

    /**
     * Beállítja az aktuális küldetés indexét, mentés betöltésekor használatos.
     *
     * <p>Nem indítja el a küldetést és nem ellenőrzi az indexet, a küldetések
     * állapotát a hívónak kell visszaállítania.
     *
     * @param i az új index
     */
    public void setCurrentIdx(int i){
        currentIdx = i;
    }

    /**
     * Visszaadja az aktuális küldetést.
     *
     * @return az aktuális küldetés, vagy {@code null}, ha minden küldetés lezárult
     */
    public Quest getCurrent(){
        if(currentIdx>=quests.size()){
            return null;
        }
        return quests.get(currentIdx);
    }

    /**
     * Továbbítja a játékeseményt az aktuális küldetésnek, ha van ilyen.
     *
     * @param t a bekövetkezett esemény típusa
     */
    public void onEvent(QuestType t){
        if(getCurrent()!=null){
            getCurrent().onEvent(t);
        }
    }

    /**
     * Lépteti az aktuális küldetés idejét, és lezárulás esetén továbblép a következőre.
     *
     * <p>A visszatérési érték csak a sikeres teljesítést jelzi, mert a játékvilág
     * ilyenkor szintlépést ad a játékosnak; elbukott küldetés után is továbblép,
     * de {@code false} értékkel tér vissza.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     * @return {@code true}, ha az aktuális küldetés ebben a lépésben teljesült, egyébként {@code false}
     */
    public boolean update(double dt){
        if(getCurrent()!=null){
            getCurrent().update(dt);
            if(getCurrent().isFailed()){
                next();
            }else if(getCurrent().isCompleted()){
                next();
                return true;
            }
        }
        return false;
    }
    
    /**
     * Visszaadja az összes küldetést.
     *
     * <p>A lista nem módosítható, így kívülről nem lehet küldetést hozzáadni vagy
     * törölni, az egyes küldetések állapota viszont a settereikkel visszaállítható.
     *
     * @return a küldetések nem módosítható nézete
     */
    public List<Quest> getQuests(){
        return Collections.unmodifiableList(quests);
    }
}
