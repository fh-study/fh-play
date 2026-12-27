package at.ac.hcw.fhplay.service;

import at.ac.hcw.fhplay.model.Song;
import javafx.beans.property.ReadOnlyBooleanProperty;
import javafx.beans.property.ReadOnlyBooleanWrapper;
import javafx.beans.property.ReadOnlyObjectProperty;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.media.Media;
import javafx.scene.media.MediaException;
import javafx.scene.media.MediaPlayer;
import javafx.util.Duration;

import java.util.logging.Level;
import java.util.logging.Logger;

/**
 * Spielt Songs ab und merkt sich, welcher Song geladen ist und ob er gerade läuft.
 * Die Oberfläche beobachtet dafür die beiden Properties.
 */
public class PlayerService {

    private static final Logger LOG = Logger.getLogger(PlayerService.class.getName());

    private final ReadOnlyObjectWrapper<Song> currentSong = new ReadOnlyObjectWrapper<>();
    private final ReadOnlyBooleanWrapper playing = new ReadOnlyBooleanWrapper(false);

    /** Ein MediaPlayer gehört fest zu einer Datei, daher gibt es pro Song einen neuen. */
    private MediaPlayer mediaPlayer;
    private double lautstaerke = 0.5;
    private boolean stumm = false;

    public void setVolume(double volume) {
        lautstaerke = volume;

        if (mediaPlayer != null) {
            mediaPlayer.setVolume(lautstaerke);
        }
    }

    public void setMute(boolean mute) {
        stumm = mute;

        if (mediaPlayer != null) {
            mediaPlayer.setMute(stumm);
        }
    }

    /**
     * Pausiert, wenn gerade etwas läuft. Sonst wird der ausgewählte Song gestartet
     * bzw. an derselben Stelle fortgesetzt, falls er schon geladen ist.
     *
     * @param selectedSong ausgewählter Song, {@code null} wenn nichts ausgewählt ist
     */
    public void togglePlayPause(Song selectedSong) {
        if (playing.get()) {
            mediaPlayer.pause();
        } else if (isOtherSong(selectedSong)) {
            play(selectedSong);
        } else if (mediaPlayer != null) {
            mediaPlayer.play();
        }
    }

    /** Startet den Song von Beginn an und ersetzt den bisherigen. */
    public void play(Song song) {
        unload();
        try {
            mediaPlayer = createMediaPlayer(song);
        } catch (MediaException e) {
            logPlaybackError(song, e);
            return;
        }
        currentSong.set(song);
        playing.bind(mediaPlayer.statusProperty().isEqualTo(MediaPlayer.Status.PLAYING));
        mediaPlayer.play();
    }

    public ReadOnlyObjectProperty<Song> currentSongProperty() {
        return currentSong.getReadOnlyProperty();
    }

    public ReadOnlyBooleanProperty playingProperty() {
        return playing.getReadOnlyProperty();
    }

    private boolean isOtherSong(Song song) {
        return song != null && !song.equals(currentSong.get());
    }

    private MediaPlayer createMediaPlayer(Song song) {
        MediaPlayer player = new MediaPlayer(new Media(song.file().toUri().toString()));
        player.setVolume(lautstaerke);
        player.setMute(stumm);
        player.setOnEndOfMedia(() -> rewind(player));
        player.setOnError(() -> {
            logPlaybackError(song, player.getError());
            unload();
        });
        return player;
    }

    /**
     * Nötig am Songende, weil JavaFX dort im Status PLAYING bleibt. Ohne seek() meldet
     * der Player beim nächsten Abspielen weiter die Endposition.
     */
    private void rewind(MediaPlayer player) {
        player.seek(Duration.ZERO);
        player.stop();
    }

    /** Gibt den aktuellen MediaPlayer frei, danach ist kein Song geladen. */
    private void unload() {
        if (mediaPlayer == null) {
            return;
        }
        playing.unbind();
        playing.set(false);
        currentSong.set(null);
        mediaPlayer.dispose();
        mediaPlayer = null;
    }

    private void logPlaybackError(Song song, MediaException error) {
        LOG.log(Level.WARNING, "Song kann nicht abgespielt werden: " + song.file(), error);
    }
}
