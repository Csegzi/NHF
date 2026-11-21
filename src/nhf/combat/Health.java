package nhf.combat;

public class Health {
    public static final double BAR_WIDTH = 70;
    public static final double BAR_HEIGHT = 5;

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
    public double getRation(){
        return current/max;
    }
    public double getCurrent() {
        return current;
    }
    public double getMax(){
        return max;
    }
    public void setMax(double addition){
        max += addition;
    }
}
