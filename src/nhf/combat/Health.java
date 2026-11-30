package nhf.combat;

public class Health {

    private double max;
    private double current;
    private int protection;

    public Health(double m, double c){
        max = m;
        current = c;
        protection = 0;
    }

    public void damage(double dmg){
        current = Math.max(current - (dmg*((double)(100-protection)/100.0)),0);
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
    public void addMax(double addition){
        max += addition;
    }

    public int getProtection(){
        return protection;
    }

    public void setProtection(int p){
        protection = p;
    }
}
