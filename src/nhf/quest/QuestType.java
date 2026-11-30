package nhf.quest;

/** A küldetések típusai, amelyek egyben a küldetések által számolt játékeseményeket is jelölik. */
public enum QuestType {
    /** Egy medve megölése. */ KILL_BEARS("Medvék megölése"),/** Egy fa kivágása. */ CHOP_TREES("Fák kivágása"),/** Egy adag hús eladása a pultnál. */ SELL_MEAT("Hús eladása");
    /** A küldetés magyar nyelvű leírása a felhasználói felületen. */
    private final String description;

    /**
     * Létrehoz egy küldetéstípust a megadott leírással.
     *
     * @param d a megjelenítendő leírás
     */
    private QuestType(String d){description = d;}

    /**
     * Visszaadja a küldetéstípus magyar leírását.
     *
     * @return a leírás, például {@code "Medvék megölése"}
     */
    public String getDescription(){
        return description;
    }
}
