package nhf.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

/**
 * A {@link Level} osztály egységtesztjei.
 */
public class LevelTest {
    /** Alapértelmezett konstruktor, a JUnit hozza létre a tesztosztály példányát. */
    public LevelTest() {
    }

    /**
     * Ellenőrzi, hogy két azonos maggal létrehozott pályán a fák ugyanott vannak.
     *
     * <p>Erre a betöltés épít: a mentés csak a magot tárolja, a fák helyét a pálya
     * újragenerálása állítja elő, ezért az elhelyezésnek determinisztikusnak kell lennie.
     * A fákat index szerint, a középpontjuk alapján hasonlítja össze.
     */
    @Test 
    public void levelsWithTheSameSeed(){
        boolean different = false;
        Level l1 = new Level(100);
        Level l2 = new Level(100);
        for(int i =0;i<l1.getTrees().size();i++){
            if(l1.getTrees().get(i).getCenterX() != l2.getTrees().get(i).getCenterX() || l1.getTrees().get(i).getCenterY() != l2.getTrees().get(i).getCenterY()){
                different = true;
            }
        }
        assertEquals(false,different);
    }
}
