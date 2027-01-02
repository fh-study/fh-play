package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import java.util.Collection;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;

/** Gruppiert Songs nach Alben und sortiert die Songs eines Albums in Track-Reihenfolge. */
public final class AlbumService {

    /** Name für Songs, bei denen kein Album in den Metadaten steht. */
    public static final String UNBEKANNTES_ALBUM = "Unbekanntes Album";

    private AlbumService() {
    }

    /** Albumname eines Songs; ohne Album-Tag wird {@link #UNBEKANNTES_ALBUM} verwendet. */
    public static String albumName(Song song) {
        String album = song.album();
        return album == null || album.isBlank() ? UNBEKANNTES_ALBUM : album.trim();
    }

    /** Alle Alben ohne Duplikate, alphabetisch (Groß-/Kleinschreibung egal). */
    public static List<String> alben(Collection<Song> songs) {
        return songs.stream()
                .map(AlbumService::albumName)
                .distinct()
                .sorted(Comparator.comparing(name -> name.toLowerCase(Locale.ROOT)))
                .toList();
    }

    /**
     * Songs eines Albums in Track-Reihenfolge. Songs ohne Tracknummer kommen ans Ende,
     * bei gleicher Nummer wird nach Titel sortiert.
     */
    public static List<Song> songsVonAlbum(Collection<Song> songs, String album) {
        return songs.stream()
                .filter(song -> albumName(song).equals(album))
                .sorted(Comparator.comparingInt(AlbumService::sortierNummer)
                        .thenComparing(song -> song.title().toLowerCase(Locale.ROOT)))
                .toList();
    }

    private static int sortierNummer(Song song) {
        return song.trackNumber() > 0 ? song.trackNumber() : Integer.MAX_VALUE;
    }
}
