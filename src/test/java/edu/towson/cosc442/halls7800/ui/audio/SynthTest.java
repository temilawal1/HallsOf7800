package edu.towson.cosc442.halls7800.ui.audio;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import edu.towson.cosc442.halls7800.ui.audio.Synth.Wave;
import java.util.Arrays;
import org.junit.jupiter.api.Test;

class SynthTest {

    @Test
    void midiFrequencyMatchesConcertAAndMiddleCReferenceTest() {
        assertEquals(440.0, Synth.frequency(69), 0.001);
        assertEquals(261.626, Synth.frequency(60), 0.01);
    }

    @Test
    void toneWritesAudioSamplesAndRestLeavesBufferSilentTest() {
        float[] tone = new float[100];
        Synth.tone(tone, 0, tone.length, 440, 440, Wave.SQUARE, 0.5, 0.2);
        assertTrue(Arrays.stream(toDoubleArray(tone)).anyMatch(sample -> sample != 0));

        float[] rest = new float[20];
        Synth.tone(rest, 0, rest.length, 440, 440, Wave.REST, 0.5, 0.2);
        assertTrue(Arrays.stream(toDoubleArray(rest)).allMatch(sample -> sample == 0));
    }

    @Test
    void pcmIsLittleEndianAndClipsOutOfRangeSamplesTest() {
        byte[] pcm = Synth.toPcm(new float[] {1.5f, -1.5f}, 1.0);

        assertEquals(4, pcm.length);
        assertEquals((byte) 0x00, pcm[0]);
        assertEquals((byte) 0x7d, pcm[1]);
        assertEquals((byte) 0x00, pcm[2]);
        assertEquals((byte) 0x83, pcm[3]);
        assertFalse(pcm[0] == pcm[2] && pcm[1] == pcm[3]);
    }

    private static double[] toDoubleArray(float[] values) {
        double[] result = new double[values.length];
        for (int i = 0; i < values.length; i++) {
            result[i] = values[i];
        }
        return result;
    }
}
