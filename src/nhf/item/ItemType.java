package nhf.item;

/**
 * A játékban előforduló tárgyak típusai, mindegyik egy eladási egységárral.
 *
 * <p>A feldolgozási láncban a fűrészmalom fából deszkát, a daráló nyers húsból
 * darált húst, a kemence darált húsból sült húst készít. Csak a sült hús ára nem
 * nulla, mert a vevők csak azt vásárolják.
 */
public enum ItemType {
    /** Fa, amely a fejszével kivágott fákból esik ki. */
    WOOD(0),
    /** Deszka, amelyet a fűrészmalom fából készít; a fejlesztések és építések fizetésére szolgál. */
    PLANK(0),
    /** Nyers hús, amely az elejtett jegesmedvékből esik ki. */
    RAW_MEAT(0),
    /** Darált hús, amelyet a daráló nyers húsból készít. */
    GROUND_MEAT(0),
    /**
     * Sült hús, amelyet a kemence darált húsból készít, és a vevők darabonként 10 pénzért vesznek meg.
     */
    COOKED_MEAT(10),
    /**
     * Pénz, amely nem kerül a hátizsákba.
     *
     * <p>Csak a játékos által cipelt pénz ikonjának kirajzolásához használja a játék.
     */
    MONEY(0);
    /** A tárgy egy darabjának eladási ára pénzben. */
    private final int price;

    /**
     * Létrehoz egy tárgytípust a megadott egységárral.
     *
     * @param price egy darab eladási ára pénzben
     */
    private ItemType(int price){
        this.price = price;
    }

    /**
     * Visszaadja a tárgy egy darabjának eladási árát.
     *
     * @return az egységár pénzben
     */
    public int getPrice(){
        return price;
    }
}
