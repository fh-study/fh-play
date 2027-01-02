package at.ac.hcw.fhplay.service;

import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.ac.hcw.fhplay.model.Song;
import java.nio.file.Path;
import java.time.Duration;
import org.junit.jupiter.api.Test;

class SongSearchTest {

    private final Song song = new Song(Path.of("lied.mp3"), "Bohemian Rhapsody", "Queen",
            "A Night at the Opera", Duration.ofSeconds(354));

    @Test
    void findetNachTitelKuenstlerUndAlbum() {
        assertTrue(SongSearch.passt(song, "Rhapsody"));
        assertTrue(SongSearch.passt(song, "Queen"));
        assertTrue(SongSearch.passt(song, "Opera"));
    }

    @Test
    void grossUndKleinschreibungIstEgal() {
        assertTrue(SongSearch.passt(song, "queen"));
        assertTrue(SongSearch.passt(song, "BOHEMIAN"));
        assertTrue(SongSearch.passt(song, "  night at  "));
    }

    @Test
    void leereSucheZeigtAlleSongs() {
        assertTrue(SongSearch.passt(song, ""));
        assertTrue(SongSearch.passt(song, "   "));
        assertTrue(SongSearch.passt(song, null));
    }

    @Test
    void passtNichtWennNichtsGefundenWird() {
        assertFalse(SongSearch.passt(song, "Beatles"));
    }

    @Test
    void leereFelderFuehrenNichtZumAbsturz() {
        Song ohneTags = new Song(Path.of("x.mp3"), "x", "", "", Duration.ZERO);
        assertFalse(SongSearch.passt(ohneTags, "Queen"));
        assertFalse(SongSearch.passt(null, "Queen"));
    }
}
