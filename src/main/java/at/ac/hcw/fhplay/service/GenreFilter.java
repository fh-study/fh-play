package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/** Liefert die vorhandenen Genres und prüft, ob ein Song zu den ausgewählten Genres passt. */
public final class GenreFilter {

    /** Name für Songs, bei denen kein Genre in den Metadaten steht. */
    public static final String UNBEKANNTES_GENRE = "Unbekanntes Genre";

    private GenreFilter() {
    }

    /** Genre eines Songs; ohne Genre-Tag wird {@link #UNBEKANNTES_GENRE} verwendet. */
    public static String genreName(Song song) {
        String genre = song.genre();
        return genre == null || genre.isBlank() ? UNBEKANNTES_GENRE : genre.trim();
    }

    /** Alle Genres ohne Duplikate, alphabetisch (Groß-/Kleinschreibung egal). */
    public static List<String> genres(Collection<Song> songs) {
        return songs.stream()
                .map(GenreFilter::genreName)
                .distinct()
                .sorted(Comparator.comparing(name -> name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /**
     * true, wenn der Song zu einem der ausgewählten Genres gehört.
     * Ist kein Genre ausgewählt, passen alle Songs.
     */
    public static boolean passt(Song song, Set<String> ausgewaehlteGenres) {
        if (ausgewaehlteGenres == null || ausgewaehlteGenres.isEmpty()) {
            return true;
        }
        return song != null && ausgewaehlteGenres.contains(genreName(song));
    }
}
