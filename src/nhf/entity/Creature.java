package nhf.entity;

public abstract class Creature extends Entity {
    protected boolean xblock = false;
    protected boolean yblock = false;
    protected double dodgeX=0;
    protected double dodgeY=0;
    protected double v; 
    protected double dirX;
    protected double dirY;

    public Creature(double x, double y, double width, double height, double v){
        super(x,y,width,height);
        this.v = v;
    }

    public void setDirection(double dX, double dY) {
        double ilength = Math.sqrt(dX * dX + dY * dY);
        if (ilength != 0) {
            // normalizacio, iranyvektor hosssza 1
            dirX = dX / ilength;
            dirY = dY / ilength;
        } else {
            dirX = 0;
            dirY = 0;
        }
    }

    @Override
    public boolean isMovable(){
        return true;
    }

    public double getDirX() {
        return dirX;
    }

    public double getDirY() {
        return dirY;
    }

    public void setBlockedX(boolean x){
        xblock = x;
    }

    public void setBlockedY(boolean y){
        yblock = y;
    }
}
