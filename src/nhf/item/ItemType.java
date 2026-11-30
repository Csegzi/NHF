package nhf.item;

public enum ItemType {
    WOOD(0),PLANK(0),RAW_MEAT(0),GROUND_MEAT(0),COOKED_MEAT(10),MONEY(0);
    private final int price;

    private ItemType(int price){
        this.price = price;
    }

    public int getPrice(){
        return price;
    }
}
