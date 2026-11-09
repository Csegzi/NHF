package nhf.input;

import static org.junit.jupiter.api.Assertions.*;

import org.junit.Test;

public class InputTest {
    @Test
    public void TestsIfTheStatusChangeWorks(){
        InputHandler i = new InputHandler();
        i.up = false;
        i.down = true;
        i.left = true;
        i.right = true;
        assertEquals(1,i.getDirY());
        assertEquals(0,i.getDirX());
    }
}
