package edu.towson.cosc442.halls7800.engine;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import edu.towson.cosc442.halls7800.gen.FixedFloorSource;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import edu.towson.cosc442.halls7800.world.Position;
import edu.towson.cosc442.halls7800.world.Terrain;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

class ThrowCommandTest {

    private static final long SEED = 271828L;
    private static final Position PLAYER_POSITION = new Position(1, 1);
    private static final Position NEAR_TARGET_POSITION = new Position(4, 1);
    private static final Position FAR_TARGET_POSITION = new Position(7, 1);
    private static final String[] OPEN_FLOOR = {
        "#############",
        "#@..........#",
        "#...........#",
        "#...........#",
        "#############"
    };

    @ParameterizedTest
    @EnumSource(Potion.Kind.class)
    void everyPotionKindCanBeThrownAndMessagesMatchItsEffectTest(Potion.Kind kind) {
        GameSession game = newGame(OPEN_FLOOR);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        Potion stack = addPotions(game, kind, 2);
        boolean knownBefore = game.identification().isKnown(kind);
        int quantityBefore = stack.quantity();

        CommandResult result = throwDirectly(game, stack);

        assertTrue(result.performed());
        assertEquals(quantityBefore - 1, stack.quantity());
        assertEquals(Monster.State.HUNTING, target.state());
        assertEquals(PLAYER_POSITION, target.lastKnownPlayerPosition());
        assertNoPotionOnFloor(game);
        if (kind.isBeneficial()) {
            assertEquals(knownBefore, game.identification().isKnown(kind));
            assertEquals("The potion splashes on " + target.object() + " and is wasted.\n"
                    + target.name() + ": That doesn't work on me! Go study.", result.message());
        } else {
            assertTrue(game.identification().isKnown(kind));
            String impactMessage = switch (kind) {
                case POISON -> "The potion splashes on " + target.object() + ", poisoning it."
                        + "\n" + target.name() + ": Ouch! I'm poisoned by finals!";
                case CONFUSION -> "The potion splashes on " + target.object() + ", confusing it."
                        + "\n" + target.name() + ": This material is so hard...I'm confused!";
                case BLINDNESS -> "The potion splashes on " + target.object() + ", blinding it."
                        + "\n" + target.name() + ": I CAN'T SEE! Did I pass the exam?";
                case LIQUID_FIRE -> "The potion splashes on " + target.object() + ", setting it on fire."
                        + "\n" + target.name() + ": Ouch! Exams made me catch fire!";
                default -> throw new AssertionError("Unexpected beneficial potion: " + kind);
            };
            assertEquals("It was a potion of " + kind.displayName() + "! " + impactMessage, result.message());
        }
    }

    @Test
    void poisonAffectsOnlyTheNearestTargetAndUsesSixTurnsAtStrengthTwoTest() {
        GameSession game = newGame(OPEN_FLOOR);
        Monster nearest = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        Monster farther = addMonster(game, MonsterType.OFF_BY_ONE_GOBLIN, FAR_TARGET_POSITION, true);
        Potion poison = addPotions(game, Potion.Kind.POISON, 1);
        List<GameEvent> events = new ArrayList<>();
        game.events().subscribe(events::add);

        throwDirectly(game, poison);

        assertTrue(nearest.effects().has(EffectType.POISONED));
        assertEquals(6, nearest.effects().remaining(EffectType.POISONED));
        assertEquals(2, nearest.effects().magnitude(EffectType.POISONED));
        assertFalse(farther.effects().has(EffectType.POISONED));
        assertEquals(Monster.State.SLEEPING, farther.state());
        assertTrue(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(events.isEmpty());
    }

    @Test
    void confusionPotionAppliesEightTurnsTest() {
        GameSession game = newGame(OPEN_FLOOR);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        Potion potion = addPotions(game, Potion.Kind.CONFUSION, 1);

        throwDirectly(game, potion);

        assertEquals(8, target.effects().remaining(EffectType.CONFUSED));
        assertTrue(game.identification().isKnown(Potion.Kind.CONFUSION));
    }

    @Test
    void blindnessPotionAppliesTenTurnsTest() {
        GameSession game = newGame(OPEN_FLOOR);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        Potion potion = addPotions(game, Potion.Kind.BLINDNESS, 1);

        throwDirectly(game, potion);

        assertEquals(10, target.effects().remaining(EffectType.BLINDED));
        assertTrue(game.identification().isKnown(Potion.Kind.BLINDNESS));
    }

    @Test
    void liquidFireBurnsTheTargetAndIgnitesItsTallGrassTest() {
        GameSession game = newGame(OPEN_FLOOR);
        game.floor().setTerrain(NEAR_TARGET_POSITION, Terrain.TALL_GRASS);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        Potion potion = addPotions(game, Potion.Kind.LIQUID_FIRE, 1);

        throwDirectly(game, potion);

        assertEquals(4, target.effects().remaining(EffectType.BURNING));
        assertEquals(2, target.effects().magnitude(EffectType.BURNING));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(NEAR_TARGET_POSITION));
        assertTrue(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void poisonImmuneMonsterIsUnaffectedAndDoesNotIdentifyPotionTest() {
        GameSession game = newGame(OPEN_FLOOR);
        Monster target = addMonster(game, MonsterType.TRAINING_DUMMY, NEAR_TARGET_POSITION, true);
        Potion potion = addPotions(game, Potion.Kind.POISON, 1);

        CommandResult result = throwDirectly(game, potion);

        assertFalse(target.effects().has(EffectType.POISONED));
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertTrue(result.message().toLowerCase().contains("wasted"));
    }

    @Test
    void fireImmuneMonsterDoesNotBurnButItsGrassStillIgnitesTest() {
        GameSession game = newGame(OPEN_FLOOR);
        game.floor().setTerrain(NEAR_TARGET_POSITION, Terrain.TALL_GRASS);
        Monster target = addMonster(game, MonsterType.FIREWALL_ELEMENTAL, NEAR_TARGET_POSITION, true);
        Potion potion = addPotions(game, Potion.Kind.LIQUID_FIRE, 1);

        CommandResult result = throwDirectly(game, potion);

        assertFalse(target.effects().has(EffectType.BURNING));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(NEAR_TARGET_POSITION));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertTrue(result.message().toLowerCase().contains("wasted"));
    }

    @Test
    void wetMonsterResistsLiquidFireWhileItsGrassStillIgnitesTest() {
        GameSession game = newGame(OPEN_FLOOR);
        game.floor().setTerrain(NEAR_TARGET_POSITION, Terrain.TALL_GRASS);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        target.applyEffect(EffectType.WET, 5, 0);
        Potion potion = addPotions(game, Potion.Kind.LIQUID_FIRE, 1);

        throwDirectly(game, potion);

        assertTrue(target.effects().has(EffectType.WET));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(NEAR_TARGET_POSITION));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
    }

    @Test
    void repeatedPoisonPotionsIntensifyTheEffectAsUsualTest() {
        GameSession game = newGame(OPEN_FLOOR);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        Potion stack = addPotions(game, Potion.Kind.POISON, 2);

        throwDirectly(game, stack);
        throwDirectly(game, stack);

        assertEquals(6, target.effects().remaining(EffectType.POISONED));
        assertEquals(4, target.effects().magnitude(EffectType.POISONED));
        assertFalse(game.player().inventory().contains(stack));
    }

    @Test
    void blockedPotionFallsShortWithoutAffectingTheTargetOrLeavingAnItemTest() {
        GameSession game = newGame(OPEN_FLOOR);
        game.floor().setTerrain(new Position(3, 1), Terrain.CHASM);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, new Position(5, 1), true);
        Potion potion = addPotions(game, Potion.Kind.POISON, 1);

        CommandResult result = throwDirectly(game, potion);

        assertTrue(result.performed());
        assertTrue(result.message().toLowerCase().contains("short"));
        assertTrue(result.message().toLowerCase().contains("shatters"));
        assertFalse(target.effects().has(EffectType.POISONED));
        assertEquals(Monster.State.SLEEPING, target.state());
        assertFalse(game.identification().isKnown(Potion.Kind.POISON));
        assertNoPotionOnFloor(game);
    }

    @Test
    void shortLiquidFireIgnitesGrassWhereItsFlightStopsTest() {
        GameSession game = newGame(OPEN_FLOOR);
        game.floor().setTerrain(PLAYER_POSITION, Terrain.TALL_GRASS);
        game.floor().setTerrain(new Position(2, 1), Terrain.CHASM);
        Monster target = addMonster(game, MonsterType.GIANT_RAT, new Position(5, 1), true);
        Potion potion = addPotions(game, Potion.Kind.LIQUID_FIRE, 1);

        CommandResult result = throwDirectly(game, potion);

        assertTrue(result.message().toLowerCase().contains("short"));
        assertEquals(Hazards.FIRE_DURATION, game.contents().fireAt(PLAYER_POSITION));
        assertFalse(target.effects().has(EffectType.BURNING));
        assertFalse(game.identification().isKnown(Potion.Kind.LIQUID_FIRE));
        assertNoPotionOnFloor(game);
    }

    @Test
    void targetBehindOpaqueTerrainIsNotEligibleForPotionThrowTest() {
        GameSession game = newGame(OPEN_FLOOR);
        game.floor().setTerrain(new Position(3, 1), Terrain.WALL);
        addMonster(game, MonsterType.GIANT_RAT, new Position(5, 1), true);
        Potion potion = addPotions(game, Potion.Kind.POISON, 1);
        int slot = game.player().inventory().indexOf(potion);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(1, potion.quantity());
        assertTrue(result.message().contains("range"));
    }

    @Test
    void targetAtMissileRangeIsAcceptedButOneBeyondIsRejectedTest() {
        GameSession inRange = newGame(OPEN_FLOOR);
        addMonster(inRange, MonsterType.GIANT_RAT, new Position(8, 1), true);
        Potion inRangePotion = addPotions(inRange, Potion.Kind.POISON, 1);
        CommandResult accepted = throwDirectly(inRange, inRangePotion);

        GameSession outOfRange = newGame(OPEN_FLOOR);
        addMonster(outOfRange, MonsterType.GIANT_RAT, new Position(9, 1), true);
        Potion outOfRangePotion = addPotions(outOfRange, Potion.Kind.POISON, 1);
        CommandResult rejected = throwDirectly(outOfRange, outOfRangePotion);

        assertTrue(accepted.performed());
        assertFalse(rejected.performed());
        assertEquals(1, outOfRangePotion.quantity());
        assertTrue(rejected.message().contains("range"));
    }

    @Test
    void noVisibleTargetRejectsPotionThrowWithoutSpendingATurnTest() {
        GameSession game = newGame(OPEN_FLOOR);
        Potion potion = addPotions(game, Potion.Kind.POISON, 1);
        int slot = game.player().inventory().indexOf(potion);

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertFalse(result.performed());
        assertEquals(0, game.turn());
        assertEquals(1, potion.quantity());
        assertTrue(result.message().contains("range"));
    }

    @Test
    void successfulPotionThrowCostsOneTurnConsumesOneAndRecordsItsCommandTest() {
        GameSession game = newGame(OPEN_FLOOR);
        addMonster(game, MonsterType.TRAINING_DUMMY, NEAR_TARGET_POSITION, true);
        Potion stack = addPotions(game, Potion.Kind.VITALITY, 3);
        int slot = game.player().inventory().indexOf(stack);
        int normalCost = game.player().actionCost();

        CommandResult result = game.submit(new ThrowCommand(slot));

        assertTrue(result.performed());
        assertEquals(normalCost, result.timeCost());
        assertEquals(1, game.turn());
        assertEquals(2, stack.quantity());
        assertEquals(List.of("T:" + slot), game.recording());
        assertNoPotionOnFloor(game);
    }

    @ParameterizedTest
    @EnumSource(ThrownWeapon.Kind.class)
    void allThrownWeaponKindsStillLandAtTheirTargetTest(ThrownWeapon.Kind kind) {
        GameSession game = newGame(OPEN_FLOOR);
        addMonster(game, MonsterType.TRAINING_DUMMY, NEAR_TARGET_POSITION, true);
        ThrownWeapon missiles = new ThrownWeapon(kind, 2);
        assertTrue(game.player().inventory().add(missiles));
        int slot = game.player().inventory().indexOf(missiles);

        CommandResult result = new ThrowCommand(slot).execute(game);

        assertTrue(result.performed());
        assertEquals(1, missiles.quantity());
        assertTrue(game.itemsAt(NEAR_TARGET_POSITION).stream()
                .anyMatch(item -> item instanceof ThrownWeapon weapon && weapon.kind() == kind));
    }

    @Test
    void savedPotionThrowReplaysWithTheSameResultTest() {
        GameSession original = replayFixture();
        Potion originalStack = potionStack(original, Potion.Kind.POISON);
        int slot = original.player().inventory().indexOf(originalStack);
        original.submit(new ThrowCommand(slot));
        RunRecord saved = RunRecord.parse(RunRecord.of(original).toText());

        GameSession restored = replayFixture();
        for (String action : saved.actions()) {
            CommandCodec.apply(restored, action);
        }

        assertEquals(List.of("T:" + slot), saved.actions());
        assertEquals(original.turn(), restored.turn());
        assertEquals(original.render(), restored.render());
        assertEquals(original.monsters().get(0).effects().remaining(EffectType.POISONED),
                restored.monsters().get(0).effects().remaining(EffectType.POISONED));
        assertEquals(potionStack(original, Potion.Kind.POISON).quantity(),
                potionStack(restored, Potion.Kind.POISON).quantity());
    }

    private static GameSession replayFixture() {
        GameSession game = newGame(OPEN_FLOOR);
        addMonster(game, MonsterType.GIANT_RAT, NEAR_TARGET_POSITION, true);
        addPotions(game, Potion.Kind.POISON, 2);
        return game;
    }

    private static GameSession newGame(String... layout) {
        return new GameSession(SEED, new FixedFloorSource().add("Test floor", layout), "Tester");
    }

    private static Monster addMonster(GameSession game, MonsterType type, Position position, boolean asleep) {
        Monster monster = new Monster(type, position, asleep);
        game.addMonster(monster);
        return monster;
    }

    private static Potion addPotions(GameSession game, Potion.Kind kind, int quantity) {
        Potion existing = potionStack(game, kind);
        if (existing == null) {
            Potion potion = new Potion(kind, quantity);
            assertTrue(game.player().inventory().add(potion));
            return potion;
        }
        existing.setQuantity(existing.quantity() + quantity);
        return existing;
    }

    private static Potion potionStack(GameSession game, Potion.Kind kind) {
        return game.player().inventory().ofType(Potion.class).stream()
                .filter(potion -> potion.kind() == kind)
                .findFirst()
                .orElse(null);
    }

    private static CommandResult throwDirectly(GameSession game, Potion potion) {
        int slot = game.player().inventory().indexOf(potion);
        return new ThrowCommand(slot).execute(game);
    }

    private static void assertNoPotionOnFloor(GameSession game) {
        assertTrue(game.contents().piles().values().stream()
                .flatMap(List::stream)
                .noneMatch(Item.class::isInstance));
    }
}
