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
 * <p>Az osztály nem közvetlenül mozgatja a játékost, csak azt tárolja, hogy
 * melyik irány billentyűje van éppen lenyomva. A játékciklus minden
 * képkockában lekérdezi a {@link #getDirX()} és {@link #getDirY()} értékét,
 * így a mozgás független a billentyűzet ismétlési sebességétől.
 */
public class InputHandler {
    /** Létrehoz egy billentyűkezelőt, amelyben kezdetben egyik irány sincs lenyomva. */
    public InputHandler() {
    }

    /**
     * Az egyes irányok billentyűinek lenyomott állapota ({@code true}, ha a billentyű le van nyomva).
     *
     * <p>A mezők csomagszintű láthatóságúak, így az egységtesztek közvetlenül beállíthatják őket.
     */
    boolean up, down, left, right;

    /**
     * Beállítja a felfelé mozgás billentyűjének állapotát.
     *
     * @param up {@code true}, ha a billentyű le van nyomva
     */
    public void setUp(boolean up) {
        this.up = up;
    }

    /**
     * Beállítja a lefelé mozgás billentyűjének állapotát.
     *
     * @param down {@code true}, ha a billentyű le van nyomva
     */
    public void setDown(boolean down) {
        this.down = down;
    }

    /**
     * Beállítja a jobbra mozgás billentyűjének állapotát.
     *
     * @param right {@code true}, ha a billentyű le van nyomva
     */
    public void setRight(boolean right) {
        this.right = right;
    }

    /**
     * Beállítja a balra mozgás billentyűjének állapotát.
     *
     * @param left {@code true}, ha a billentyű le van nyomva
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
     * @return {@code -1} balra, {@code 1} jobbra, {@code 0} ha nincs vízszintes mozgás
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
     * @return {@code -1} felfelé, {@code 1} lefelé, {@code 0} ha nincs függőleges mozgás
     */
    public int getDirY() {
        int u = up ? 1 : 0;
        int d = down ? 1 : 0;
        return d - u; // y lefele no
    }

    /**
     * Regisztrálja a mozgásbillentyűket a megadott komponensen.
     *
     * <p>A WASD és a nyílbillentyűk lenyomás és felengedés eseményeit a
     * komponens {@link InputMap}-jébe és {@link ActionMap}-jébe veszi fel.
     * {@code KeyListener} helyett billentyű-hozzárendeléseket (key bindings)
     * használ a {@link JComponent#WHEN_IN_FOCUSED_WINDOW} feltétellel, így a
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

    // runnablebol action
    /**
     * Egy {@link Runnable}-t {@link AbstractAction}-né alakít.
     *
     * <p>Az {@link ActionMap} csak {@code Action} objektumokat fogad, ez a
     * segédmetódus teszi lehetővé, hogy a hozzárendeléseket rövid lambdákkal
     * lehessen megadni.
     *
     * @param r a művelet, amelyet az akció kiváltásakor le kell futtatni
     * @return az új akció, amely meghívásakor lefuttatja {@code r}-t
     */
    private static AbstractAction action(Runnable r) {
        return new AbstractAction() {
            /**
             * {@inheritDoc}
             *
             * <p>Itt egyszerűen lefuttatja a burkolt {@link Runnable}-t, az eseményt figyelmen kívül hagyja.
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
