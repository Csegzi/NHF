package nhf.input;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;

public class InputHandler {
    boolean up, down, left, right;

    public void setUp(boolean up) {
        this.up = up;
    }

    public void setDown(boolean down) {
        this.down = down;
    }

    public void setRight(boolean right) {
        this.right = right;
    }

    public void setLeft(boolean left) {
        this.left = left;
    }

    public int getDirX() {
        int l = left ? 1 : 0;
        int r = right ? 1 : 0;
        return r - l;
    }

    public int getDirY() {
        int u = up ? 1 : 0;
        int d = down ? 1 : 0;
        return d - u; // y lefele no
    }

    public void install(JComponent c) {
        InputMap inmap = c.getInputMap(JComponent.WHEN_IN_FOCUSED_WINDOW);
        inmap.put(KeyStroke.getKeyStroke("pressed W"), "up.pressed");
        inmap.put(KeyStroke.getKeyStroke("released W"), "up.released");
        inmap.put(KeyStroke.getKeyStroke("pressed UP"), "up.pressed");
        inmap.put(KeyStroke.getKeyStroke("released UP"), "up.released");
        inmap.put(KeyStroke.getKeyStroke("pressed S"), "down.pressed");
        inmap.put(KeyStroke.getKeyStroke("released S"), "down.released");
        inmap.put(KeyStroke.getKeyStroke("pressed DOWN"), "down.pressed");
        inmap.put(KeyStroke.getKeyStroke("released DOWN"), "down.released");
        inmap.put(KeyStroke.getKeyStroke("pressed A"), "left.pressed");
        inmap.put(KeyStroke.getKeyStroke("released A"), "left.released");
        inmap.put(KeyStroke.getKeyStroke("pressed LEFT"), "left.pressed");
        inmap.put(KeyStroke.getKeyStroke("released LEFT"), "left.released");
        inmap.put(KeyStroke.getKeyStroke("pressed D"), "right.pressed");
        inmap.put(KeyStroke.getKeyStroke("released D"), "right.released");
        inmap.put(KeyStroke.getKeyStroke("pressed RIGHT"), "right.pressed");
        inmap.put(KeyStroke.getKeyStroke("released RIGHT"), "right.released");
        ActionMap actmap = c.getActionMap();
        actmap.put("up.pressed", action(() -> setUp(true)));
        actmap.put("up.released", action(() -> setUp(false)));
        actmap.put("down.pressed", action(() -> setDown(true)));
        actmap.put("down.released", action(() -> setDown(false)));
        actmap.put("left.pressed", action(() -> setLeft(true)));
        actmap.put("left.released", action(() -> setLeft(false)));
        actmap.put("right.pressed", action(() -> setRight(true)));
        actmap.put("right.released", action(() -> setRight(false)));
    }

    // runnablebol action
    private static AbstractAction action(Runnable r) {
        return new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }
}
