package edu.towson.cosc442.halls7800.combat;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.util.ScriptedRng;
import edu.towson.cosc442.halls7800.world.Position;
import org.junit.jupiter.api.Test;

class CombatResolverTest {

    private final Player player = new Player("Tester", new Position(1, 1));
    private final Monster goblin = new Monster(MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), false);

    @Test
    void hitDealsRolledDamageMinusArmorTest() {
        // hit roll 10, no crit (50), damage roll index 3 -> 4, armor roll 1
        ScriptedRng rng = new ScriptedRng(10, 50, 3, 1);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertTrue(result.hit());
        assertEquals(3, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp() - 3, goblin.hp());
    }

    @Test
    void fullyAbsorbedHitDoesNotInflictPoisonTest() {
        goblin.applyEffect(EffectType.SHIELDED, 5, 3);
        AttackProfile poisonBite = new AttackProfile(0, 3, 3, DamageType.ARCANE, 0,
                EffectType.POISONED, 100, 4, 1, "bite");
        ScriptedRng rng = new ScriptedRng(0, 99, 0, 0);

        AttackResult result = CombatResolver.resolve(player, goblin, poisonBite, rng);

        assertEquals(0, result.damage());
        assertEquals(3, result.absorbed());
        assertFalse(goblin.effects().has(EffectType.POISONED));
    }

    @Test
    void partiallyAbsorbedHitCanStillInflictPoisonTest() {
        goblin.applyEffect(EffectType.SHIELDED, 5, 2);
        AttackProfile poisonBite = new AttackProfile(0, 3, 3, DamageType.ARCANE, 0,
                EffectType.POISONED, 100, 4, 1, "bite");
        ScriptedRng rng = new ScriptedRng(0, 99, 0, 0);

        AttackResult result = CombatResolver.resolve(player, goblin, poisonBite, rng);

        assertEquals(1, result.damage());
        assertEquals(2, result.absorbed());
        assertTrue(goblin.effects().has(EffectType.POISONED));
    }

    @Test
    void hitChanceIsCappedAtMinimumAndMaximumTest() {
        assertEquals(5, CombatResolver.hitChance(-100, 100));
        assertEquals(95, CombatResolver.hitChance(100, -100));
        assertEquals(70, CombatResolver.hitChance(6, 6));
    }

    @Test
    void missDealsNoDamageAndNoCriticalHitTest() {
        ScriptedRng rng = new ScriptedRng(99);

        AttackResult result = CombatResolver.resolve(player, goblin, player.meleeAttack(), rng);

        assertFalse(result.hit());
        assertFalse(result.critical());
        assertEquals(0, result.damage());
        assertEquals(MonsterType.OFF_BY_ONE_GOBLIN.maxHp(), goblin.hp());
    }

    @Test
    void sleepingDefenderIsAlwaysHitAndCriticalTest() {
        Monster sleepingGoblin = new Monster(
                MonsterType.OFF_BY_ONE_GOBLIN, new Position(2, 1), true);
        AttackProfile attack = new AttackProfile(0, 4, 4, DamageType.PHYSICAL, 0, null, 0, 0, 0, "kick");
        ScriptedRng rng = new ScriptedRng(0);

        AttackResult result = CombatResolver.resolve(player, sleepingGoblin, attack, rng);

        assertTrue(result.hit());
        assertTrue(result.critical());
        assertEquals(6, result.damage());
    }
}
