package nhf.combat;

/**
 * Fegyver, amely adott sebzéssel, hatótávval és újratöltési idővel támad.
 *
 * <p>Egy támadás után a fegyver {@link #getCooldown()} másodpercig nem
 * használható; a hátralévő időt az {@link #update(double)} csökkenti. A játékos
 * kardja és fejszéje, a kutya harapása, a medve karma és a tornyok is ezt
 * használják. A hatótávot a fegyver maga nem ellenőrzi, azt a hívó veti össze a
 * célpont távolságával.
 */
public class Weapon {
    /** Egy találat sebzése életerőpontban. */
    double damage;
    /** A fegyver hatótávja pixelben. */
    double range;
    /** Két támadás között szükséges várakozási idő másodpercben. */
    double cooldown; //mp
    /** A következő támadásig hátralévő idő másodpercben; 0, ha a fegyver támadhat. */
    double cooldownLeft;

    /**
     * Létrehoz egy azonnal használható fegyvert.
     *
     * @param dmg egy találat sebzése életerőpontban
     * @param r a hatótáv pixelben
     * @param cd a két támadás között szükséges idő másodpercben
     */
    public Weapon(double dmg,double r,double cd){
        damage = dmg;
        range = r;
        cooldown = cd;
    }

    /**
     * Visszaadja egy találat sebzését.
     *
     * @return a sebzés életerőpontban
     */
    public double getDamage(){
        return damage;
    }

    /**
     * Visszaadja a fegyver hatótávját.
     *
     * @return a hatótáv pixelben
     */
    public double getRange(){
        return range;
    }

    /**
     * Visszaadja a két támadás között szükséges időt.
     *
     * @return az újratöltési idő másodpercben
     */
    public double getCooldown(){
        return cooldown;
    }

    /**
     * Visszaadja a következő támadásig hátralévő időt.
     *
     * @return a hátralévő idő másodpercben
     */
    public double getCooldownLeft(){
        return cooldownLeft;
    }

    /**
     * Csökkenti a hátralévő újratöltési időt az eltelt idővel, legfeljebb 0-ig.
     *
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
    public void update(double dt){
        cooldownLeft = Math.max(0, cooldownLeft-dt);
    }

    /**
     * Megadja, hogy a fegyver támadhat-e.
     *
     * @return {@code true}, ha az újratöltési idő lejárt
     */
    public boolean canAttack(){
        return cooldownLeft<=0;
    }

    /**
     * Elindít egy támadást célpont nélkül, ha a fegyver kész.
     *
     * <p>Siker esetén elindítja az újratöltést. A tornyok így lőnek: a sebzést nem a
     * fegyver, hanem a kilőtt {@link Projectile} okozza.
     *
     * @return {@code true}, ha a támadás megtörtént
     */
    public boolean tryFire(){
        if(canAttack()){
            cooldownLeft = cooldown;
            return true;
        }
        return false;
    }

    /**
     * Megtámadja és sebzi a célpontot, ha a fegyver kész.
     *
     * <p>A hatótávot nem ellenőrzi, azt a hívónak kell.
     *
     * @param target a megtámadott objektum
     * @return {@code true}, ha a támadás megtörtént és a célpont sebzést kapott
     */
    public boolean attack(Damageable target){
        if(tryFire()){
            target.getHealth().damage(damage);
            return true;
        }
        return false;
    }
}
