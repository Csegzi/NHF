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

    protected void moveTowards(double dx, double dy, double dt){
        setDirection(dx, dy);
        if(xblock){
            if(dodgeY==0){
                if(dy>=0){
                    dodgeY=1;
                }else{
                    dodgeY=-1;
                }
            }
            setDirection(Math.signum(dx), dodgeY);
        }else{
            dodgeY=0;
        }
        if(yblock){
            if(dodgeX==0){
                if(dx>=0){
                    dodgeX=1;
                }else{
                    dodgeX=-1;
                }
            }
            setDirection(dodgeX,Math.signum(dy));
        }else{
            dodgeX=0;
        }
        x=x+dirX*v*dt;
        y=y+dirY*v*dt;
    }
}
