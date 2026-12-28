package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import java.nio.file.Path;
import java.time.Duration;
import java.util.logging.Level;
import java.util.logging.Logger;
import org.jaudiotagger.audio.AudioFile;
import org.jaudiotagger.audio.AudioFileIO;
import org.jaudiotagger.tag.FieldKey;
import org.jaudiotagger.tag.Tag;

/** Liest Titel, Künstler, Album und Dauer aus einer Audiodatei. */
public class MetadataReader {

    private static final Logger LOG = Logger.getLogger(MetadataReader.class.getName());

    public Song read(Path file) {
        String fallbackTitle = titleFromFileName(file);
        try {
            AudioFile audio = AudioFileIO.read(file.toFile());
            Tag tag = audio.getTag();
            Duration duration = Duration.ofSeconds(audio.getAudioHeader().getTrackLength());

            String title = field(tag, FieldKey.TITLE);
            if (title.isBlank()) {
                title = fallbackTitle; // fehlende Tags -> Dateiname als Titel
            }
            return new Song(file, title, field(tag, FieldKey.ARTIST), field(tag, FieldKey.ALBUM), duration);
        } catch (Exception e) {
            // defekte Datei -> kein Absturz, aber Fehler protokollieren
            LOG.log(Level.WARNING, "Metadaten konnten nicht gelesen werden: " + file, e);
            return new Song(file, fallbackTitle, "", "", Duration.ZERO);
        }
    }

    private String field(Tag tag, FieldKey key) {
        if (tag == null) {
            return "";
        }
        String value = tag.getFirst(key);
        return value == null ? "" : value.trim();
    }

    private String titleFromFileName(Path file) {
        String name = file.getFileName().toString();
        int dot = name.lastIndexOf('.');
        return dot > 0 ? name.substring(0, dot) : name;
    }
}