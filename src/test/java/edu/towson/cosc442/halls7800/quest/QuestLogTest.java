package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.item.Inventory;
import edu.towson.cosc442.halls7800.item.QuestItem;
import edu.towson.cosc442.halls7800.entity.MonsterType;
import org.junit.jupiter.api.Test;

class QuestLogTest {

    @Test
    void countsEveryItemInAStackedQuestItemTest() {
        Inventory pack = new Inventory();
        pack.add(new QuestItem(QuestItem.Kind.REQUIREMENTS_PAGE, 3));

        assertEquals(3, QuestLog.countQuestItems(pack, QuestItem.Kind.REQUIREMENTS_PAGE));
    }

    @Test
    void nonMutantKillsDoNotAdvanceMutationTrialAndStartedFlagsTrackTest() {
        QuestLog quests = new QuestLog();
        quests.get(Quest.Id.MUTATION_TRIAL).start();

        quests.onMonsterKilled(MonsterType.OFF_BY_ONE_GOBLIN);
        quests.onMonsterKilled(MonsterType.MUTANT);

        assertEquals(1, quests.mutantsKilled());
        assertFalse(quests.mutantsReleased());
        quests.markMutantsReleased();
        assertTrue(quests.mutantsReleased());
    }

    @Test
    void vaultAndTigerBlessingStateIsRecordedOnceAndRetainedTest() {
        QuestLog quests = new QuestLog();

        quests.onVaultUnlocked();
        quests.onVaultUnlocked();
        quests.markTigerBlessingUsed();
        quests.markTigerBlessingUsed();

        assertEquals(2, quests.vaultsUnlocked());
        assertTrue(quests.tigerBlessingUsed());
    }

    @Test
    void questLogStartedListExcludesNotStartedQuestsTest() {
        QuestLog quests = new QuestLog();

        quests.get(Quest.Id.CARTOGRAPHY).start();
        quests.get(Quest.Id.SECURE_VAULTS).start();

        assertEquals(2, quests.started().size());
        assertTrue(quests.started().contains(quests.get(Quest.Id.CARTOGRAPHY)));
        assertFalse(quests.started().contains(quests.get(Quest.Id.DIPLOMA)));
    }
}
