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
import java.util.logging.Level;
import java.util.logging.Logger;

public class MusicImportService {

    
    private static final Logger LOG = Logger.getLogger(MusicImportService.class.getName());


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

       /** Sucht MP3-Dateien in mehreren Ordnern; fehlende oder unlesbare Ordner werden übersprungen. */
    public List<Path> findeMp3DateienInOrdnern(List<Path> ordnerListe) {
        List<Path> gefunden = new ArrayList<>();
        for (Path ordner : ordnerListe) {
            if (!Files.isDirectory(ordner)) {
                continue; // Ordner wurde gelöscht oder verschoben
            }
            try {
                gefunden.addAll(findeMp3Dateien(ordner));
            } catch (IOException exception) {
                LOG.log(Level.WARNING, "Ordner konnte nicht geprüft werden: " + ordner, exception);
            }
        }
        return gefunden;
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
                    duration));
            player.dispose();
        });
        player.setOnError(() -> {
            onError.accept(player.getError());
            player.dispose();
        });
    }

    private String metadataValue(Map<String, Object> metadata, String key) {
        Object value = metadata.get(key);
        return value instanceof String text ? text : "";
    }
}
