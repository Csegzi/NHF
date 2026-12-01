package nhf.input;

import javax.swing.AbstractAction;
import javax.swing.ActionMap;
import javax.swing.InputMap;
import javax.swing.JComponent;
import javax.swing.KeyStroke;
import java.awt.event.ActionEvent;

/**
 * A mozgásbillentyűk (WASD és a nyilak) állapotát követő bemenetkezelő.
 *
 * Az osztály nem közvetlenül mozgatja a játékost, csak azt tárolja, hogy
 * melyik irány billentyűje van éppen lenyomva. A játékciklus minden
 * képkockában lekérdezi a getDirX és getDirY értékét.
 */
public class InputHandler {
    /**
     * Az egyes irányok billentyűinek lenyomott állapota.
     *
     * <p>A mezők csomagszintű láthatóságúak, így az egységtesztek közvetlenül beállíthatják őket.
     */
    boolean up, down, left, right;
    /** Létrehoz egy billentyűkezelőt, amelyben kezdetben egyik irány sincs lenyomva. */
    public InputHandler() {
    }


    /**
     * Beállítja a felfelé mozgás billentyűjének állapotát.
     *
     * @param up true, ha a billentyű le van nyomva
     */
    public void setUp(boolean up) {
        this.up = up;
    }

    /**
     * Beállítja a lefelé mozgás billentyűjének állapotát.
     *
     * @param down true, ha a billentyű le van nyomva
     */
    public void setDown(boolean down) {
        this.down = down;
    }

    /**
     * Beállítja a jobbra mozgás billentyűjének állapotát.
     *
     * @param right true, ha a billentyű le van nyomva
     */
    public void setRight(boolean right) {
        this.right = right;
    }

    /**
     * Beállítja a balra mozgás billentyűjének állapotát.
     *
     * @param left true, ha a billentyű le van nyomva
     */
    public void setLeft(boolean left) {
        this.left = left;
    }

    /**
     * Visszaadja a vízszintes mozgási irányt a lenyomott billentyűk alapján.
     *
     * <p>Ha a bal és a jobb irány egyszerre le van nyomva, a kettő kioltja
     * egymást, és az eredmény 0.
     *
     * @return -1 balra, 1 jobbra, 0 ha nincs vízszintes mozgás
     */
    public int getDirX() {
        int l = left ? 1 : 0;
        int r = right ? 1 : 0;
        return r - l;
    }

    /**
     * Visszaadja a függőleges mozgási irányt a lenyomott billentyűk alapján.
     *
     * <p>A képernyő-koordinátarendszerben az y tengely lefelé nő, ezért a
     * felfelé mozgás negatív értéket ad. Ha a fel és a le irány egyszerre le
     * van nyomva, az eredmény 0.
     *
     * @return -1 felfelé, 1 lefelé, 0 ha nincs függőleges mozgás
     */
    public int getDirY() {
        int u = up ? 1 : 0;
        int d = down ? 1 : 0;
        return d - u;
    }

    /**
     * Regisztrálja a mozgásbillentyűket a megadott komponensen.
     *
     * <p>A WASD és a nyílbillentyűk lenyomás és felengedés eseményeit a
     * komponens InputMap-jébe és ActionMap-jébe veszi fel.
     * KeyListener helyett billentyű-hozzárendeléseket (key bindings)
     * használ a WHEN_IN_FOCUSED_WINDOW feltétellel, így a
     * bemenet akkor is működik, ha nem maga a komponens, hanem az ablak egy
     * másik eleme birtokolja a fókuszt. Egy irányhoz tartozó két billentyű
     * ugyanazt az állapotot állítja, ezért bármelyik felengedése megállítja az
     * adott irányú mozgást.
     *
     * @param c a komponens, amelynek ablakában a billentyűket figyelni kell
     */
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

    /**
     * Egy Runnable-t AbstractAction-né alakít.
     *
     * Az ActionMap csak Action objektumokat fogad, ez a
     * segédmetódus teszi lehetővé, hogy a hozzárendeléseket lambdákkal lehessen megadni.
     *
     * @param r a művelet, amelyet az akció kiváltásakor le kell futtatni
     * @return az új akció, amely meghívásakor lefuttatja r-t
     */
    private static AbstractAction action(Runnable r) {
        return new AbstractAction() {
            /**
             * Itt lefuttatja a burkolt Runnable-t, az eseményt figyelmen kívül hagyja.
             *
             * @param e a kiváltó esemény, nem használjuk
             */
            @Override
            public void actionPerformed(ActionEvent e) {
                r.run();
            }
        };
    }
}
