package nhf.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class PlayerTest {
    @Test
    public void testsIfNormalizationWorks(){
        Player p = new Player(0,0,50,100);
        p.setDirection(1, 1);
        p.update(1);
        double s = Math.sqrt(p.getX()*p.getX()+p.getY()*p.getY());
        assertEquals(200,s,0.001);
    }

    @Test 
    public void spendMoneyTest(){
        Player p = new Player(0,0,50,100);
        p.addMoney(50);
        assertEquals(50, p.getMoney());
        boolean success = p.spendMoney(100);
        assertEquals(success, false);
        assertEquals(50, p.getMoney());
        boolean success2 = p.spendMoney(30);
        assertEquals(success2, true);
        assertEquals(20, p.getMoney());

    }

    @Test
    public void swordLevelWorks(){
        Player p = new Player(0, 0, 50, 100);
        p.setSwordLevel(3);
        assertEquals(p.getSword().getDamage(), 15, 0.1);
        p.setAxeLevel(0);
        assertEquals(p.getAxe(), null);
        assertEquals(p.getBackpack().getCapacity(), 10);
        assertEquals(p.getHealth().getMax(), 100,0.1);
        p.addLevel();
        assertEquals(p.getBackpack().getCapacity(), 15);
        assertEquals(p.getHealth().getMax(), 120,0.1);
    }
}
