package nhf;

import javax.swing.SwingUtilities;

import nhf.ui.GameFrame;

/**
 * A Polar Tycoon játék belépési pontja.
 *
 * <p>Csak a főablak létrehozásáért felel, minden további logika
 * a {@link GameFrame} és a {@code nhf.core} csomag osztályaiban van.
 */
public class Main {
    /** Alapértelmezett konstruktor. A program belépési pontja a statikus {@link #main(String[])} metódus. */
    public Main() {
    }

    /**
     * Elindítja a játékot a főablak megnyitásával.
     *
     * <p>A {@link GameFrame} létrehozása és megjelenítése a
     * {@link SwingUtilities#invokeLater(Runnable)} segítségével az
     * eseménykezelő szálon (EDT) történik, mert a Swing komponensek nem
     * szálbiztosak, és csak erről a szálról szabad őket kezelni.
     *
     * @param args parancssori argumentumok, a program nem használja őket
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new GameFrame().setVisible(true));
    }
}
