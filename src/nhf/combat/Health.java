package nhf.combat;

public class Health {

    private double max;
    private double current;

    public Health(double m, double c){
        max = m;
        current = c;
    }

    public void damage(double dmg){
        current = Math.max(current - dmg,0);
    }
    public void heal(double heal){
        current = Math.min(current+heal,max);
    }
    public boolean isDead(){
        return current<=0;
    }
    public double getRatio(){
        return current/max;
    }
    public double getCurrent() {
        return current;
    }

    public void setCurrent(double c){
        current = c;
    }
    
    public double getMax(){
        return max;
    }
    public void setMax(double addition){
        max += addition;
    }
}
