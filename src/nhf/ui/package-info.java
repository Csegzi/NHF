/**
 * A Polar Tycoon Swing alapú felhasználói felülete.
 *
 * <p>A {@link nhf.ui.GameFrame} a főablak: létrehozza a világot és a
 * játékciklust, és a {@code Játék} menüből kezeli az új játékot, a több,
 * időbélyeggel elnevezett fájlba történő mentést, a {@code Betöltés}
 * almenüből választható betöltést, a szüneteltetést, a küldetések
 * táblázatos megjelenítését és a kilépést. A {@link nhf.ui.GamePanel}
 * rajzolja ki a világ kamera által látható részét és a kezelőfelületet,
 * amelynek elhelyezését a {@link nhf.ui.HUD} konstansai írják le. Az
 * {@link nhf.ui.Assets} egyszer tölti be a képeket az {@code assets/}
 * mappából; a hiányzó képek helyén {@code null} marad, és a rajzoló kód
 * egyszerű alakzatokat használ helyettük.
 */
package nhf.ui;
