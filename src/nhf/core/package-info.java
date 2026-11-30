/**
 * A játék magja: a játékvilág állapota, a játékciklus és a kamera.
 *
 * <p>A {@link nhf.core.GameWorld} tárolja és képkockánként frissíti a világ összes
 * elemét, és felel a mentési adatok előállításáért, illetve visszatöltéséért.
 * A {@link nhf.core.GameLoop} egy Swing időzítővel hívja a frissítést és az
 * újrarajzolást, a {@link nhf.core.Camera} pedig meghatározza, hogy a pálya
 * melyik része látszik a képernyőn.
 */
package nhf.core;
