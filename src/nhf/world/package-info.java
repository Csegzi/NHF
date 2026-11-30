/**
 * A játékvilág statikus felépítése: a pálya, a régiók, a zónák és a pályaelemek.
 *
 * <p>A {@link nhf.world.Level} osztály építi fel a pályát a bázissal, a kerítésekkel, a
 * falakkal, a gépekkel, a toronnyal, a tábortűzzel és a véletlenszerűen, de egy rögzített
 * maggal elhelyezett fákkal. Az azonos mag miatt a pálya betöltéskor ugyanúgy generálható újra.
 * A pálya régiókra ({@link nhf.world.Region}) oszlik, amelyek fejlesztéssel nyithatók meg.
 *
 * <p>A lerombolható vagy megépíthető elemek ({@link nhf.world.Fence}, {@link nhf.world.Tree},
 * {@link nhf.world.Tower}, {@link nhf.world.Campfire}) mindig a pálya listáiban maradnak,
 * az állapotukat az {@code isSolid()} jelzi. A {@link nhf.world.CollisionSystem} tengelyenként
 * oldja fel az ütközéseket, a {@link nhf.world.Placement} véletlen, ütközésmentes helyet keres
 * az új elemeknek, a {@link nhf.world.Spawner} pedig időközönként medvéket hoz létre a nyitott
 * régiókban. A {@link nhf.world.Zone} és a {@link nhf.world.HealZone} olyan területeket ír le,
 * amelyekre belépve a játékos valamilyen hatást vált ki.
 */
package nhf.world;
