package at.ac.hcw.fhplay.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import at.ac.hcw.fhplay.model.Song;
import java.nio.file.Path;
import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;

class AlbumServiceTest {

    private static Song song(String titel, String album, int track) {
        return new Song(Path.of(titel + ".mp3"), titel, "Künstler", album, Duration.ofSeconds(60), track);
    }

    @Test
    void albenWerdenOhneDuplikateAlphabetischAufgelistet() {
        List<Song> songs = List.of(
                song("a", "Zebra", 1), song("b", "apfel", 1), song("c", "Zebra", 2), song("d", "Mitte", 1));

        assertEquals(List.of("apfel", "Mitte", "Zebra"), AlbumService.alben(songs));
    }

    @Test
    void songsOhneAlbumLandenInUnbekanntesAlbum() {
        List<Song> songs = List.of(song("a", "", 0), song("b", null, 0), song("c", "   ", 0));

        assertEquals(List.of(AlbumService.UNBEKANNTES_ALBUM), AlbumService.alben(songs));
        assertEquals(3, AlbumService.songsVonAlbum(songs, AlbumService.UNBEKANNTES_ALBUM).size());
    }

    @Test
    void songsEinesAlbumsInTrackReihenfolge() {
        Song drei = song("Drei", "Best of", 3);
        Song eins = song("Eins", "Best of", 1);
        Song zwei = song("Zwei", "Best of", 2);
        Song anderes = song("Anders", "Anderes Album", 1);

        List<Song> ergebnis = AlbumService.songsVonAlbum(List.of(drei, anderes, eins, zwei), "Best of");

        assertEquals(List.of(eins, zwei, drei), ergebnis);
    }

    @Test
    void songsOhneTracknummerKommenAnsEnde() {
        Song ohneNummer = song("Bonus", "Best of", 0);
        Song eins = song("Eins", "Best of", 1);

        assertEquals(List.of(eins, ohneNummer), AlbumService.songsVonAlbum(List.of(ohneNummer, eins), "Best of"));
    }

    @Test
    void leereBibliothekHatKeineAlben() {
        assertTrue(AlbumService.alben(List.of()).isEmpty());
    }
}
