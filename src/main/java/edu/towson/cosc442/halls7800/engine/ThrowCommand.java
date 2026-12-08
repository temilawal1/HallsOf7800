package edu.towson.cosc442.halls7800.engine;

import edu.towson.cosc442.halls7800.combat.Combat;
import edu.towson.cosc442.halls7800.effect.EffectManager;
import edu.towson.cosc442.halls7800.effect.EffectType;
import edu.towson.cosc442.halls7800.entity.Monster;
import edu.towson.cosc442.halls7800.entity.Player;
import edu.towson.cosc442.halls7800.item.Item;
import edu.towson.cosc442.halls7800.item.Potion;
import edu.towson.cosc442.halls7800.item.ThrownWeapon;
import edu.towson.cosc442.halls7800.world.LineOfSight;
import edu.towson.cosc442.halls7800.world.Position;
import java.util.List;

/**
 * Throws one missile from a pack slot at the nearest visible monster within range. The missile
 * lands under the target (or where its flight stopped) and can be picked up again. Potions can
 * also be thrown from the pack; they shatter on impact and may affect the target.
 *
 * @param slot the pack slot index (0 = 'a')
 */
public record ThrowCommand(int slot) implements Command {

    @Override
    public String encode() {
        return "T:" + slot;
    }

    @Override
    public CommandResult execute(GameSession session) {
        Player player = session.player();
        Item item = player.inventory().get(slot);
        if (item == null) {
            return CommandResult.rejected("You don't have that item.");
        }
        if (!(item instanceof ThrownWeapon) && !(item instanceof Potion)) {
            return CommandResult.rejected("That isn't made for throwing.");
        }
        Monster target = nearestTarget(session);
        if (target == null) {
            return CommandResult.rejected("There is nothing in range to throw at.");
        }
        Item one = player.inventory().removeOne(item);
        List<Position> flight = LineOfSight.trajectory(session.floor(), player.position(), target.position(),
                ThrownWeapon.RANGE);
        Position landing = flight.isEmpty() ? player.position() : flight.get(flight.size() - 1);
        if (one instanceof Potion potion) {
            if (landing.equals(target.position())) {
                target.alert();
                target.setLastKnownPlayerPosition(player.position());
                return CommandResult.acted(player.actionCost(), shatterOnMonster(session, target, potion));
            }
            if (potion.kind() == Potion.Kind.LIQUID_FIRE) {
                Hazards.ignite(session, landing);
            }
            return CommandResult.acted(player.actionCost(), "The potion falls short and shatters.");
        }

        ThrownWeapon missile = (ThrownWeapon) one;
        if (landing.equals(target.position())) {
            Combat.attackWith(session, player, target, missile.profile(player.accuracy()), true);
            session.placeItem(target.position(), missile);
        } else {
            session.placeItem(landing, missile);
            session.message("The " + missile.name(session.identification()) + " falls short.");
        }
        return CommandResult.acted(player.actionCost());
    }

    private static String shatterOnMonster(GameSession session, Monster target, Potion potion) {
        EffectType effect;
        int duration;
        int magnitude;
        String message;
        switch (potion.kind()) {
            case POISON -> {
                effect = EffectType.POISONED;
                duration = 6;
                magnitude = 2;
                message = "The potion splashes on " + target.object() + ", poisoning it." + "\n" + target.name() + ": Ouch! I'm poisoned by finals!";
            }
            case CONFUSION -> {
                effect = EffectType.CONFUSED;
                duration = 8;
                magnitude = 0;
                message = "The potion splashes on " + target.object() + ", confusing it." + "\n" + target.name() + ": This material is so hard...I'm confused!";
            }
            case BLINDNESS -> {
                effect = EffectType.BLINDED;
                duration = 10;
                magnitude = 0;
                message = "The potion splashes on " + target.object() + ", blinding it." + "\n" + target.name() + ": I CAN'T SEE! Did I pass the exam?";
            }
            case LIQUID_FIRE -> {
                effect = EffectType.BURNING;
                duration = 4;
                magnitude = 2;
                message = "The potion splashes on " + target.object() + ", setting it on fire." + "\n" + target.name() + ": Ouch! Exams made me catch fire!";
            }
            default -> {
                return "The potion splashes on " + target.object() + " and is wasted." + "\n" + target.name() + ": That doesn't work on me! Go study.";
            }
        }

        EffectManager.Outcome outcome = target.applyEffect(effect, duration, magnitude);
        if (potion.kind() == Potion.Kind.LIQUID_FIRE) {
            Hazards.ignite(session, target.position());
        }
        if (outcome != EffectManager.Outcome.APPLIED && outcome != EffectManager.Outcome.STACKED) {
            return "The potion splashes on " + target.object() + " but has no effect; it is wasted.";
        }
        boolean newlyKnown = session.identification().learn(potion.kind());
        String prefix = newlyKnown ? "It was a potion of " + potion.kind().displayName() + "! " : "";
        return prefix + message;
    }

    /**
     * @param session the game
     * @return the closest visible monster within throwing range with a clear line, or {@code null}
     */
    static Monster nearestTarget(GameSession session) {
        Position from = session.player().position();
        Monster best = null;
        int bestDistance = Integer.MAX_VALUE;
        for (Monster m : session.monsters()) {
            int d = from.distanceTo(m.position());
            if (d <= ThrownWeapon.RANGE && d < bestDistance && session.currentFloor().isVisible(m.position())
                    && LineOfSight.isClear(session.floor(), from, m.position())) {
                best = m;
                bestDistance = d;
            }
        }
        return best;
    }
}
