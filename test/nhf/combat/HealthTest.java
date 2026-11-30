package nhf.combat;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/** A {@link Health} életerő-kezelés határeseteit ellenőrző tesztek. */
public class HealthTest {
    /** Alapértelmezett konstruktor, a JUnit hozza létre a tesztosztály példányát. */
    public HealthTest() {
    }

    /** A tesztelt életerő-objektum, amely minden teszt előtt újra létrejön. */
    Health hp;
    /** Minden teszt előtt új, 100 maximális és 100 aktuális életerejű objektumot hoz létre. */
    @BeforeEach 
    public void init(){
        hp = new Health(100,100);
    }
    /** Ellenőrzi, hogy a sebzés nem viheti nulla alá az életerőt. */
    @Test
    public void damageStopsAtZero(){
        hp.damage(50);
        hp.damage(60);
        assertEquals(0, hp.getCurrent(),0.1);
    }
    /** Ellenőrzi, hogy a gyógyítás nem viheti a maximum fölé az életerőt. */
    @Test 
    public void healStopsAtMax(){
        hp.damage(50);
        hp.heal(60);
        assertEquals(hp.getMax(), hp.getCurrent(),0.1);
    }
    /** Ellenőrzi, hogy a teljes életerőnél nagyobb sebzés után az objektum halottnak számít. */
    @Test
    public void zeroHealthEqualsDeath(){
        hp.damage(110);
        assertEquals(true,hp.isDead());
    }
}
