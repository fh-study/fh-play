package at.ac.hcw.fhplay.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.ac.hcw.fhplay.model.Song;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import java.util.Set;
import org.junit.jupiter.api.Test;

class GenreFilterTest {

    private static Song song(String titel, String genre) {
        return new Song(Path.of(titel + ".mp3"), titel, "", "", Duration.ofSeconds(60), 0, genre);
    }

    private final Song rock = song("a", "Rock");
    private final Song pop = song("b", "Pop");
    private final Song jazz = song("c", "Jazz");
    private final Song ohneGenre = song("d", "");

    @Test
    void genresWerdenOhneDuplikateAlphabetischAufgelistet() {
        List<String> genres = GenreFilter.genres(List.of(rock, pop, song("e", "Rock"), jazz));

        assertEquals(List.of("Jazz", "Pop", "Rock"), genres);
    }

    @Test
    void songsOhneGenreLandenInUnbekanntesGenre() {
        assertEquals(GenreFilter.UNBEKANNTES_GENRE, GenreFilter.genreName(ohneGenre));
        assertEquals(GenreFilter.UNBEKANNTES_GENRE, GenreFilter.genreName(song("f", null)));
    }

    @Test
    void ohneAuswahlPassenAlleSongs() {
        assertTrue(GenreFilter.passt(rock, Set.of()));
        assertTrue(GenreFilter.passt(ohneGenre, null));
    }

    @Test
    void filterNachEinemGenre() {
        Set<String> auswahl = Set.of("Rock");

        assertTrue(GenreFilter.passt(rock, auswahl));
        assertFalse(GenreFilter.passt(pop, auswahl));
    }

    @Test
    void filterNachMehrerenGenres() {
        Set<String> auswahl = Set.of("Rock", "Pop");

        assertTrue(GenreFilter.passt(rock, auswahl));
        assertTrue(GenreFilter.passt(pop, auswahl));
        assertFalse(GenreFilter.passt(jazz, auswahl));
    }
}
