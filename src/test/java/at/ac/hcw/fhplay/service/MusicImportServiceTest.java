package at.ac.hcw.fhplay.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.stream.Collectors;

import static org.junit.jupiter.api.Assertions.assertEquals;

class MusicImportServiceTest {

    @TempDir
    Path tempDir;

    @Test
    void findeMp3DateienFindetMp3sInUnterordnernUndIgnoriertAndereDateien() throws IOException {
        Path nestedFolder = Files.createDirectories(tempDir.resolve("nested"));
        Path rootTrack = Files.createFile(tempDir.resolve("track.mp3"));
        Path nestedTrack = Files.createFile(nestedFolder.resolve("another.MP3"));
        Files.createFile(nestedFolder.resolve("cover.jpg"));

        Set<Path> foundFiles = new MusicImportService().findeMp3Dateien(tempDir).stream()
                .collect(Collectors.toSet());

        assertEquals(Set.of(rootTrack, nestedTrack), foundFiles);
    }
}
