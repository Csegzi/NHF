package nhf.quest;

/**
 * Egy időkorlátos küldetés, amelyben adott idő alatt adott számú eseményt kell teljesíteni.
 *
 * <p>A küldetés egyszerű állapotgépként működik ({@link State}): létrehozáskor
 * {@link State#WAITING}, a {@link #start()} után {@link State#ACTIVE}, majd
 * {@link State#COMPLETED}, ha a haladás eléri a célt, vagy {@link State#FAILED},
 * ha előbb lejár az idő. Az eseményeket a {@link QuestManager} továbbítja, és
 * csak aktív küldetés számolja őket. A setterekre a mentés visszatöltésekor van
 * szükség.
 */
public class Quest {
    /** A küldetés típusa, vagyis hogy milyen eseményeket számol. */
    private final QuestType type;
    /** A teljesítésre adott teljes idő másodpercben. */
    private final double time;
    /** A hátralévő idő másodpercben; a {@link #start()} állítja a teljes időre, és csak aktív állapotban csökken. */
    private double timeLeft;
    /** A teljesítéshez szükséges események száma. */
    private final int target;
    /** Az eddig beszámított események száma. */
    private int current;
    /** A küldetés aktuális állapota. */
    private State state;
    /** A küldetés lehetséges állapotai, a küldetéstáblázatban megjelenő magyar felirattal. */
    public enum State{
        /** Még nem indult el, sorra vár. */ WAITING("Hátra van"),/** Folyamatban van, az idő fogy, és az események számítanak. */ ACTIVE("Folyamatban"),/** A cél az idő lejárta előtt teljesült. */ COMPLETED("Teljesítve"),/** Az idő a cél elérése előtt lejárt. */ FAILED("Elbukva");
        /** A felhasználói felületen megjelenő magyar felirat. */
        private String label;
        /**
         * Létrehoz egy állapotot a megadott felirattal.
         *
         * @param l a megjelenítendő felirat
         */
        private State(String l){label = l;}
        /**
         * Visszaadja az állapot magyar feliratát.
         *
         * @return a felirat, például {@code "Folyamatban"}
         */
        public String getLabel(){return label;}
    }

    /**
     * Létrehoz egy várakozó állapotú küldetést.
     *
     * <p>Az idő és a haladás csak a {@link #start()} hívásakor indul.
     *
     * @param type a küldetés típusa, vagyis a számolt esemény
     * @param time a teljesítésre adott idő másodpercben
     * @param target a teljesítéshez szükséges események száma
     */
    public Quest(QuestType type, double time, int target){
        this.type = type;
        this.time = time;
        this.target = target;
        state = State.WAITING;
    }

    /**
     * Visszaadja a küldetés típusát.
     *
     * @return a küldetés típusa
     */
    public QuestType getType(){
        return type;
    }

    /**
     * Beállítja a hátralévő időt, mentés betöltésekor használatos.
     *
     * @param t a hátralévő idő másodpercben
     */
    public void setTimeLeft(double t){
        timeLeft =t;
    }

    /**
     * Beállítja a küldetés állapotát, mentés betöltésekor használatos.
     *
     * @param s az új állapot
     */
    public void setState(State s){
        state = s;
    }

    /**
     * Beállítja a küldetés haladását, mentés betöltésekor használatos.
     *
     * @param c az eddig beszámított események száma
     */
    public void setCurrent(int c){
        current =c;
    }

    /**
     * Visszaadja a teljesítésre adott teljes időt.
     *
     * @return a teljes idő másodpercben
     */
    public double getTime(){
        return time;
    }

    /**
     * Visszaadja a hátralévő időt.
     *
     * @return a hátralévő idő másodpercben
     */
    public double getTimeLeft(){
        return timeLeft;
    }

    /**
     * Megadja, hogy a küldetés teljesült-e.
     *
     * @return {@code true}, ha az állapot {@link State#COMPLETED}
     */
    public boolean isCompleted(){
        return state == State.COMPLETED;
    }
    
    /**
     * Megadja, hogy a küldetés elbukott-e.
     *
     * @return {@code true}, ha az állapot {@link State#FAILED}
     */
    public boolean isFailed(){
        return state == State.FAILED;
    }

    /**
     * Visszaadja a küldetés aktuális állapotát.
     *
     * @return az aktuális állapot
     */
    public State getState(){
        return state;
    }

    /**
     * Visszaadja az eddig beszámított események számát.
     *
     * @return a küldetés haladása
     */
    public int getCurrent(){
        return current;
    }

    /**
     * Visszaadja a teljesítéshez szükséges események számát.
     *
     * @return a cél darabszám
     */
    public int getTarget(){
        return target;
    }

    /** Elindítja a küldetést: aktív állapotba teszi, nullázza a haladást, és a hátralévő időt a teljes időre állítja. */
    public void start(){
        state = State.ACTIVE;
        current = 0;
        timeLeft = time;
    }

    /**
     * Csökkenti a hátralévő időt az eltelt idővel, és lejáratkor elbukottá teszi a küldetést.
     *
     * <p>Csak aktív állapotban van hatása.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    public void update(double dt){
        if(state == State.ACTIVE){
            timeLeft-=dt;
            if(timeLeft<=0){
                state = State.FAILED;
            }
        }
    }

    /**
     * Beszámít egy játékeseményt, ha az a küldetés típusának felel meg.
     *
     * <p>Csak aktív küldetésnél számol. Ha a haladás eléri a célt, a küldetés
     * teljesültté válik.
     *
     * @param t a bekövetkezett esemény típusa
     */
    public void onEvent(QuestType t){
        if(state==State.ACTIVE && t == type){
            current++;
            if(current==target){
                state = State.COMPLETED;
            }
        }
    }
}
