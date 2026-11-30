package nhf.entity;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * A {@link Player} osztály egységtesztjei: mozgás, pénzkezelés, fejlesztési szintek és szintlépés.
 */
public class PlayerTest {
    /** Alapértelmezett konstruktor, a JUnit hozza létre a tesztosztály példányát. */
    public PlayerTest() {
    }

    /**
     * Ellenőrzi, hogy a játékos az irányvektort normalizálja, így átlósan sem gyorsabb.
     * <p>
     * Az {@code (1, 1)} irányban 1 másodperc alatt pontosan a sebességnek
     * megfelelő 200 pixelt kell megtennie, nem ennek a gyök kettőszeresét.
     */
    @Test
    public void testsIfNormalizationWorks(){
        Player p = new Player(0,0,50,100);
        p.setDirection(1, 1);
        p.update(1);
        double s = Math.sqrt(p.getX()*p.getX()+p.getY()*p.getY());
        assertEquals(200,s,0.001);
    }

    /**
     * Ellenőrzi, hogy a {@link Player#spendMoney(int)} csak fedezet esetén von le pénzt.
     * <p>
     * Fedezet hiányában {@code false} az eredmény, és a pénz nem változik; elég pénz
     * esetén {@code true}, és az összeg levonódik.
     */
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

    /**
     * Ellenőrzi a kard- és fejszeszint beállítását, valamint a szintlépés jutalmait.
     * <p>
     * A harmadik kardszint sebzése 15, a nulladik fejszeszinten nincs fejsze.
     * Szintlépéskor a hátizsák kapacitása 10-ről 15-re, a maximális életerő
     * 100-ról 120-ra nő.
     */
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
