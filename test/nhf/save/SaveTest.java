package nhf.save;

import static org.junit.Assert.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.io.File;
import java.io.IOException;
import java.io.PrintWriter;

import org.junit.jupiter.api.Test;

import nhf.core.GameWorld;

public class SaveTest {
    @Test
    public void sameAfterSave(){
        GameWorld gw = new GameWorld(42);
        gw.getPlayer().addMoney(30);
        gw.getPlayer().setAxeLevel(2);
        gw.getLevel().getTrees().get(0).getHealth().damage(10);
        gw.getLevel().getRegions().get(1).setLocked(false);
        File file = new File("asd");
        try{
            file = File.createTempFile("nhf", ".json");
            file.deleteOnExit();
            SaveManager.save(gw.toSaveData(), file);
        }catch(IOException e){
            e.getMessage();
        }
        GameWorld world = new GameWorld(0);
        try{
            world = GameWorld.fromSaveData(SaveManager.load(file));
        }catch(IOException e){
            e.getMessage();
        }
        assertEquals(world.getPlayer().getAxeLevel(),2);
        assertEquals(world.getPlayer().getMoney(), 30);
        assertEquals(world.getLevel().getTrees().get(0).getHealth().getCurrent(), gw.getLevel().getTrees().get(0).getHealth().getMax()-10,0.1);
        assertEquals(world.getLevel().getRegions().get(1).isLocked(), false);
    }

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
