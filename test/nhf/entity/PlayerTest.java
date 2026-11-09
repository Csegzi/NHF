package nhf.entity;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

public class PlayerTest {
    @Test
    public void testsIfNormalizationWorks(){
        Player p = new Player(0,0,50,100);
        p.setDirection(1, 1);
        p.update(1);
        double s = Math.sqrt(p.getX()*p.getX()+p.getY()*p.getY());
        assertEquals(200,s,0.001);
    }
}
