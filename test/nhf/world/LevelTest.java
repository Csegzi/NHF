package nhf.world;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.jupiter.api.Test;

public class LevelTest {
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
