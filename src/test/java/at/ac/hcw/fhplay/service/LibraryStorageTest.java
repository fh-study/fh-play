package at.ac.hcw.fhplay.service;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.ac.hcw.fhplay.model.Song;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class LibraryStorageTest {

    @TempDir
    Path tempDir;

    @Test
    void gespeicherteSongsWerdenWiederGeladen() {
        LibraryStorage storage = new LibraryStorage(tempDir.resolve("library.json"));
        List<Song> songs = List.of(
                new Song(tempDir.resolve("a.mp3"), "Titel A", "Künstler A", "Album A", Duration.ofSeconds(187)),
                new Song(tempDir.resolve("b.mp3"), "Titel B", "", "", Duration.ofMillis(61500)));

        storage.save(songs);

        assertEquals(songs, storage.load());
    }

    @Test
    void ohneDateiIstDieBibliothekLeer() {
        LibraryStorage storage = new LibraryStorage(tempDir.resolve("gibt-es-nicht.json"));

        assertTrue(storage.load().isEmpty());
    }

    @Test
    void defekteDateiFuehrtNichtZumAbsturz() throws IOException {
        Path datei = tempDir.resolve("library.json");
        Files.writeString(datei, "das ist kein JSON {{{");
        LibraryStorage storage = new LibraryStorage(datei);

        List<Song> songs = assertDoesNotThrow(() -> storage.load());

        assertTrue(songs.isEmpty());
    }

    @Test
    void geloeschteDateiWirdErkannt() throws IOException {
        Path vorhanden = Files.createFile(tempDir.resolve("da.mp3"));
        Song vorhandenerSong = new Song(vorhanden, "Da", "", "", Duration.ZERO);
        Song fehlenderSong = new Song(tempDir.resolve("weg.mp3"), "Weg", "", "", Duration.ZERO);

        assertFalse(LibraryStorage.dateiFehlt(vorhandenerSong));
        assertTrue(LibraryStorage.dateiFehlt(fehlenderSong));
    }
}
