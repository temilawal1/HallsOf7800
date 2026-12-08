package edu.towson.cosc442.halls7800.quest;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class QuestTest {

    @Test
    void questMovesThroughLifecycleWhenProgressIsReachedTest() {
        Quest quest = new Quest(Quest.Id.DIPLOMA);

        quest.setProgress(1);
        assertEquals(Quest.State.NOT_STARTED, quest.state());

        quest.start();
        assertEquals(Quest.State.ACTIVE, quest.state());

        quest.setProgress(1);
        assertEquals(Quest.State.READY, quest.state());
        assertTrue(quest.isOpen());

        quest.complete();
        assertEquals(Quest.State.COMPLETED, quest.state());
        assertFalse(quest.isOpen());
    }

    @Test
    void droppingProgressMovesReadyQuestBackToActiveTest() {
        Quest quest = new Quest(Quest.Id.LOST_REQUIREMENTS);
        quest.start();

        quest.setProgress(3);
        assertEquals(Quest.State.READY, quest.state());

        quest.setProgress(2);
        assertEquals(Quest.State.ACTIVE, quest.state());
        assertEquals(2, quest.progress());
    }

    @Test
    void progressIsClampedToQuestGoalTest() {
        Quest quest = new Quest(Quest.Id.MUTATION_TRIAL);
        quest.start();

        quest.setProgress(99);
        assertEquals(3, quest.progress());
        assertEquals(Quest.State.READY, quest.state());

        quest.setProgress(-10);
        assertEquals(0, quest.progress());
        assertEquals(Quest.State.ACTIVE, quest.state());
    }

    @Test
    void questCannotBeCompletedBeforeItIsReadyTest() {
        Quest quest = new Quest(Quest.Id.SECURE_VAULTS);
        quest.start();

        assertThrows(IllegalStateException.class, quest::complete);
    }
}
