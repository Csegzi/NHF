/**
 * A harc elemei: életerő, fegyverek, fegyver- és páncélszintek, lövedék és automatikus célzás.
 *
 * <p>A sebezhető objektumok a {@link nhf.combat.Damageable} interfészen
 * keresztül adják ki a {@link nhf.combat.Health} életerejüket, amelyet a
 * {@link nhf.combat.Weapon} közvetlenül, a tornyok által kilőtt
 * {@link nhf.combat.Projectile} pedig becsapódáskor sebez. Az
 * {@link nhf.combat.AutoTargeting} választja ki a legközelebbi célpontot. A
 * {@link nhf.combat.WeaponLevel} és az {@link nhf.combat.ArmorLevel} egy-egy
 * fejlesztési szintet ír le a következő szint árával együtt.
 */
package nhf.combat;
