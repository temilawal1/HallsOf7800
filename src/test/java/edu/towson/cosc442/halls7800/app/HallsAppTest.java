package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assertions.assertEquals;

import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.persist.SaveStore;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HallsAppTest {

    @TempDir
    Path tempDir;

    @Test
    void closeSaveReportsSuccessWhenRunIsWrittenTest() {
        SaveStore store = new SaveStore(tempDir.resolve("saves"));

        assertTrue(HallsApp.trySaveInProgress(GameFactory.newGame(42L, "Tester"), store));
        assertTrue(store.hasSavedRun());
    }

    @Test
    void closeSaveReportsFailureWhenStorageCannotBeCreatedTest() throws IOException {
        Path notDirectory = tempDir.resolve("not-a-directory");
        Files.writeString(notDirectory, "file");
        SaveStore store = new SaveStore(notDirectory);

        assertFalse(HallsApp.trySaveInProgress(GameFactory.newGame(42L, "Tester"), store));
    }

    @Test
    void parseSeedUsesNumericAndNamedValuesTest() {
        assertEquals(12345L, HallsApp.parseSeed("12345"));
        assertEquals("different".hashCode(), HallsApp.parseSeed("Different"));
    }

    @Test
    void parseSeedTreatsBlankNullAndRandomAsGeneratedSeedsTest() {
        assertTrue(HallsApp.parseSeed(null) >= 1);
        assertTrue(HallsApp.parseSeed(" ") >= 1);
        assertTrue(HallsApp.parseSeed("random") >= 1);
        assertTrue(HallsApp.parseSeed("RANDOM") >= 1);
    }
}
