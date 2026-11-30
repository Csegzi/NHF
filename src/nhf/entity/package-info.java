/**
 * A játékvilág szereplői: a játékos, a medvék, a kutya, a vásárlók és az árus.
 * <p>
 * Minden szereplő az {@link nhf.entity.Entity} absztrakt osztályból származik,
 * amely a pozíciót, a méretet, az eltávolítási jelzőt és a közös téglalap-alapú
 * átfedés- és távolságszámítást adja. Az önállóan mozgó lények
 * ({@link nhf.entity.Bear}, {@link nhf.entity.Dog}) közös őse a
 * {@link nhf.entity.Creature}, amely célirány felé mozgást és egyszerű
 * akadálykerülést valósít meg. A {@link nhf.entity.Player} a bemenet alapján
 * mozog, és ő tárolja a fejlesztési szinteket, a hátizsákot és a pénzt. A
 * {@link nhf.entity.Customer} a pult előtti sorban áll, a
 * {@link nhf.entity.Vendor} pedig mozdulatlan díszlet a vásárlási zónák mellett.
 * <p>
 * A célpontválasztást, az ütközésfeloldást és a támadások összehangolását nem
 * ezek az osztályok végzik, hanem a játékvilág; az entitások csak a saját
 * mozgásukat, harcukat és kirajzolásukat kezelik.
 */
package nhf.entity;
