package nhf.save;


import static org.junit.jupiter.api.Assertions.*;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

import org.junit.jupiter.api.Test;

import nhf.core.GameWorld;

/** A mentés és a betöltés folyamatát ellenőrző tesztek. */
public class SaveTest {
    /** Alapértelmezett konstruktor, a JUnit hozza létre a tesztosztály példányát. */
    public SaveTest() {
    }

    /**
     * Ellenőrzi, hogy egy módosított világ mentés és visszatöltés után ugyanazokat az értékeket adja.
     *
     * <p>Rögzített kezdőértékkel (42) létrehozott világban megváltoztatja a játékos
     * pénzét és fejszeszintjét, megsebez egy fát és felold egy régiót, majd
     * ideiglenes fájlba ment, visszatölti, és összehasonlítja az értékeket. A
     * fa életerejénél 0,1 tűréssel hasonlít, mert lebegőpontos értékről van szó.
     *
     * @throws IOException ha az ideiglenes fájl nem hozható létre, vagy a mentés, illetve a betöltés nem sikerül
     */
    @Test
    public void sameAfterSave() throws IOException{
        GameWorld gw = new GameWorld(42);
        gw.getPlayer().addMoney(30);
        gw.getPlayer().setAxeLevel(2);
        gw.getLevel().getTrees().get(0).getHealth().damage(10);
        gw.getLevel().getRegions().get(1).setLocked(false);
        File file = new File("asd");
        file = File.createTempFile("nhf", ".json");
        file.deleteOnExit();
        SaveManager.save(gw.toSaveData(), file);
        GameWorld world = new GameWorld(0);
        world = GameWorld.fromSaveData(SaveManager.load(file));
        assertEquals(world.getPlayer().getAxeLevel(),2);
        assertEquals(world.getPlayer().getMoney(), 30);
        assertEquals(world.getLevel().getTrees().get(0).getHealth().getCurrent(), gw.getLevel().getTrees().get(0).getHealth().getMax()-10,0.1);
        assertEquals(world.getLevel().getRegions().get(1).isLocked(), false);
    }

    /**
     * Ellenőrzi, hogy érvénytelen tartalmú fájl betöltése {@link IOException} kivételt dob.
     *
     * <p>Így a hívó a sérült mentést ugyanúgy kezelheti, mint egy olvasási hibát,
     * és nem jut ki a Gson futásidejű kivétele.
     *
     * @throws IOException ha az ideiglenes fájl nem hozható létre vagy nem írható
     */
    @Test 
    public void fileError() throws IOException{
        File file = File.createTempFile("nhf", ".json");
        file.deleteOnExit();
        PrintWriter pw = new PrintWriter(file);
        pw.write("nem json asdadadads");
        pw.close();
        assertThrows(IOException.class, () -> SaveManager.load(file));
        
    }
    
}
