/**
 * A játékállás mentése JSON fájlokba és visszatöltése.
 *
 * <p>A {@link nhf.save.SaveData} a mentés tartalmát leíró, csak publikus
 * mezőkből álló adatobjektum, a {@link nhf.save.SaveManager} pedig a Gson
 * könyvtárral, UTF-8 kódolással írja fájlba és olvassa vissza. A mentés nem
 * a teljes pályát tárolja, hanem a generálásához használt kezdőértéket (seed)
 * és a változó állapotot; betöltéskor a pálya ebből újragenerálódik, és az
 * indexsorrendben mentett állapotlisták visszaíródnak a megfelelő
 * objektumokra.
 */
package nhf.save;
