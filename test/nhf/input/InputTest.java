package nhf.input;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * Az {@link InputHandler} irányszámításának egységtesztjei.
 *
 * <p>A teszt ugyanabban a csomagban van, mint a tesztelt osztály, így
 * közvetlenül elérheti a csomagszintű billentyűállapot-mezőket.
 */
public class InputTest {
    /** Alapértelmezett konstruktor, a JUnit hozza létre a tesztosztály példányát. */
    public InputTest() {
    }

    /**
     * Ellenőrzi, hogy a billentyűállapotokból helyes irány számolódik.
     *
     * <p>Csak a le irány van lenyomva függőlegesen, ezért a függőleges irány
     * {@code 1}. Vízszintesen a bal és a jobb egyszerre van lenyomva, ezek
     * kioltják egymást, ezért a vízszintes irány {@code 0}.
     */
    @Test
    public void testsIfTheStatusChangeWorks(){
        InputHandler i = new InputHandler();
        i.up = false;
        i.down = true;
        i.left = true;
        i.right = true;
        assertEquals(1,i.getDirY());
        assertEquals(0,i.getDirX());
    }
}
