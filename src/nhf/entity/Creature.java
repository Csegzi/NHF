package nhf.entity;

/**
 * Az önállóan mozgó lények közös absztrakt őse, ebből származik a {@link Bear} és a {@link Dog}.
 * <p>
 * A lény sebességgel és egységnyi hosszú irányvektorral rendelkezik, és a
 * {@link #moveTowards(double, double, double)} metódussal halad egy célirány
 * felé. A metódus egyszerű akadálykerülést is végez: ha az előző képkockában a
 * lény valamelyik tengely mentén elakadt, a másik tengely mentén oldalra kitér.
 * <p>
 * Az elakadást nem a lény érzékeli, hanem a játékvilág: az ütközésfeloldás után
 * megnézi, hogy a lény akart-e mozogni egy tengelyen, de a koordinátája nem
 * változott, és ennek eredményét a {@link #setBlockedX(boolean)} és
 * {@link #setBlockedY(boolean)} hívásokkal adja át.
 * <p>
 * A {@link Player} nem ebből az osztályból származik, mert őt a bemenet
 * irányítja, nem saját célkövetés.
 */
public abstract class Creature extends Entity {
    /**
     * Jelzi, hogy az előző képkockában a lény x irányú mozgását akadály blokkolta.
     */
    protected boolean xblock = false;
    /**
     * Jelzi, hogy az előző képkockában a lény y irányú mozgását akadály blokkolta.
     */
    protected boolean yblock = false;
    /**
     * Az y irányú elakadás kikerüléséhez választott vízszintes irány, értéke -1, 0 vagy 1.
     * <p>
     * A 0 azt jelenti, hogy nincs folyamatban kikerülés. Az irányt az elakadás
     * kezdetén egyszer rögzíti a {@link #moveTowards(double, double, double)}, és
     * addig megtartja, amíg az elakadás fennáll, így a lény nem ingadozik oda-vissza
     * az akadály előtt.
     */
    protected double dodgeX=0;
    /**
     * Az x irányú elakadás kikerüléséhez választott függőleges irány, értéke -1, 0 vagy 1.
     * <p>
     * A 0 azt jelenti, hogy nincs folyamatban kikerülés. Az irányt az elakadás
     * kezdetén egyszer rögzíti a {@link #moveTowards(double, double, double)}, és
     * addig megtartja, amíg az elakadás fennáll.
     */
    protected double dodgeY=0;
    /**
     * A lény mozgási sebessége pixel/másodpercben.
     */
    protected double v; 
    /**
     * A mozgási irányvektor x komponense; az irányvektor hossza 1, vagy álló lénynél 0.
     */
    protected double dirX;
    /**
     * A mozgási irányvektor y komponense; az irányvektor hossza 1, vagy álló lénynél 0.
     */
    protected double dirY;

    /**
     * Létrehoz egy lényt a megadott pozícióval, mérettel és sebességgel.
     * @param x a bal felső sarok x koordinátája pixelben
     * @param y a bal felső sarok y koordinátája pixelben
     * @param width a szélesség pixelben
     * @param height a magasság pixelben
     * @param v a mozgási sebesség pixel/másodpercben
     */
    public Creature(double x, double y, double width, double height, double v){
        super(x,y,width,height);
        this.v = v;
    }

    /**
     * Beállítja a mozgás irányát a megadott vektor normalizálásával.
     * <p>
     * A normalizálás miatt a lény sebessége iránytól függetlenül {@link #v}, átlósan
     * sem gyorsabb. Nullvektor esetén az irány 0 lesz, vagyis a lény megáll.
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
     * {@inheritDoc}
     * <p>
     * A lények mindig mozgók, ezért az ütközéskezelő minden frissítés után
     * ellenőrzi a pozíciójukat.
     * @return mindig {@code true}
     */
    @Override
    public boolean isMovable(){
        return true;
    }

    /**
     * Visszaadja a mozgási irányvektor x komponensét.
     * <p>
     * A játékvilág ebből dönti el, hogy a lény akart-e vízszintesen mozogni.
     * @return az irányvektor x komponense
     */
    public double getDirX() {
        return dirX;
    }

    /**
     * Visszaadja a mozgási irányvektor y komponensét.
     * <p>
     * A játékvilág ebből dönti el, hogy a lény akart-e függőlegesen mozogni.
     * @return az irányvektor y komponense
     */
    public double getDirY() {
        return dirY;
    }

    /**
     * Beállítja, hogy a lény x irányú mozgása blokkolva van-e.
     * @param x {@code true}, ha a lény az előző képkockában vízszintesen elakadt
     */
    public void setBlockedX(boolean x){
        xblock = x;
    }

    /**
     * Beállítja, hogy a lény y irányú mozgása blokkolva van-e.
     * @param y {@code true}, ha a lény az előző képkockában függőlegesen elakadt
     */
    public void setBlockedY(boolean y){
        yblock = y;
    }

    /**
     * Elmozdítja a lényt a megadott célirány felé, elakadás esetén oldalra kitérve.
     * <p>
     * Alapesetben a célirányt normalizálja, és {@code v * dt} pixelt halad. Ha az x
     * tengelyen elakadt, a mozgás iránya a célirány vízszintes előjele és a
     * rögzített {@link #dodgeY} lesz, vagyis átlósan csúszik az akadály mentén. A
     * kitérés iránya az elakadás kezdetekor a célirány függőleges előjele (0 esetén
     * lefelé), és addig marad, amíg az elakadás tart. Az y tengelyen elakadva
     * ugyanez történik a {@link #dodgeX} iránnyal. Ha mindkét tengelyen elakadt, az y
     * tengelyhez tartozó kitérés írja felül az irányt. Elakadás megszűnésekor a
     * kitérési irány nullázódik.
     * <p>
     * A metódus nem kezeli az ütközést, csak a pozíciót módosítja; a korrekciót a
     * játékvilág ütközéskezelője végzi utána.
     * @param dx a célirány x komponense, például a célpont és a lény középpontjának különbsége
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
