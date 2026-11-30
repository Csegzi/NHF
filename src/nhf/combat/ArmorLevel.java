package nhf.combat;

public class ArmorLevel {
    int protection;
    int price;

    public ArmorLevel(int prot, int price){
        this.protection = prot;
        this.price = price;
    }

    public int getProtection(){
        return protection;
    }

    public int getPrice(){
        return price;
    }
}
