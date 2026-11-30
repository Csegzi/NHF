package nhf.combat;

/**
 * Sebezhető objektum, amelynek életereje van.
 *
 * <p>A fegyverek és a lövedékek ezen az interfészen keresztül sebeznek, a
 * kirajzolás pedig az interfész konstansai szerinti méretű életerőcsíkot rajzol a
 * sebezhető entitások fölé.
 */
public interface Damageable {
    /**
     * Visszaadja az objektum életerejét.
     *
     * @return az életerő-objektum, amelyen keresztül az objektum sebezhető és gyógyítható
     */
    public Health getHealth();
    /** Az entitások fölé rajzolt életerőcsík szélessége pixelben. */
    public static final double BAR_WIDTH = 70;
    /** Az entitások fölé rajzolt életerőcsík magassága pixelben. */
    public static final double BAR_HEIGHT = 5;
}
