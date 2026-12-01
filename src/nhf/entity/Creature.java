package nhf.entity;

/**
 * Az önállóan mozgó lények közös absztrakt őse, ebből származik a Bear és a Dog.
 * A lény sebességgel és egységnyi hosszú irányvektorral rendelkezik, és a
 * moveTowards metódussal halad egy célirány felé. A metódus akadálykerülést is végez: ha az előző képkockában a
 * lény valamelyik tengely mentén elakadt, a másik tengely mentén oldalra kitér.
 * Az elakadást nem a lény érzékeli, hanem a világ: az ütközésfeloldás után
 * megnézi, hogy a lény akart-e mozogni egy tengelyen, de a koordinátája nem
 * változott, és ennek eredményét adja át.
 */
public abstract class Creature extends Entity {
    /**
     * Jelzi, hogy az előző frameben a lény x irányú mozgását valami blokkolta.
     */
    protected boolean xblock = false;
    /**
     * Jelzi, hogy az előző frameben a lény y irányú mozgását valami blokkolta.
     */
    protected boolean yblock = false;
    /**
     * Az y irányú elakadás kikerüléséhez választott vízszintes irány, értéke -1, 0 vagy 1.
     * A 0 azt jelenti, hogy nincs folyamatban kikerülés. Az irányt az elakadás
     * kezdetén egyszer rögzíti a moveTowards, és
     * addig megtartja, amíg az elakadás fennáll.
     */
    protected double dodgeX=0;
    /**
     * Az x irányú elakadás kikerüléséhez választott függőleges irány, értéke -1, 0 vagy 1.
     * A 0 azt jelenti, hogy nincs folyamatban kikerülés. Az irányt az elakadás
     * kezdetén egyszer rögzíti a moveTowards, és
     * addig megtartja, amíg az elakadás fennáll.
     */
    protected double dodgeY=0;
    /**
     * A lény mozgási sebessége.
     */
    protected double v; 
    /**
     * Az irányvektor x komponense; az irányvektor hossza 1, vagy álló lénynél 0.
     */
    protected double dirX;
    /**
     * Az irányvektor y komponense; az irányvektor hossza 1, vagy álló lénynél 0.
     */
    protected double dirY;

    /**
     * Létrehoz egy lényt a megadott pozícióval, mérettel és sebességgel.
     * @param x a bal felső sarok x koordinátája
     * @param y a bal felső sarok y koordinátája
     * @param width a szélesség
     * @param height a magasság
     * @param v a mozgási sebesség
     */
    public Creature(double x, double y, double width, double height, double v){
        super(x,y,width,height);
        this.v = v;
    }

    /**
     * Beállítja a mozgás irányát a megadott vektor normalizálásával.
     * A normalizálás miatt a creature sebessége iránytól függetlenül v.
     * Nullvektor esetén az irány 0 lesz, vagyis a lény megáll.
     * @param dX a kívánt irány x komponense, tetszőleges hosszal
     * @param dY a kívánt irány y komponense, tetszőleges hosszal
     */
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

    /**
     * A lények mindig mozgók, ezért az ütközéskezelő minden frissítés után
     * ellenőrzi a pozíciójukat.
     * @return mindig true
     */
    @Override
    public boolean isMovable(){
        return true;
    }

    /**
     * Visszaadja az irányvektor x komponensét.
     * A játékvilág ebből dönti el, hogy a lény akart-e vízszintesen mozogni.
     * @return az irányvektor x komponense
     */
    public double getDirX() {
        return dirX;
    }

    /**
     * Visszaadja a mozgási irányvektor y komponensét.
     * A játékvilág ebből dönti el, hogy a lény akart-e függőlegesen mozogni.
     * @return az irányvektor y komponense
     */
    public double getDirY() {
        return dirY;
    }

    /**
     * Beállítja, hogy a lény x irányú mozgása blokkolva van-e.
     * @param x true ha a lény az előző képkockában vízszintesen elakadt
     */
    public void setBlockedX(boolean x){
        xblock = x;
    }

    /**
     * Beállítja, hogy a lény y irányú mozgása blokkolva van-e.
     * @param y true, ha a lény az előző képkockában függőlegesen elakadt
     */
    public void setBlockedY(boolean y){
        yblock = y;
    }

    /**
     * Elmozdítja a lényt a megadott cél felé, elakadás esetén oldalra kitérve.
     * Alapesetben a célirányt normalizálja, és v*dt pixelt halad.
     * Ha az x tengelyen elakadt, a mozgás iránya a célirány vízszintes előjele és a
     * dodgeY lesz, vagyis átlósan csúszik az akadály mentén. A
     * kitérés iránya az elakadás kezdetekor a célirány függőleges előjele, és addig marad, amíg az elakadás tart.
     * Az y tengelyen elakadva ugyanez történik a dodgeX iránnyal. Ha mindkét tengelyen elakadt, az y
     * tengelyhez tartozó kitérés írja felül az irányt. Elakadás megszűnésekor a
     * kitérési irány nullázódik.
     * A metódus nem kezeli az ütközést, csak a pozíciót módosítja; a korrekciót a világ ütközéskezelője végzi utána.
     * @param dx a célirány x komponense
     * @param dy a célirány y komponense
     * @param dt az előző frissítés óta eltelt idő másodpercben
     */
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
