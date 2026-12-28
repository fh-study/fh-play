package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Playlist;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class LibraryTest {

    @Test
    void playlistKannErstelltUndGeloeschtWerden() {
        Library library = new Library();

        Playlist playlist = library.addPlaylist("Favoriten");

        assertEquals(1, library.playlists().size());
        assertSame(playlist, library.playlists().getFirst());
        library.removePlaylist(playlist);
        assertEquals(0, library.playlists().size());
    }
}
