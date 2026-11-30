package nhf.upgrade;

/**
 * A fejlesztési zónákban megvásárolható fejlesztések fajtái.
 *
 * <p>A típus határozza meg, mi történik, amikor egy {@link UpgradeZone} teljes
 * ára ki van fizetve.
 */
public enum UpgradeType {
    /**
     * A kard fejlesztése a következő szintre.
     *
     * <p>Többszintű vásárlás: a zóna minden szint után a következő szint árával
     * indul újra, amíg a kard el nem éri a legmagasabb szintet.
     */
    SWORD,
    /**
     * A fejsze megvásárlása, majd fejlesztése a következő szintre.
     *
     * <p>A 0. szinten a játékosnak még nincs fejszéje, az első vásárlás adja meg.
     */
    AXE,
    /**
     * Egy lezárt terület feloldása.
     *
     * <p>A feloldandó terület azonosítóját a {@link UpgradeZone#getRegionId()} adja.
     */
    UNLOCK_REGION,
    /**
     * A sérült kerítések teljes megjavítása.
     *
     * <p>Ismételhető vásárlás, és a játékos csak akkor fizet, ha van sérült kerítés.
     */
    REPAIR_FENCE,
    /**
     * Egy védőtorony megépítése.
     *
     * <p>A tornyot a {@link UpgradeZone#getTowerIndex()} azonosítja, és csak akkor
     * épül meg, ha nem áll medve a helyén.
     */
    TOWER,
    /** A tábortűz megépítése, ha nem áll medve a helyén. */
    CAMPFIRE_BUILD,
    /** Egy kutya megvásárlása, amely a játékos közelében lévő medvéket támadja. */
    BUY_DOG,
    /**
     * A páncél fejlesztése a következő szintre, amely növeli a játékos sebzéscsökkentését.
     *
     * <p>Többszintű vásárlás, a {@link #SWORD} típushoz hasonlóan.
     */
    BUY_ARMOR
}
