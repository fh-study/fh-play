package at.ac.hcw.fhplay.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;

import at.ac.hcw.fhplay.model.Song;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Random;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class MetadataReaderTest {

    private final MetadataReader reader = new MetadataReader();

    @TempDir
    Path tempDir;

    @Test
    void ohneTagsWirdDateinameAlsTitelVerwendet() throws IOException {
        Path datei = tempDir.resolve("Mein Lied.mp3");
        Files.write(datei, mp3OhneTags());

        Song song = reader.read(datei);

        assertEquals("Mein Lied", song.title());
        assertEquals("", song.artist());
        assertEquals("", song.album());
    }

    @Test
    void defekteDateiFuehrtNichtZumAbsturz() throws IOException {
        Path kaputt = tempDir.resolve("kaputt.mp3");
        byte[] zufall = new byte[2048];
        new Random(42).nextBytes(zufall);
        Files.write(kaputt, zufall);

        Song song = assertDoesNotThrow(() -> reader.read(kaputt));

        assertEquals("kaputt", song.title());
    }

    /** Erzeugt eine minimale MP3-Datei (nur leere Frames, keine ID3-Tags). */
    private static byte[] mp3OhneTags() {
        int frameLength = 417; // MPEG-1 Layer III, 128 kbit/s, 44,1 kHz
        int frames = 20;
        byte[] data = new byte[frameLength * frames];
        for (int i = 0; i < frames; i++) {
            int start = i * frameLength;
            data[start] = (byte) 0xFF;
            data[start + 1] = (byte) 0xFB;
            data[start + 2] = (byte) 0x90;
            data[start + 3] = (byte) 0x00;
        }
        return data;
    }
}