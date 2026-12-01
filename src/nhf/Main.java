package nhf;

import javax.swing.SwingUtilities;

import nhf.ui.GameFrame;

/**
 * A Polar Tycoon játék belépési pontja.
 *
 * <p>Csak a főablak létrehozásáért felel, minden további logika
 * a GameFrame és a nhf.core csomag osztályaiban van.
 */
public class Main {
    /** Alapértelmezett konstruktor. A program belépési pontja a main metódus. */
    public Main() {
    }

    /**
     * Elindítja a játékot a főablak megnyitásával.
     *
     * A GameFrame létrehozása és megjelenítése a invokeLater segítségével az
     * eseménykezelő szálon (EDT) történik, mert a Swing komponensek nem
     * szálbiztosak, és csak erről a szálról szabad őket kezelni.
     *
     * @param args parancssori argumentumok, a program nem használja őket
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame().setVisible(true));
    }
}
