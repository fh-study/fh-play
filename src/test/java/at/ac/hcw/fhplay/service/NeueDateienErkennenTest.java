package at.ac.hcw.fhplay.service;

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

class NeueDateienErkennenTest {

    @TempDir
    Path tempDir;

    @Test
    void bibliothekErkenntVorhandeneDatei() {
        Library library = new Library();
        Path datei = tempDir.resolve("a.mp3");
        library.addSong(new Song(datei, "A", "", "", Duration.ZERO));

        assertTrue(library.containsFile(datei));
        assertTrue(library.containsFile(tempDir.resolve("unterordner/../a.mp3")));
        assertFalse(library.containsFile(tempDir.resolve("b.mp3")));
    }

    @Test
    void gemerkteOrdnerWerdenWiederGeladen() {
        LibraryStorage storage = new LibraryStorage(tempDir.resolve("library.json"));
        Path ordner = tempDir.resolve("musik");

        storage.addFolder(ordner);
        storage.addFolder(ordner); // zweimal -> kein Duplikat

        assertEquals(List.of(ordner), storage.loadFolders());
    }

    @Test
    void ohneOrdnerDateiIstDieListeLeer() {
        LibraryStorage storage = new LibraryStorage(tempDir.resolve("library.json"));

        assertTrue(storage.loadFolders().isEmpty());
    }

    @Test
    void neueDateienInMehrerenOrdnernWerdenGefunden() throws IOException {
        Path ordner1 = Files.createDirectory(tempDir.resolve("ordner1"));
        Path ordner2 = Files.createDirectory(tempDir.resolve("ordner2"));
        Path lied1 = Files.createFile(ordner1.resolve("lied1.mp3"));
        Path lied2 = Files.createFile(ordner2.resolve("lied2.mp3"));
        Files.createFile(ordner2.resolve("notiz.txt")); // keine MP3 -> ignorieren
        Path geloeschterOrdner = tempDir.resolve("gibt-es-nicht");

        List<Path> gefunden = new MusicImportService()
                .findeMp3DateienInOrdnern(List.of(ordner1, ordner2, geloeschterOrdner));

        assertEquals(2, gefunden.size());
        assertTrue(gefunden.contains(lied1));
        assertTrue(gefunden.contains(lied2));
    }
}