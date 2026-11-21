package nhf.combat;

public class Weapon {
    double damage;
    double range;
    double cooldown; //mp
    double cooldownLeft;

    public Weapon(double dmg,double r,double cd){
        damage = dmg;
        range = r;
        cooldown = cd;
    }

    public double getDamage(){
        return damage;
    }

    public double getRange(){
        return range;
    }

    public double getCooldown(){
        return cooldown;
    }

    public double getCooldownLeft(){
        return cooldownLeft;
    }

    public void update(double dt){
        cooldownLeft = Math.max(0, cooldownLeft-dt);
    }

    public boolean canAttack(){
        return cooldownLeft<=0;
    }

    public boolean attack(Damageable target){
        if(!canAttack()){
            return false;
        }
        target.getHealth().damage(damage);
        cooldownLeft = cooldown;
        return true;
    }
}
