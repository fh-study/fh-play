package at.ac.hcw.fhplay.model;

import org.junit.jupiter.api.Test;

import java.nio.file.Path;
import java.time.Duration;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PlaylistTest {

    @Test
    void nameWirdGetrimmt() {
        Playlist playlist = new Playlist("  Favoriten  ");

        assertEquals("Favoriten", playlist.name());
    }

    @Test
    void leererNameWirdAbgelehnt() {
        assertThrows(IllegalArgumentException.class, () -> new Playlist("  "));
    }

    @Test
    void songsKoennenHinzugefuegtUndEntferntWerden() {
        Playlist playlist = new Playlist("Favoriten");
        Song song = new Song(Path.of("test.mp3"), "Titel", "Künstler", "Album", Duration.ZERO);

        playlist.addSong(song);

        assertEquals(1, playlist.songs().size());
        playlist.removeSong(song);
        assertEquals(0, playlist.songs().size());
    }

    @Test
    void songWirdNichtDoppeltHinzugefuegt() {
        Playlist playlist = new Playlist("Favoriten");
        Song song = new Song(Path.of("test.mp3"), "Titel", "Künstler", "Album", Duration.ZERO);

        playlist.addSong(song);
        playlist.addSong(song);

        assertEquals(1, playlist.songs().size());
    }
}
