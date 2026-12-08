package edu.towson.cosc442.halls7800.app;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.engine.WaitCommand;
import edu.towson.cosc442.halls7800.gen.GameFactory;
import edu.towson.cosc442.halls7800.persist.RunRecord;
import java.io.ByteArrayOutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class ReplayToolTest {

    @TempDir
    Path tempDir;

    @Test
    void replaysActionsAndPrintsRequestedMapAndRecentLogTest() throws Exception {
        var session = GameFactory.newGame(42L, "Replay Tester");
        session.submit(new WaitCommand());
        Path recordFile = tempDir.resolve("record.txt");
        Files.writeString(recordFile, RunRecord.of(session).toText(), StandardCharsets.UTF_8);
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8);

        int exitCode = ReplayTool.run(
                new String[] {recordFile.toString(), "--steps=1", "--map", "--log=5"}, output);

        String text = bytes.toString(StandardCharsets.UTF_8);
        assertEquals(0, exitCode);
        assertTrue(text.contains("Replay Tester"));
        assertTrue(text.contains("Actions replayed: 1 of 1"));
        assertTrue(text.contains("Last messages:"));
        assertTrue(text.contains("@"));
    }

    @Test
    void missingOrMalformedRecordReturnsErrorAndExplainsTheFileTest() throws Exception {
        ByteArrayOutputStream bytes = new ByteArrayOutputStream();
        PrintStream output = new PrintStream(bytes, true, StandardCharsets.UTF_8);
        Path missing = tempDir.resolve("missing.txt");

        assertEquals(1, ReplayTool.run(new String[] {missing.toString()}, output));
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Could not read run record"));

        Path malformed = tempDir.resolve("malformed.txt");
        Files.writeString(malformed, "not a run record", StandardCharsets.UTF_8);
        bytes.reset();

        assertEquals(1, ReplayTool.run(new String[] {malformed.toString()}, output));
        assertTrue(bytes.toString(StandardCharsets.UTF_8).contains("Could not read run record"));
    }
}
