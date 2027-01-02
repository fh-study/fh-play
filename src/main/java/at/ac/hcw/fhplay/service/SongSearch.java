package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import java.util.Locale;

/** Entscheidet, ob ein Song zu einem Suchtext passt (Titel, Künstler oder Album). */
public final class SongSearch {

    private SongSearch() {
    }

    /** true, wenn nichts (oder nur Leerzeichen) eingegeben wurde. */
    public static boolean istLeer(String suchtext) {
        return suchtext == null || suchtext.isBlank();
    }

    /**
     * Groß-/Kleinschreibung ist egal. Ein leerer Suchtext passt zu allen Songs.
     *
     * @param song     der zu prüfende Song
     * @param suchtext Eingabe im Suchfeld
     * @return true, wenn Titel, Künstler oder Album den Suchtext enthält
     */
    public static boolean passt(Song song, String suchtext) {
        if (istLeer(suchtext)) {
            return true;
        }
        if (song == null) {
            return false;
        }
        String gesucht = suchtext.trim().toLowerCase(Locale.ROOT);
        return enthaelt(song.title(), gesucht)
                || enthaelt(song.artist(), gesucht)
                || enthaelt(song.album(), gesucht);
    }

    private static boolean enthaelt(String feld, String gesucht) {
        return feld != null && feld.toLowerCase(Locale.ROOT).contains(gesucht);
    }
}
