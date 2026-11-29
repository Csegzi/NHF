package nhf.quest;

public enum QuestType {
    KILL_BEARS("Medvék megölése"),CHOP_TREES("Fák kivágása"),SELL_MEAT("Hús eladása");
    private final String description;

    private QuestType(String d){description = d;}

    public String getDescription(){
        return description;
    }
}
