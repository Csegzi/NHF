package nhf.combat;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

public class HealthTest {
    Health hp;
    @BeforeEach 
    public void init(){
        hp = new Health(100,100);
    }
    @Test
    public void damageStopsAtZero(){
        hp.damage(50);
        hp.damage(60);
        assertEquals(0, hp.getCurrent(),0.1);
    }
    @Test 
    public void healStopsAtMax(){
        hp.damage(50);
        hp.heal(60);
        assertEquals(hp.getMax(), hp.getCurrent(),0.1);
    }
    @Test
    public void zeroHealthEqualsDeath(){
        hp.damage(110);
        assertEquals(true,hp.isDead());
    }
}
