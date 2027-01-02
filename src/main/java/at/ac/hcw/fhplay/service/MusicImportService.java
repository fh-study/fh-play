package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.stage.DirectoryChooser;
import javafx.stage.FileChooser;
import javafx.stage.Window;

import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;

public class MusicImportService {

    private final List<MediaPlayer> loadingPlayers = new ArrayList<>();

    public List<Path> mp3DateienAuswaehlen(Window fenster) {
        FileChooser auswahl = new FileChooser();
        auswahl.setTitle("Musikdateien auswählen");
        auswahl.getExtensionFilters().add(
                new FileChooser.ExtensionFilter("MP3-Dateien (*.mp3)", "*.mp3"));

        List<File> dateien = auswahl.showOpenMultipleDialog(fenster);
        if (dateien == null) {
            return List.of();
        }
        return dateien.stream().map(File::toPath).toList();
    }

    public Path ordnerAuswaehlen(Window fenster) {
        DirectoryChooser auswahl = new DirectoryChooser();
        auswahl.setTitle("Musikordner auswählen");
        File ordner = auswahl.showDialog(fenster);
        return ordner == null ? null : ordner.toPath();
    }

    public List<Path> findeMp3Dateien(Path ordner) throws IOException {
        try (var dateien = Files.walk(ordner)) {
            return dateien
                    .filter(Files::isRegularFile)
                    .filter(this::istMp3Datei)
                    .toList();
        }
    }

    private boolean istMp3Datei(Path datei) {
        return datei.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".mp3");
    }

    public void ladeSong(Path datei, Consumer<Song> onSongLoaded, Consumer<MediaException> onError) {
        Media media;
        MediaPlayer player;
        try {
            media = new Media(datei.toUri().toString());
            player = new MediaPlayer(media);
            loadingPlayers.add(player);
        } catch (MediaException exception) {
            onError.accept(exception);
            return;
        }

        player.setOnReady(() -> {
            Map<String, Object> metadata = media.getMetadata();
            String title = metadataValue(metadata, "title");
            if (title.isBlank()) {
                String dateiname = datei.getFileName().toString();
                title = dateiname.substring(0, dateiname.lastIndexOf('.'));
            }

            double durationMillis = player.getTotalDuration().toMillis();
            Duration duration = Double.isFinite(durationMillis) && durationMillis >= 0
                    ? Duration.ofMillis((long) durationMillis)
                    : Duration.ZERO;
            onSongLoaded.accept(new Song(
                    datei,
                    title,
                    metadataValue(metadata, "artist"),
                    metadataValue(metadata, "album"),
                    duration,
                    trackNumber(metadata),
                    metadataValue(metadata, "genre")));
            loadingPlayers.remove(player);
            player.dispose();
        });
        player.setOnError(() -> {
            onError.accept(player.getError());
            loadingPlayers.remove(player);
            player.dispose();
        });
    }

    /** Tracknummer aus den Metadaten, 0 wenn unbekannt. */
    private int trackNumber(Map<String, Object> metadata) {
        Object value = metadata.get("track number");
        return value instanceof Number nummer ? nummer.intValue() : 0;
    }

    private String metadataValue(Map<String, Object> metadata, String key) {
        Object value = metadata.get(key);
        return value instanceof String text ? text : "";
    }
}
