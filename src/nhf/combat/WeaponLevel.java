package nhf.combat;

public class WeaponLevel {
    private Weapon weapon;
    private int price;

    public WeaponLevel(Weapon w, int p){
        weapon = w;
        price = p;
    }

    public Weapon getWeapon(){
        return weapon;
    }

    public int getPrice(){
        return price;
    }
}
