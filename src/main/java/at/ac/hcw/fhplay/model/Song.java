package at.ac.hcw.fhplay.model;

import java.nio.file.Path;
import java.time.Duration;

/**
 * Ein Song in der Bibliothek.
 *
 * @param file     Pfad zur Audiodatei
 * @param title    Titel (aus den Metadaten, sonst Dateiname)
 * @param artist   Künstler, kann leer sein
 * @param album    Album, kann leer sein
 * @param duration    Länge des Songs
 * @param trackNumber Nummer des Titels im Album (0 = unbekannt)
 * @param genre       Genre, kann leer sein
 */
public record Song(Path file, String title, String artist, String album, Duration duration, int trackNumber,
        String genre) {

    /** Song ohne bekannte Tracknummer und ohne Genre. */
    public Song(Path file, String title, String artist, String album, Duration duration) {
        this(file, title, artist, album, duration, 0, "");
    }

    /** Song ohne Genre. */
    public Song(Path file, String title, String artist, String album, Duration duration, int trackNumber) {
        this(file, title, artist, album, duration, trackNumber, "");
    }

    /** Dauer im Format m:ss, z. B. 3:07. */
    public String formattedDuration() {
        return formatDuration(duration);
    }

    public static String formatDuration(Duration duration) {
        long seconds = duration.toSeconds();
        return String.format("%d:%02d", seconds / 60, seconds % 60);
    }
}
