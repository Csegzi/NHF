/**
 * Az időkorlátos küldetések rendszere.
 *
 * <p>A {@link nhf.quest.QuestManager} rögzített sorrendben, egyenként
 * indítja a {@link nhf.quest.Quest} küldetéseket. Egy küldetés adott idő
 * (másodperc) alatt adott számú, a {@link nhf.quest.QuestType} által
 * megadott eseményt vár, például medvék megölését. A sikeresen teljesített
 * küldetés után a játékos szintet lép, az elbukott küldetés után a
 * következő indul jutalom nélkül.
 */
package nhf.quest;
